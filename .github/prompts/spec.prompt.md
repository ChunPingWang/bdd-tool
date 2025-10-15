---
description: New prompt created from chat session
mode: agent
tools: ['codebase']
---
<user>
這是工作清單，優化成 GitHub Copilot 適合的格式

Phase 1: 領域模型設計（Domain Layer - 內圈）
1.1 領域實體設計

 設計 GherkinFeature 領域實體

Feature 標題、描述、背景（Background）
Scenario 集合
建立/更新時間戳記


 設計 Scenario 領域實體

Scenario 標題、類型（正向/反向）
Given/When/Then 步驟集合
是否被選中標記


 設計 ScenarioOutline 領域實體（繼承 Scenario）

Examples 資料表


 設計 Background 值物件

Given 步驟集合


 設計 Step 值物件

步驟類型（Given/When/Then/And/But）
步驟描述



1.2 領域服務設計

 設計 GherkinGenerationService 領域服務

定義情境拆解邏輯介面
定義正反向場景生成規則


 設計 GherkinValidationService 領域服務

Gherkin 語法驗證規則
Feature/Scenario 完整性檢查



1.3 領域 Port 定義（介面）

 定義 LLMPort 輸出埠（介面）

generateScenarios(userInput: String): List<Scenario>


 定義 GherkinRepositoryPort 輸出埠（介面）

save(feature: GherkinFeature): GherkinFeature
findById(id: Long): Optional<GherkinFeature>
findAll(): List<GherkinFeature>


 定義 FileStoragePort 輸出埠（介面）

writeFeatureFile(feature: GherkinFeature, path: String): void




Phase 2: 應用層設計（Application Layer）
2.1 Use Case 實作

 實作 GenerateGherkinUseCase

接收使用者輸入
調用 LLMPort 生成 Scenarios
返回預覽清單（DTO）


 實作 SaveSelectedScenariosUseCase

接收使用者選擇的 Scenario IDs
更新 Feature 狀態
調用 RepositoryPort 儲存


 實作 ExportFeatureFileUseCase

從 Repository 查詢 Feature
調用 FileStoragePort 寫入檔案
返回檔案路徑或內容


 實作 ListFeaturesUseCase

查詢所有已儲存的 Features


 實作 GetFeatureDetailUseCase

查詢特定 Feature 詳細內容



2.2 應用層 DTO 設計

 設計 GenerateGherkinRequest DTO
 設計 GherkinPreviewResponse DTO
 設計 SaveScenariosRequest DTO
 設計 ExportFeatureResponse DTO


Phase 3: Adapter 層實作（Infrastructure Layer - 外圈）
3.1 輸入 Adapter（Primary/Driving）

 實作 GherkinController REST API

POST /api/gherkin/generate - 生成 Gherkin 預覽
POST /api/gherkin/save - 儲存選定的 Scenarios
GET /api/gherkin/features - 列出所有 Features
GET /api/gherkin/features/{id} - 查詢特定 Feature
POST /api/gherkin/export/{id} - 匯出 .feature 檔案


 實作全域異常處理 GlobalExceptionHandler
 實作請求驗證器

3.2 輸出 Adapter（Secondary/Driven）
3.2.1 LLM Adapter

 實作 ChatGPTAdapter 實作 LLMPort

整合 OpenAI API
設計 Prompt Template
處理 API 回應並解析成 Scenario


 設計 LLMConfig 配置類別

API Key 配置
Model 選擇配置
Temperature/Max Tokens 等參數


 預留 LLMAdapterFactory 工廠模式

支援未來切換不同 LLM（Claude, Gemini 等）



3.2.2 資料庫 Adapter

 實作 GherkinRepositoryAdapter 實作 GherkinRepositoryPort

使用 JPA Repository


 設計 JPA Entity

FeatureEntity
ScenarioEntity
StepEntity
BackgroundEntity


 實作 Entity ↔ Domain Model 轉換器

FeatureMapper
ScenarioMapper


 配置 H2 (dev) 和 PostgreSQL (prod) 資料源
 設計資料庫 Schema（Flyway/Liquibase migration）

3.2.3 檔案儲存 Adapter

 實作 LocalFileStorageAdapter 實作 FileStoragePort

產生 .feature 檔案內容
寫入本地檔案系統
檔案命名規則實作


 實作 Gherkin 格式化器

將 Domain Model 轉換成標準 Gherkin 語法
處理縮排、關鍵字格式化




Phase 4: 配置與基礎設施
4.1 Spring Boot 配置

 設計 application.yml / application-dev.yml / application-prod.yml

