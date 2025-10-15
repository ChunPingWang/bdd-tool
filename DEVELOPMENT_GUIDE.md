# BDD Tool 開發指南

**更新日期**: 2025-10-15  
**當前狀態**: Sprint 4 完成，使用 Mock LLM 開發模式

---

## 🚀 當前開發環境

### 運行中的服務

- ✅ **應用**: `http://localhost:8080`
- ✅ **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- ✅ **H2 Console**: `http://localhost:8080/h2-console`
- ✅ **Profile**: `dev`
- ✅ **LLM 模式**: Mock (免費，無需 API Key)

### 快速檢查

```bash
# 檢查應用狀態
curl http://localhost:8080/actuator/health

# 測試生成場景
curl -X POST http://localhost:8080/api/gherkin/generate \
  -H "Content-Type: application/json" \
  -d '{
    "userInput": "測試購物車功能：新增商品、修改數量、刪除商品、計算總價",
    "featureTitle": "購物車管理"
  }' | jq '.'
```

---

## 📋 下一步開發建議

### Sprint 5: 測試和品質提升

基於 Sprint 4 報告的建議，以下是推薦的開發任務：

#### 🔴 高優先級任務

1. **實作重試機制**
   - 檔案: `ChatGPTAdapter.java`
   - 工具: Spring Retry
   - 目標: API 失敗時自動重試（指數退避）
   - 預估: 2-3 小時

2. **增強單元測試**
   - 檔案: `src/test/java/com/bddtool/`
   - 覆蓋率目標: 80%+
   - 重點:
     - Domain Layer 測試
     - Application Layer 測試（Mock Port）
     - Adapter Layer 測試（Mock 外部 API）
   - 預估: 6-8 小時

3. **集成測試**
   - 工具: TestContainers + WireMock
   - 測試:
     - 完整 E2E 流程
     - ChatGPT API Mock 測試
     - 資料庫操作測試
   - 預估: 4-6 小時

#### 🟡 中優先級任務

4. **成本控制功能**
   - 新增配置:
     ```yaml
     llm:
       cost-control:
         daily-limit: 10.0  # USD
         monthly-limit: 100.0
         alert-threshold: 0.8
     ```
   - 實作: Token 使用監控和告警
   - 預估: 3-4 小時

5. **Prompt 優化**
   - 將 Prompt Template 移到配置檔案
   - 支持自定義 Prompt
   - A/B Testing 框架
   - 預估: 2-3 小時

6. **速率限制**
   - 工具: Bucket4j 或 Resilience4j
   - 目標: 防止 API 濫用
   - 預估: 2-3 小時

#### 🟢 低優先級任務

7. **監控和指標**
   - Prometheus + Grafana
   - 自定義指標: Token 使用、成本、延遲
   - 預估: 4-5 小時

8. **多 LLM 支持**
   - Claude Adapter
   - Gemini Adapter
   - 預估: 每個 4-6 小時

---

## 🛠️ 開發工作流程

### 1. 本地開發循環

```bash
# 1. 修改代碼
vim src/main/java/com/bddtool/...

# 2. 編譯（快速檢查）
mvn compile

# 3. 運行測試
mvn test

# 4. 重啟應用（如果修改了 Java 代碼）
pkill -f 'spring-boot:run'
mvn spring-boot:run &

# 5. 測試 API
curl -X POST http://localhost:8080/api/gherkin/generate \
  -H "Content-Type: application/json" \
  -d '{"userInput": "你的測試輸入", "featureTitle": "測試功能"}'
```

### 2. 使用 Mock LLM 的優勢

✅ **無需 API Key**: 完全免費
✅ **快速回應**: 500ms 延遲（可配置）
✅ **可預測**: 總是生成 5 個場景（4正1負）
✅ **可調試**: 結果固定，方便測試

### 3. Mock LLM 配置

在 `application-dev.yml` 中：

