#!/bin/bash

# BDD Tool E2E 測試腳本
# 使用 Mock LLM 測試完整工作流程

echo "🧪 BDD Tool E2E 測試"
echo "===================="
echo ""

# 顏色輸出
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

BASE_URL="http://localhost:8080/api"
PASS_COUNT=0
FAIL_COUNT=0

# 測試函數
test_case() {
    local name="$1"
    local command="$2"
    local validation="$3"
    
    echo -e "${BLUE}📝 $name${NC}"
    
    result=$(eval "$command" 2>&1)
    
    if eval "$validation"; then
        echo -e "${GREEN}✓${NC} 測試通過"
        ((PASS_COUNT++))
        return 0
    else
        echo -e "${RED}✗${NC} 測試失敗"
        echo "錯誤詳情: $result"
        ((FAIL_COUNT++))
        return 1
    fi
}

echo -e "${YELLOW}開始測試...${NC}"
echo ""

# Test 1: 檢查應用是否運行
test_case "Test 1: 檢查應用狀態" \
    "curl -s -o /dev/null -w '%{http_code}' http://localhost:8080/api/gherkin/features" \
    '[ "$result" = "200" ]'

echo ""

# Test 2: 生成場景
echo -e "${BLUE}📝 Test 2: 生成 Gherkin 場景${NC}"
GENERATE_RESPONSE=$(curl -s -X POST $BASE_URL/gherkin/generate \
  -H "Content-Type: application/json" \
  -d '{
    "userInput": "測試支付功能：信用卡支付、餘額不足、支付超時、退款流程",
    "featureTitle": "支付功能"
  }')

SCENARIOS=$(echo $GENERATE_RESPONSE | jq -r '.scenarios | length')
if [ "$SCENARIOS" -eq 5 ]; then
  echo -e "${GREEN}✓${NC} 測試通過 - 成功生成 $SCENARIOS 個場景"
  ((PASS_COUNT++))
else
  echo -e "${RED}✗${NC} 測試失敗 - 場景數量錯誤: $SCENARIOS"
  ((FAIL_COUNT++))
fi

echo ""

# Test 3: 保存場景
echo -e "${BLUE}📝 Test 3: 保存選定的場景${NC}"

# 從生成回應中提取 scenarios 數據
SCENARIOS_JSON=$(echo $GENERATE_RESPONSE | jq -c '.scenarios')

SAVE_RESPONSE=$(curl -s -X POST $BASE_URL/gherkin/save \
  -H "Content-Type: application/json" \
  -d "{
    \"featureTitle\": \"支付功能\",
    \"featureDescription\": \"完整的支付流程測試\",
    \"scenarios\": $SCENARIOS_JSON,
    \"selectedScenarioIndices\": [0, 1, 2]
  }")

FEATURE_ID=$(echo $SAVE_RESPONSE | jq -r '.featureId')
if [ -n "$FEATURE_ID" ] && [ "$FEATURE_ID" != "null" ]; then
  echo -e "${GREEN}✓${NC} 測試通過 - 成功保存 Feature ID: $FEATURE_ID"
  ((PASS_COUNT++))
else
  echo -e "${RED}✗${NC} 測試失敗 - 保存失敗"
  echo "回應: $SAVE_RESPONSE"
  ((FAIL_COUNT++))
fi

echo ""

# Test 4: 列出所有 Features
echo -e "${BLUE}📝 Test 4: 列出所有 Features${NC}"
FEATURES_RESPONSE=$(curl -s $BASE_URL/gherkin/features)
FEATURES_COUNT=$(echo $FEATURES_RESPONSE | jq -r '.features | length')
if [ "$FEATURES_COUNT" -gt 0 ]; then
  echo -e "${GREEN}✓${NC} 測試通過 - 共有 $FEATURES_COUNT 個 Features"
  ((PASS_COUNT++))
else
  echo -e "${RED}✗${NC} 測試失敗 - Features 數量為 0"
  ((FAIL_COUNT++))
fi

echo ""

# Test 5: 查詢 Feature
if [ -n "$FEATURE_ID" ] && [ "$FEATURE_ID" != "null" ]; then
  echo -e "${BLUE}📝 Test 5: 查詢 Feature 詳情${NC}"
  FEATURE=$(curl -s $BASE_URL/gherkin/features/$FEATURE_ID)
  TITLE=$(echo $FEATURE | jq -r '.title')
  SCENARIO_COUNT=$(echo $FEATURE | jq -r '.scenarios | length')
  
  if [ "$TITLE" = "支付功能" ] && [ "$SCENARIO_COUNT" -ge 3 ]; then
    echo -e "${GREEN}✓${NC} 測試通過 - Feature 標題: $TITLE, 場景數: $SCENARIO_COUNT"
    ((PASS_COUNT++))
  else
    echo -e "${RED}✗${NC} 測試失敗 - Feature 資料錯誤"
    echo "標題: $TITLE, 場景數: $SCENARIO_COUNT"
    ((FAIL_COUNT++))
  fi
else
  echo -e "${YELLOW}⊘${NC} Test 5: 跳過（Feature ID 無效）"
fi

echo ""

# Test 6: 匯出檔案
if [ -n "$FEATURE_ID" ] && [ "$FEATURE_ID" != "null" ]; then
  echo -e "${BLUE}📝 Test 6: 匯出 .feature 檔案${NC}"
  EXPORT_RESPONSE=$(curl -s -X POST $BASE_URL/gherkin/export/$FEATURE_ID \
    -H "Content-Type: application/json" \
    -d '{}')
  
  FILE_PATH=$(echo $EXPORT_RESPONSE | jq -r '.filePath')
  
  if [ -f "$FILE_PATH" ]; then
    # 驗證檔案內容
    if grep -q "Feature: 支付功能" "$FILE_PATH"; then
      echo -e "${GREEN}✓${NC} 測試通過 - 檔案已匯出: $FILE_PATH"
      echo "  檔案內容預覽:"
      head -10 "$FILE_PATH" | sed 's/^/  /'
      ((PASS_COUNT++))
    else
      echo -e "${RED}✗${NC} 測試失敗 - 檔案內容錯誤"
      ((FAIL_COUNT++))
    fi
  else
    echo -e "${RED}✗${NC} 測試失敗 - 檔案不存在: $FILE_PATH"
    ((FAIL_COUNT++))
  fi
else
  echo -e "${YELLOW}⊘${NC} Test 6: 跳過（Feature ID 無效）"
fi

echo ""
echo "===================="
echo -e "${BLUE}📊 測試總結${NC}"
echo "===================="
echo -e "通過: ${GREEN}$PASS_COUNT${NC}"
echo -e "失敗: ${RED}$FAIL_COUNT${NC}"
TOTAL=$((PASS_COUNT + FAIL_COUNT))
echo "總計: $TOTAL"

if [ $FAIL_COUNT -eq 0 ]; then
  echo -e "\n${GREEN}✅ 所有測試通過！${NC}"
  exit 0
else
  echo -e "\n${RED}❌ 有 $FAIL_COUNT 個測試失敗${NC}"
  exit 1
fi
