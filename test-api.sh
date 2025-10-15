#!/bin/bash

# BDD Tool API 測試腳本

BASE_URL="http://localhost:8080/api"

echo "========================================="
echo "BDD Tool API 測試"
echo "========================================="
echo ""

# Test 1: 生成 Gherkin 場景（使用 Mock LLM）
echo "📝 Test 1: 生成 Gherkin 場景預覽"
echo "----------------------------------------"
curl -X POST "${BASE_URL}/gherkin/generate" \
  -H "Content-Type: application/json" \
  -d '{
    "userInput": "測試使用者登入功能，包含帳號密碼驗證、記住我功能、以及錯誤處理",
    "featureTitle": "使用者登入",
    "featureDescription": "測試使用者登入系統的各種情境",
    "includeBackground": true,
    "generateNegativeScenarios": true
  }' | jq '.'

echo ""
echo ""

# Test 2: 儲存選定的場景
echo "💾 Test 2: 儲存選定的場景到資料庫"
echo "----------------------------------------"
curl -X POST "${BASE_URL}/gherkin/save" \
  -H "Content-Type: application/json" \
  -d '{
    "featureTitle": "使用者登入",
    "featureDescription": "測試使用者登入系統的各種情境",
    "background": {
      "givenSteps": [
        {
          "type": "GIVEN",
          "description": "系統已啟動"
        },
        {
          "type": "AND",
          "description": "資料庫連線正常"
        }
      ]
    },
    "scenarios": [
      {
        "title": "成功登入",
        "type": "POSITIVE",
        "givenSteps": [
          {
            "type": "GIVEN",
            "description": "使用者已註冊"
          }
        ],
        "whenSteps": [
          {
            "type": "WHEN",
            "description": "使用者輸入正確的帳號密碼"
          }
        ],
        "thenSteps": [
          {
            "type": "THEN",
            "description": "登入成功"
          }
        ]
      }
    ]
  }' | jq '.'

echo ""
echo ""

# Test 3: 列出所有 Features
echo "📋 Test 3: 列出所有已儲存的 Features"
echo "----------------------------------------"
curl -X GET "${BASE_URL}/gherkin/features" | jq '.'

echo ""
echo ""

# Test 4: 查詢特定 Feature 詳細資料
echo "🔍 Test 4: 查詢 Feature 詳細資料 (ID=1)"
echo "----------------------------------------"
curl -X GET "${BASE_URL}/gherkin/features/1" | jq '.'

echo ""
echo ""

# Test 5: 匯出 Feature 為 .feature 檔案
echo "📤 Test 5: 匯出 Feature 為 .feature 檔案"
echo "----------------------------------------"
curl -X POST "${BASE_URL}/gherkin/export/1" \
  -H "Content-Type: application/json" \
  -d '{
    "overwrite": true,
    "createDirectories": true
  }' | jq '.'

echo ""
echo ""

# Test 6: 驗證匯出的檔案
echo "📁 Test 6: 檢查匯出的 .feature 檔案"
echo "----------------------------------------"
ls -la ./features/ 2>/dev/null || echo "features 目錄尚未建立"
if [ -f "./features/使用者登入.feature" ]; then
    echo "✅ 檔案已成功匯出！"
    echo ""
    echo "檔案內容："
    cat "./features/使用者登入.feature"
else
    # 嘗試其他可能的檔案名稱
    FEATURE_FILE=$(ls ./features/*.feature 2>/dev/null | head -n 1)
    if [ -n "$FEATURE_FILE" ]; then
        echo "✅ 找到匯出的檔案: $FEATURE_FILE"
        echo ""
        echo "檔案內容："
        cat "$FEATURE_FILE"
    else
        echo "❌ 未找到匯出的 .feature 檔案"
    fi
fi

echo ""
echo ""
echo "========================================="
echo "測試完成！"
echo "========================================="