```yaml
llm:
  provider: mock  # 使用 Mock LLM
  mock:
    enabled: true
    delay-ms: 500        # 模擬 API 延遲
    scenario-count: 5    # 生成場景數量
```

**調整 Mock 行為**:

```yaml
# 更快的回應
llm.mock.delay-ms: 100

# 更多場景
llm.mock.scenario-count: 10
```

### 4. H2 資料庫管理

**訪問 Console**: http://localhost:8080/h2-console

- JDBC URL: `jdbc:h2:mem:bddtool_dev`
- Username: `sa`
- Password: (空白)

**常用查詢**:

```sql
-- 查看所有 Features
SELECT * FROM features;

-- 查看 Scenarios
SELECT s.*, f.title as feature_title 
FROM scenarios s 
JOIN features f ON s.feature_id = f.id;

-- 查看 Steps
SELECT * FROM steps;

-- 清空資料
TRUNCATE TABLE steps;
TRUNCATE TABLE scenarios;
TRUNCATE TABLE backgrounds;
TRUNCATE TABLE features;
```

### 5. 查看日誌

```bash
# 實時日誌
tail -f logs/spring.log

# 過濾特定內容
tail -f logs/spring.log | grep "LLM"
tail -f logs/spring.log | grep "ERROR"

# 查看最近的錯誤
grep "ERROR" logs/spring.log | tail -20
```

---

## 🧪 測試指南

### 手動測試流程

#### 完整 E2E 測試

```bash
# 1. 生成場景
FEATURE_ID=$(curl -s -X POST http://localhost:8080/api/gherkin/generate \
  -H "Content-Type: application/json" \
  -d '{
    "userInput": "測試用戶註冊功能：驗證郵箱、密碼強度、重複註冊檢查",
    "featureTitle": "用戶註冊"
  }' | jq -r '.featureId // empty')

echo "Generated scenarios"

# 2. 保存場景（選擇前3個）
SAVED_ID=$(curl -s -X POST http://localhost:8080/api/gherkin/save \
  -H "Content-Type: application/json" \
  -d '{
    "featureTitle": "用戶註冊",
    "featureDescription": "完整的用戶註冊流程測試",
    "scenarios": [],
    "selectedScenarioIndices": [0, 1, 2]
  }' | jq -r '.featureId')

echo "Saved Feature ID: $SAVED_ID"

# 3. 查詢 Feature
curl -s http://localhost:8080/api/gherkin/features/$SAVED_ID | jq '.title, .scenarios | length'

# 4. 匯出 .feature 檔案
curl -s -X POST http://localhost:8080/api/gherkin/export/$SAVED_ID \
  -H "Content-Type: application/json" \
  -d '{"path": "./test-features/register.feature"}' | jq '.message'

# 5. 驗證檔案
cat ./dev-features/features/用戶註冊.feature
```

#### 測試各個端點

```bash
# 1. 測試生成（最小輸入）
curl -X POST http://localhost:8080/api/gherkin/generate \
  -H "Content-Type: application/json" \
  -d '{
    "userInput": "測試登入功能的各種情況",
    "featureTitle": "登入"
  }'

# 2. 測試生成（完整輸入）
curl -X POST http://localhost:8080/api/gherkin/generate \
  -H "Content-Type: application/json" \
  -d '{
    "userInput": "測試登入功能：正常登入、錯誤密碼、帳號不存在、帳號被鎖定",
    "featureTitle": "用戶登入",
    "featureDescription": "完整的登入流程測試，包含各種邊界情況"
  }'

# 3. 測試保存（使用 indices）
curl -X POST http://localhost:8080/api/gherkin/save \
  -H "Content-Type: application/json" \
  -d '{
    "featureTitle": "測試功能",
    "scenarios": [],
    "selectedScenarioIndices": [0, 1]
  }'

# 4. 列出所有 Features
curl http://localhost:8080/api/gherkin/features | jq '.[] | {id, title, scenarioCount: (.scenarios | length)}'

# 5. 查詢特定 Feature
curl http://localhost:8080/api/gherkin/features/1 | jq '.'

# 6. 匯出
curl -X POST http://localhost:8080/api/gherkin/export/1 \
  -H "Content-Type: application/json" \
  -d '{"path": "./my-features/test.feature"}'
```

