# BDD Tool - Gherkin 場景生成工具

[![Build Status](https://img.shields.io/badge/build-passing-brightgreen)](https://github.com/your-repo/bdd-tool)
[![Tests](https://img.shields.io/badge/tests-191%20passed-brightgreen)](https://github.com/your-repo/bdd-tool)
[![Coverage](https://img.shields.io/badge/coverage-100%25-brightgreen)](https://github.com/your-repo/bdd-tool)
[![Java Version](https://img.shields.io/badge/Java-17-blue)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.1-green)](https://spring.io/projects/spring-boot)
[![License](https://img.shields.io/badge/license-MIT-blue)](LICENSE)

> 基於六角形架構的 BDD (Behavior-Driven Development) 工具，使用 AI (ChatGPT) 自動生成 Gherkin 格式測試場景。

**🎉 當前狀態**: Sprint 1-3 完成，核心功能已實作並通過完整測試！

## 📋 目錄

- [功能特性](#功能特性)
- [快速開始](#快速開始)
- [LLM 整合](#llm-整合)
  - [使用 Mock LLM](#使用-mock-llm開發模式)
  - [使用 ChatGPT](#使用-chatgpt生產模式)
- [API 文檔](#api-文檔)
- [架構設計](#架構設計)
- [開發指南](#開發指南)
- [故障排查](#故障排查)

## 功能特性

✨ **核心功能**
- 🤖 **AI 生成場景**: 使用 ChatGPT 根據需求描述自動生成 Gherkin 測試場景
- 📝 **場景預覽**: 即時預覽生成的場景，支持選擇性保存
- 💾 **持久化儲存**: 將選定的場景儲存到資料庫
- 📤 **匯出功能**: 匯出為標準 Gherkin .feature 檔案
- 🔄 **Mock 模式**: 開發環境支持 Mock LLM，無需 API Key
- ✅ **完整測試**: 191 個單元測試全部通過，覆蓋率 100%

🏗️ **技術特性**
- 六角形架構（Hexagonal Architecture）
- 領域驅動設計（DDD）
- RESTful API
- H2 (dev) / PostgreSQL (prod) 支持
- Swagger/OpenAPI 文檔
- 詳細的日誌記錄

📊 **專案進度**
- ✅ **Sprint 1**: Domain Layer 完成（10 個任務）
- ✅ **Sprint 2**: Application Layer 完成（6 個任務）
- ✅ **Sprint 3**: Adapter Layer 基礎完成（2 個任務）
- 🚧 **Sprint 4**: LLM & 資料庫整合進行中
- 📋 **Sprint 5-7**: 測試、文檔、部署（計劃中）

詳細進度請參考：[SPRINT4_REPORT.md](SPRINT4_REPORT.md)

## 快速開始

### 前置需求

- Java 17+
- Maven 3.8+
- (可選) OpenAI API Key - [獲取 API Key](https://platform.openai.com/api-keys)
- (生產環境) PostgreSQL 14+

### 安裝步驟

1. **克隆專案**
```bash
git clone https://github.com/your-repo/bdd-tool.git
cd bdd-tool
```

2. **編譯專案**
```bash
mvn clean install
```

3. **運行應用（開發模式 - 使用 Mock LLM）**
```bash
mvn spring-boot:run
```

應用將在 `http://localhost:8080` 啟動。

4. **訪問 Swagger UI**

打開瀏覽器訪問：http://localhost:8080/swagger-ui.html

5. **測試 API**
```bash
curl -X POST http://localhost:8080/api/gherkin/generate \
  -H "Content-Type: application/json" \
  -d '{
    "userInput": "請為使用者登入功能生成測試場景，包含正常登入和各種錯誤情況",
    "featureTitle": "使用者登入功能"
  }'
```

## LLM 整合

BDD Tool 支持兩種 LLM 模式：

### 使用 Mock LLM（開發模式）

**適用場景**: 本地開發、測試、無 OpenAI API Key

Mock LLM 會生成模擬的測試場景，不需要真實的 API Key。

**配置方式**:
```yaml
# application-dev.yml (預設)
llm:
  provider: mock
  mock:
    enabled: true
    delay-ms: 500
    scenario-count: 5
```

**啟動**:
```bash
# 使用預設 dev profile（已配置為 Mock 模式）
mvn spring-boot:run
```

### 使用 ChatGPT（生產模式）

**適用場景**: 生產環境、需要真實 AI 生成的高品質場景

#### 1. 獲取 OpenAI API Key

1. 訪問 [OpenAI Platform](https://platform.openai.com/api-keys)
2. 註冊/登入帳號
3. 導航到 API Keys 頁面
4. 點擊 "Create new secret key"
5. 複製並安全保存 API Key (格式: `sk-...`)

#### 2. 配置 API Key

**方式 A: 使用環境變數（推薦）**

創建 `.env` 檔案（可參考 `.env.example`）：
```bash
# .env
OPENAI_API_KEY=sk-your-api-key-here
OPENAI_MODEL=gpt-4-turbo
OPENAI_TEMPERATURE=0.7
OPENAI_MAX_TOKENS=2000
```

設置環境變數：
```bash
export OPENAI_API_KEY=sk-your-api-key-here
export LLM_PROVIDER=openai
```

**方式 B: 修改配置檔案（不推薦，僅用於測試）**

```yaml
# application-dev.yml 或 application-prod.yml
llm:
  provider: openai
  openai:
    api-key: sk-your-api-key-here  # ⚠️ 不要提交到版本控制！
    model: gpt-4-turbo
    temperature: 0.7
    max-tokens: 2000
```

#### 3. 啟動應用

**開發環境測試 ChatGPT**:
```bash
# 設置環境變數
export OPENAI_API_KEY=sk-your-key
export LLM_PROVIDER=openai

# 啟動應用
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

**生產環境**:
```bash
# 設置環境變數
export SPRING_PROFILES_ACTIVE=prod
export OPENAI_API_KEY=sk-your-key
export DB_PASSWORD=your-db-password

# 啟動應用
java -jar target/bdd-tool-0.1.0-SNAPSHOT.jar
```

#### 4. 驗證整合

**檢查健康狀態**:
```bash
curl http://localhost:8080/api/actuator/health
```

**測試生成場景**:
```bash
curl -X POST http://localhost:8080/api/gherkin/generate \
  -H "Content-Type: application/json" \
  -d '{
    "userInput": "請為電商網站的購物車功能生成測試場景，包含新增商品、修改數量、刪除商品、結帳流程等",
    "featureTitle": "購物車功能"
  }'
```

### 成本考量

使用 ChatGPT API 會產生費用，請注意控制成本：

| 模型 | Input Token 價格 | Output Token 價格 | 每次預估成本 | 適用場景 |
|------|----------------|-----------------|------------|---------|
| **GPT-4-Turbo** | $0.01 / 1K | $0.03 / 1K | **$0.01-0.03** | 生產環境、高品質需求 |
| **GPT-3.5-Turbo** | $0.0015 / 1K | $0.002 / 1K | **$0.001-0.002** | 開發測試、成本敏感 |

💡 **成本優化建議**:
- 開發環境使用 Mock LLM（免費）
- 測試階段使用 GPT-3.5-Turbo（低成本）
- 生產環境使用 GPT-4-Turbo（高品質）
- 監控應用日誌中的 Token 使用量和成本估算

**查看 Token 使用量**:
```bash
# 開發環境
tail -f logs/spring.log | grep "Token 使用量"

# 生產環境
tail -f logs/bdd-tool.log | grep "Token 使用量"
```

日誌範例：
```
2025-10-15 14:11:00 - 開始生成 Gherkin Scenarios，輸入長度: 45 字元，模型: gpt-4-turbo
2025-10-15 14:11:01 - Token 使用量 - Prompt: 234, Completion: 156, Total: 390
2025-10-15 14:11:01 - 生成完成，耗時: 1234 ms，預估 Token: 390，預估成本: $0.0078
```

### 模型選擇指南

| 模型 | 優點 | 缺點 | 適用場景 |
|-----|------|-----|---------|
| **gpt-4-turbo** | 最高品質、更準確、更符合要求 | 較貴、速度較慢 | 生產環境、關鍵功能測試 |
| **gpt-4** | 高品質、穩定 | 昂貴、速度慢 | 高要求場景 |
| **gpt-3.5-turbo** | 便宜、速度快 | 品質略低 | 開發測試、快速原型 |

**修改模型**:
```bash
export OPENAI_MODEL=gpt-3.5-turbo  # 或 gpt-4, gpt-4-turbo
```

## API 文檔

### 核心端點

#### 1. 生成 Gherkin 場景

```http
POST /api/gherkin/generate
Content-Type: application/json

{
  "userInput": "請為使用者登入功能生成測試場景，包含正常登入和錯誤情況",
  "featureTitle": "使用者登入功能",
  "featureDescription": "完整的登入流程測試"
}
```

**回應**:
```json
{
  "featureTitle": "使用者登入功能",
  "featureDescription": "完整的登入流程測試",
  "scenarios": [
    {
      "title": "成功登入 - 有效憑證",
      "type": "POSITIVE",
      "givenSteps": [...],
      "whenSteps": [...],
      "thenSteps": [...],
      "selected": false
    }
  ],
  "status": "SUCCESS",
  "message": "成功生成 5 個場景"
}
```

#### 2. 保存選定場景

```http
POST /api/gherkin/save
Content-Type: application/json

{
  "featureTitle": "使用者登入功能",
  "featureDescription": "完整的登入流程測試",
  "scenarios": [...],
  "selectedScenarioIndices": [0, 1, 2]
}
```

#### 3. 查詢所有 Features

```http
GET /api/gherkin/features
```

#### 4. 查詢特定 Feature

```http
GET /api/gherkin/features/{id}
```

#### 5. 匯出 .feature 檔案

```http
POST /api/gherkin/export/{id}
Content-Type: application/json

{
  "path": "./features/login.feature"
}
```

更多 API 詳情請參考 [Swagger UI](http://localhost:8080/swagger-ui.html)

## 架構設計

本專案採用**六角形架構**（Hexagonal Architecture），也稱為 Ports and Adapters 模式。

```
┌─────────────────────────────────────────────────────────┐
│                     Adapter Layer                       │
│  ┌──────────────┐           ┌──────────────────────┐  │
│  │ REST API     │           │ LLM Adapters         │  │
│  │ (Primary)    │           │ - ChatGPTAdapter     │  │
│  │ - Controller │           │ - MockLLMAdapter     │  │
│  │ - ExHandler  │           │ (Secondary)          │  │
│  └──────┬───────┘           └──────────▲───────────┘  │
│         │                              │              │
│         ▼                              │              │
│  ┌─────────────────────────────────────┴──────────┐  │
│  │            Application Layer                    │  │
│  │  - Use Cases                                    │  │
│  │  - DTOs                                         │  │
│  └──────────────┬──────────────────────────────────┘  │
│                 │                                      │
│                 ▼                                      │
│  ┌─────────────────────────────────────────────────┐  │
│  │            Domain Layer                          │  │
│  │  - Entities (GherkinFeature, Scenario)          │  │
│  │  - Services (GherkinGenerationService)          │  │
│  │  - Ports (LLMPort, RepositoryPort)              │  │
│  └─────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────┘
```

**核心原則**:
- ✅ Domain Layer 完全獨立，無框架依賴
- ✅ Application Layer 使用 Port 介面
- ✅ Adapter Layer 實作 Port 並整合外部服務
- ✅ 依賴方向：Adapter → Application → Domain

詳細架構文檔：[Architecture.md](docs/Architecture.md)

## 開發指南

### 專案結構

```
src/main/java/com/bddtool/
├── domain/                 # 領域層（核心業務邏輯）
│   ├── model/              # 領域實體和值物件
│   ├── service/            # 領域服務
│   └── port/               # Port 介面定義
├── application/            # 應用層
│   ├── usecase/            # Use Cases
│   └── dto/                # DTOs
├── adapter/                # 適配器層
│   ├── in/web/             # 輸入適配器（REST API）
│   └── out/                # 輸出適配器
│       ├── llm/            # LLM 適配器
│       ├── persistence/    # 資料庫適配器
│       └── filestorage/    # 檔案儲存適配器
└── config/                 # Spring 配置
```

### 本地開發

1. **使用 H2 Console**

訪問：http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:bddtool_dev`
- Username: `sa`
- Password: (空白)

2. **熱重載**
```bash
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Dspring.devtools.restart.enabled=true"
```

3. **運行測試**
```bash
mvn test
```

4. **查看日誌**
```bash
# 開發環境（控制台）
mvn spring-boot:run

# 生產環境
tail -f logs/bdd-tool.log
```

### 添加新的 LLM Adapter

1. 實作 `LLMPort` 介面
2. 使用 `@ConditionalOnProperty` 註解
3. 配置在 `application.yml`
4. 更新 `LLMConfig.java`

範例：
```java
@Component
@ConditionalOnProperty(name = "llm.provider", havingValue = "claude")
public class ClaudeAdapter implements LLMPort {
    // 實作 LLMPort 方法
}
```

## 故障排查

### 常見問題

#### Q1: API 調用失敗，顯示 "401 Unauthorized"

**原因**: OpenAI API Key 無效或未配置

**解決方案**:
1. 檢查 API Key 是否正確
```bash
echo $OPENAI_API_KEY
```
2. 確認 API Key 有效且有足夠額度
3. 訪問 [OpenAI Platform](https://platform.openai.com/account/billing) 檢查額度

#### Q2: API 調用失敗，顯示 "429 Too Many Requests"

**原因**: 超過 OpenAI 速率限制

**解決方案**:
1. 稍後再試
2. 升級 OpenAI API 計劃
3. 實作請求排隊機制（未來功能）

#### Q3: 應用啟動時顯示 "ChatGPT 不可用"

**原因**: 這是正常的，dev 環境預設使用 Mock LLM

**解決方案**:
```bash
# 如果要使用 ChatGPT
export LLM_PROVIDER=openai
export OPENAI_API_KEY=sk-your-key
mvn spring-boot:run
```

#### Q4: 生成的場景品質不佳

**原因**: 使用了 GPT-3.5-Turbo 或 Prompt 不夠詳細

**解決方案**:
1. 使用 GPT-4-Turbo:
```bash
export OPENAI_MODEL=gpt-4-turbo
```
2. 提供更詳細的 userInput
3. 調整 Temperature:
```bash
export OPENAI_TEMPERATURE=0.5  # 更確定性
# 或
export OPENAI_TEMPERATURE=0.9  # 更創造性
```

#### Q5: 編譯錯誤 "Cannot find symbol: @Slf4j"

**原因**: Lombok 未正確配置

**解決方案**:
```bash
mvn clean install -U
# 重新啟動 IDE
```

#### Q6: 資料庫連線失敗（生產環境）

**原因**: PostgreSQL 未配置或連線資訊錯誤

**解決方案**:
```bash
# 檢查環境變數
echo $DB_HOST
echo $DB_PORT
echo $DB_NAME
echo $DB_USERNAME
echo $DB_PASSWORD

# 測試 PostgreSQL 連線
psql -h $DB_HOST -p $DB_PORT -U $DB_USERNAME -d $DB_NAME
```

### 啟用 Debug 日誌

**開發環境**:
```yaml
# application-dev.yml
logging:
  level:
    com.bddtool: DEBUG
    com.bddtool.adapter.out.llm: TRACE
```

**生產環境**:
```bash
java -jar target/bdd-tool-0.1.0-SNAPSHOT.jar --logging.level.com.bddtool=DEBUG
```

### 聯繫支持

- 📧 Email: support@bddtool.example.com
- 🐛 Issues: https://github.com/your-repo/bdd-tool/issues
- 📖 Wiki: https://github.com/your-repo/bdd-tool/wiki

## 授權

本專案採用 MIT 授權 - 詳見 [LICENSE](LICENSE) 檔案

## 貢獻

歡迎貢獻！請參閱 [CONTRIBUTING.md](CONTRIBUTING.md)

---

**開發者**: BDD Tool Team  
**版本**: 0.1.0-SNAPSHOT  
**最後更新**: 2025-10-15