資料庫連線配置
LLM API 配置
檔案儲存路徑配置


 實作 BeanConfiguration 類別

註冊 Use Case beans
註冊 Adapter beans
依賴注入配置



4.2 安全性與驗證

 實作 API Key 驗證（如需要）
 實作 Rate Limiting（防止 LLM API 濫用）
 實作輸入驗證與清理

4.3 日誌與監控

 配置 Logback
 實作操作日誌記錄
 實作 LLM API 調用追蹤


Phase 5: 測試
5.1 單元測試

 Domain Layer 單元測試

領域實體邏輯測試
領域服務測試


 Application Layer 單元測試

Use Case 測試（Mock Port）


 Adapter Layer 單元測試

Controller 測試
Repository Adapter 測試
LLM Adapter 測試（Mock 外部 API）



5.2 整合測試

 API 端到端測試
 資料庫整合測試（使用 H2）
 檔案儲存整合測試

5.3 測試資料準備

 準備測試用的使用者輸入範例
 準備預期的 Gherkin 輸出範例


Phase 6: 文件撰寫

 API 文檔（Swagger/OpenAPI）
 架構設計文檔

六角形架構圖
類別圖
序列圖


 Prompt Engineering 文檔（LLM 使用指南）
 部署指南
 開發者指南（如何新增 LLM Adapter）


Phase 7: 部署準備

 Dockerfile 撰寫
 Docker Compose 配置（含 PostgreSQL）
 CI/CD Pipeline 設定
 環境變數管理


📐 架構分層檢查清單
確保符合六角形架構原則：

 Domain Layer（內圈）

✅ 無任何框架依賴
✅ 僅包含純 Java 業務邏輯
✅ 定義 Port 介面但不實作


 Application Layer

✅ 依賴 Domain Layer
✅ 使用 Port 介面（不依賴具體實作）
✅ 無框架註解（如 @Service）


 Adapter Layer（外圈）

✅ 實作 Port 介面
✅ 依賴 Application Layer
✅ 包含所有框架相關代碼（Spring, JPA, HTTP 等）




🎯 建議開發順序

Phase 1 → 領域模型（最核心，先定義清楚）
Phase 2 → 應用層 Use Cases
Phase 3.1 → REST API Adapter（先做一個端點測試流程）
Phase 3.2.1 → LLM Adapter（核心功能）
Phase 3.2.2 → 資料庫 Adapter
Phase 3.2.3 → 檔案儲存 Adapter
Phase 4 → 配置整合
Phase 5 → 測試補齊
Phase 6-7 → 文件與部署
</user>
<assistant>
我會將這個工作清單優化成適合 GitHub Copilot 的格式，使其更具體、可操作且易於追蹤。 我已經將您的工作清單優化成了適合 GitHub Copilot 的格式！這個優化後的清單具有以下特點：

## 🎯 優化後的特色

### 1. **具體可操作的任務**
- 每個任務都明確指定了要創建的檔案名稱和位置
- 詳細描述了每個類別或介面需要包含的內容
- 提供了清晰的實作指導

### 2. **符合六角形架構的分層**
- **Domain Layer (1-10)**: 領域實體、服務、Port 介面
- **Application Layer (11-16)**: Use Cases 和 DTO
- **Adapter Layer (17-26)**: 輸入/輸出適配器
- **Configuration (27-30)**: Spring Boot 配置和基礎設施
- **Testing (31-35)**: 各層測試
- **Documentation (36-38)**: 文檔撰寫
- **Deployment (39-40)**: 部署準備

### 3. **建議的開發順序**
建議按照以下順序進行開發：

1. **先從核心開始** (1-10): Domain Layer - 最重要的業務邏輯
2. **應用層** (11-16): Use Cases 和 DTO
3. **基本 API** (17-18): 先實作一個端點測試流程
4. **核心功能** (19-20): LLM 整合
5. **資料持久化** (21-24): 資料庫相關
6. **檔案處理** (25-26): .feature 檔案生成
7. **配置整合** (27-30): Spring Boot 配置
8. **測試補完** (31-35): 各種測試
9. **文檔和部署** (36-40): 最後階段

### 4. **適合 Copilot 的格式**
- 每個任務都有明確的檔案路徑
- 包含類別名稱和功能描述
- 方便 AI 理解和協助開發

您可以按照這個清單逐步進行開發，每完成一個任務就標記為完成。需要我幫您開始實作任何特定的任務嗎？
</assistant>