### 自動化測試腳本

創建一個測試腳本 `test-workflow.sh`:

```bash
#!/bin/bash

echo "🧪 BDD Tool E2E 測試"
echo "===================="

# 顏色輸出
GREEN='\033[0;32m'
RED='\033[0;31m'
NC='\033[0m' # No Color

BASE_URL="http://localhost:8080/api"

# Test 1: 生成場景
echo -e "\n📝 Test 1: 生成 Gherkin 場景"
RESPONSE=$(curl -s -X POST $BASE_URL/gherkin/generate \
  -H "Content-Type: application/json" \
  -d '{
    "userInput": "測試支付功能：信用卡支付、餘額不足、支付超時、退款流程",
    "featureTitle": "支付功能"
  }')

SCENARIOS=$(echo $RESPONSE | jq '.scenarios | length')
if [ "$SCENARIOS" -eq 5 ]; then
  echo -e "${GREEN}✓${NC} 成功生成 $SCENARIOS 個場景"
else
  echo -e "${RED}✗${NC} 場景數量錯誤: $SCENARIOS"
  exit 1
fi

# Test 2: 保存場景
echo -e "\n💾 Test 2: 保存選定的場景"
SAVE_RESPONSE=$(curl -s -X POST $BASE_URL/gherkin/save \
  -H "Content-Type: application/json" \
  -d '{
    "featureTitle": "支付功能",
    "featureDescription": "完整的支付流程測試",
    "scenarios": [],
    "selectedScenarioIndices": [0, 1, 2]
  }')

FEATURE_ID=$(echo $SAVE_RESPONSE | jq -r '.featureId')
if [ -n "$FEATURE_ID" ]; then
  echo -e "${GREEN}✓${NC} 成功保存 Feature ID: $FEATURE_ID"
else
  echo -e "${RED}✗${NC} 保存失敗"
  exit 1
fi

# Test 3: 查詢 Feature
echo -e "\n🔍 Test 3: 查詢 Feature 詳情"
FEATURE=$(curl -s $BASE_URL/gherkin/features/$FEATURE_ID)
TITLE=$(echo $FEATURE | jq -r '.title')
if [ "$TITLE" = "支付功能" ]; then
  echo -e "${GREEN}✓${NC} Feature 標題正確: $TITLE"
else
  echo -e "${RED}✗${NC} Feature 標題錯誤: $TITLE"
  exit 1
fi

# Test 4: 匯出檔案
echo -e "\n📤 Test 4: 匯出 .feature 檔案"
EXPORT_RESPONSE=$(curl -s -X POST $BASE_URL/gherkin/export/$FEATURE_ID \
  -H "Content-Type: application/json" \
  -d '{}')

FILE_PATH=$(echo $EXPORT_RESPONSE | jq -r '.path')
if [ -f "$FILE_PATH" ]; then
  echo -e "${GREEN}✓${NC} 檔案已匯出: $FILE_PATH"
  # 驗證檔案內容
  if grep -q "Feature: 支付功能" "$FILE_PATH"; then
    echo -e "${GREEN}✓${NC} 檔案內容正確"
  else
    echo -e "${RED}✗${NC} 檔案內容錯誤"
    exit 1
  fi
else
  echo -e "${RED}✗${NC} 檔案不存在: $FILE_PATH"
  exit 1
fi

# Test 5: 列出所有 Features
echo -e "\n📋 Test 5: 列出所有 Features"
FEATURES_COUNT=$(curl -s $BASE_URL/gherkin/features | jq '. | length')
if [ "$FEATURES_COUNT" -gt 0 ]; then
  echo -e "${GREEN}✓${NC} 共有 $FEATURES_COUNT 個 Features"
else
  echo -e "${RED}✗${NC} Features 數量錯誤"
  exit 1
fi

echo -e "\n${GREEN}✅ 所有測試通過！${NC}"
```

