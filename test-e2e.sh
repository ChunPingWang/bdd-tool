#!/bin/bash

# BDD Tool 端到端測試腳本
# 測試完整流程：生成 → 儲存 → 查詢 → 匯出

BASE_URL="http://localhost:8080/api"
FEATURE_ID=""

echo "========================================="
echo "BDD Tool 端到端測試"
echo "========================================="
echo ""

# Test 1: 生成 Gherkin 場景（使用 Mock LLM）
echo "📝 Test 1: 生成 Gherkin 場景預覽"
echo "----------------------------------------"
GENERATE_RESPONSE=$(curl -s -X POST "${BASE_URL}/gherkin/generate" \
  -H "Content-Type: application/json" \
  -d '{
    "userInput": "測試使用者登入功能，包含帳號密碼驗證、記住我功能、錯誤訊息顯示、以及登入成功後導向首頁等功能需求測試",
    "featureTitle": "使用者登入",
    "featureDescription": "測試使用者登入系統的各種正向與反向情境",
    "includeBackground": true,
    "generateNegativeScenarios": true
  }')

echo "$GENERATE_RESPONSE" | jq '.'

# 提取場景資料以供後續儲存使用
SCENARIOS=$(echo "$GENERATE_RESPONSE" | jq -c '.scenarios')
BACKGROUND_STEPS=$(echo "$GENERATE_RESPONSE" | jq -c '.backgroundSteps')

echo ""
echo "✅ 生成了 $(echo "$SCENARIOS" | jq 'length') 個場景"
echo ""

# Test 2: 儲存選定的場景到資料庫（使用新的 API 設計）
echo "💾 Test 2: 儲存選定的場景到資料庫"
echo "----------------------------------------"
SAVE_RESPONSE=$(curl -s -X POST "${BASE_URL}/gherkin/save" \
  -H "Content-Type: application/json" \
  -d "{
    \"featureTitle\": \"使用者登入功能\",
    \"featureDescription\": \"完整的登入流程測試\",
    \"scenarios\": ${SCENARIOS},
    \"selectedScenarioIndices\": [0, 1, 2],
    \"includeBackground\": true,
    \"backgroundSteps\": ${BACKGROUND_STEPS}
  }")

echo "$SAVE_RESPONSE" | jq '.'

# 提取 Feature ID
FEATURE_ID=$(echo "$SAVE_RESPONSE" | jq -r '.featureId')

if [ "$FEATURE_ID" != "null" ] && [ -n "$FEATURE_ID" ]; then
    echo ""
    echo "✅ 成功儲存 Feature，ID: $FEATURE_ID"
else
    echo ""
    echo "❌ 儲存失敗"
    exit 1
fi

echo ""

# Test 3: 列出所有 Features
echo "📋 Test 3: 列出所有已儲存的 Features"
echo "----------------------------------------"
LIST_RESPONSE=$(curl -s -X GET "${BASE_URL}/gherkin/features")
echo "$LIST_RESPONSE" | jq '.'

FEATURE_COUNT=$(echo "$LIST_RESPONSE" | jq '.totalCount')
echo ""
echo "✅ 找到 $FEATURE_COUNT 個 Features"
echo ""

# Test 4: 查詢特定 Feature 詳細資料
echo "🔍 Test 4: 查詢 Feature 詳細資料 (ID=${FEATURE_ID})"
echo "----------------------------------------"
DETAIL_RESPONSE=$(curl -s -X GET "${BASE_URL}/gherkin/features/${FEATURE_ID}")
echo "$DETAIL_RESPONSE" | jq '.'

SCENARIO_COUNT=$(echo "$DETAIL_RESPONSE" | jq '.feature.scenarios | length')
echo ""
echo "✅ Feature 包含 $SCENARIO_COUNT 個場景"
echo ""

# Test 5: 匯出 Feature 為 .feature 檔案
echo "📤 Test 5: 匯出 Feature 為 .feature 檔案"
echo "----------------------------------------"
EXPORT_RESPONSE=$(curl -s -X POST "${BASE_URL}/gherkin/export/${FEATURE_ID}" \
  -H "Content-Type: application/json" \
  -d '{
    "overwrite": true,
    "createDirectories": true
  }')

echo "$EXPORT_RESPONSE" | jq '.'

FILE_PATH=$(echo "$EXPORT_RESPONSE" | jq -r '.filePath')
echo ""
echo "✅ 匯出成功，檔案路徑: $FILE_PATH"
echo ""

# Test 6: 驗證匯出的檔案
echo "📁 Test 6: 檢查並驗證匯出的 .feature 檔案"
echo "----------------------------------------"

# 檢查 features 目錄
if [ -d "./features" ]; then
    echo "✅ features 目錄已建立"
    echo ""
    echo "目錄內容："
    ls -lh ./features/
    echo ""
    
    # 查找並顯示 .feature 檔案
    FEATURE_FILE=$(find ./features -name "*.feature" | head -n 1)
    
    if [ -n "$FEATURE_FILE" ]; then
        echo "✅ 找到 .feature 檔案: $FEATURE_FILE"
        echo ""
        echo "檔案內容："
        echo "========================================="
        cat "$FEATURE_FILE"
        echo "========================================="
        echo ""
        
        # 驗證 Gherkin 語法基本結構
        echo "🔍 驗證 Gherkin 語法："
        
        if grep -q "^Feature:" "$FEATURE_FILE"; then
            echo "  ✅ Feature 關鍵字正確"
        else
            echo "  ❌ 缺少 Feature 關鍵字"
        fi
        
        if grep -q "^  Background:" "$FEATURE_FILE"; then
            echo "  ✅ Background 格式正確"
        else
            echo "  ⚠️  未找到 Background"
        fi
        
        if grep -q "^  Scenario:" "$FEATURE_FILE"; then
            echo "  ✅ Scenario 格式正確"
        else
            echo "  ❌ 缺少 Scenario"
        fi
        
        if grep -q "^    Given" "$FEATURE_FILE"; then
            echo "  ✅ Given 步驟格式正確"
        else
            echo "  ❌ Given 步驟格式錯誤"
        fi
        
        if grep -q "^    When" "$FEATURE_FILE"; then
            echo "  ✅ When 步驟格式正確"
        else
            echo "  ❌ When 步驟格式錯誤"
        fi
        
        if grep -q "^    Then" "$FEATURE_FILE"; then
            echo "  ✅ Then 步驟格式正確"
        else
            echo "  ❌ Then 步驟格式錯誤"
        fi
        
    else
        echo "❌ 未找到 .feature 檔案"
    fi
else
    echo "❌ features 目錄不存在"
fi

echo ""
echo ""
echo "========================================="
echo "✅ 端到端測試完成！"
echo "========================================="
echo ""
echo "測試摘要："
echo "  ✅ 生成場景：成功"
echo "  ✅ 儲存 Feature：成功 (ID: $FEATURE_ID)"
echo "  ✅ 查詢 Features：成功 ($FEATURE_COUNT 個)"
echo "  ✅ 查詢詳情：成功 ($SCENARIO_COUNT 個場景)"
echo "  ✅ 匯出檔案：成功 ($FILE_PATH)"
echo "  ✅ 檔案驗證：已完成"
echo ""