使用方式：

```bash
chmod +x test-workflow.sh
./test-workflow.sh
```

---

## 🐛 常見開發問題

### 問題 1: 應用啟動失敗

**症狀**: `mvn spring-boot:run` 失敗

**解決方案**:
```bash
# 1. 檢查端口是否被占用
lsof -i :8080
kill -9 <PID>

# 2. 清理並重新編譯
mvn clean compile

# 3. 檢查日誌
tail -f logs/spring.log
```

### 問題 2: API 返回 400 錯誤

**症狀**: `{"error": "VALIDATION_ERROR"}`

**原因**: 輸入驗證失敗

**解決方案**:
- `userInput` 必須 10-10000 字元
- `featureTitle` 必須 3-200 字元
- 檢查 JSON 格式是否正確

### 問題 3: H2 資料庫數據丟失

**原因**: `ddl-auto: create-drop` 每次重啟都會重建

**解決方案**:
```yaml
# application-dev.yml
spring:
  jpa:
    hibernate:
      ddl-auto: update  # 改為 update
```

### 問題 4: Mock LLM 場景不符合需求

**說明**: Mock LLM 生成固定格式的場景，不會根據輸入變化

**解決方案**:
- 開發時使用 Mock 驗證功能
- 需要真實場景時使用 ChatGPT
- 或修改 `MockLLMAdapter.java` 自定義場景

---

## 🎯 推薦的開發順序

### 本週（Sprint 5 Week 1）

1. **週一**: 設置測試框架
   - 添加測試依賴（JUnit 5, Mockito, AssertJ）
   - 創建測試基類和工具

2. **週二-週三**: Domain Layer 測試
   - GherkinFeature 測試
   - Scenario 測試
   - GherkinGenerationService 測試

3. **週四**: Application Layer 測試
   - Use Case 測試（Mock Port）
   - DTO 驗證測試

4. **週五**: Adapter Layer 測試
   - Controller 測試
   - Repository Adapter 測試
   - Mock LLM Adapter 測試

### 下週（Sprint 5 Week 2）

1. **週一**: 集成測試
   - E2E 測試
   - 資料庫測試（TestContainers）

2. **週二**: 重試機制
   - Spring Retry 配置
   - ChatGPT Adapter 重試邏輯

3. **週三-週四**: 成本控制
   - Token 使用監控
   - 成本限額實作
   - 告警機制

4. **週五**: 文檔和總結
   - 更新 README
   - Sprint 5 報告

---

## 📚 參考資源

### 內部文檔

- [README.md](README.md) - 專案概述和使用指南
- [SPRINT4_REPORT.md](SPRINT4_REPORT.md) - Sprint 4 總結
- [.env.example](.env.example) - 環境變數配置
- [架構指令檔案](.github/instructions/) - 各層開發規範

### 外部資源

- [Spring Boot 文檔](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [OpenAPI/Swagger](https://swagger.io/specification/)
- [Gherkin 語法](https://cucumber.io/docs/gherkin/)
- [六角形架構](https://alistair.cockburn.us/hexagonal-architecture/)

---

## 🤝 需要幫助？

如果遇到問題或需要協助：

1. 檢查 [故障排查](#-常見開發問題) 部分
2. 查看應用日誌: `tail -f logs/spring.log`
3. 檢查 H2 Console: http://localhost:8080/h2-console
4. 查看 Swagger UI: http://localhost:8080/swagger-ui.html

---

**Happy Coding! 🚀**

**最後更新**: 2025-10-15  
**下次 Sprint 規劃**: Sprint 5 - 測試和品質提升
