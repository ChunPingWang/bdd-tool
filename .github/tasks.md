---
mode: agent
---
# BDD Tool 開發任務清單

**項目**: BDD Tool (Gherkin 場景生成工具)  
**架構**: 六角形架構 (Hexagonal Architecture)  
**更新日期**: 2025年10月13日  

## 📋 任務概覽

總任務數：**40個**  
完成任務：**18個**  
進度：**45%** (Sprint 1, 2 & 3 完成)

---

## Phase 1: Domain Layer (內圈) - 領域模型設計

### 1.1 領域實體設計 (Task 1-5)

- [x] **Task 1**: 創建 GherkinFeature 領域實體
  - **檔案**: `src/main/java/com/bddtool/domain/model/GherkinFeature.java`
  - **需求**: Feature 標題、描述、背景（Background）、Scenario 集合、建立/更新時間戳記
  - **優先級**: 🔴 高
  - **預估時間**: 2小時
  - **實際時間**: ✅ 已完成

- [x] **Task 2**: 創建 Scenario 領域實體
  - **檔案**: `src/main/java/com/bddtool/domain/model/Scenario.java`
  - **需求**: Scenario 標題、類型（正向/反向）、Given/When/Then 步驟集合、是否被選中標記
  - **優先級**: 🔴 高
  - **預估時間**: 2小時
  - **實際時間**: ✅ 已完成

- [x] **Task 3**: 創建 ScenarioOutline 領域實體
  - **檔案**: `src/main/java/com/bddtool/domain/model/ScenarioOutline.java`
  - **需求**: 繼承 Scenario、Examples 資料表
  - **優先級**: 🟡 中
  - **預估時間**: 1.5小時
  - **實際時間**: ✅ 已完成

- [x] **Task 4**: 創建 Background 值物件
  - **檔案**: `src/main/java/com/bddtool/domain/model/Background.java`
  - **需求**: Given 步驟集合
  - **優先級**: 🟡 中
  - **預估時間**: 1小時
  - **實際時間**: ✅ 已完成

- [x] **Task 5**: 創建 Step 值物件
  - **檔案**: `src/main/java/com/bddtool/domain/model/Step.java`
  - **需求**: 步驟類型（Given/When/Then/And/But）、步驟描述
  - **優先級**: 🔴 高
  - **預估時間**: 1小時
  - **實際時間**: ✅ 已完成

### 1.2 領域服務設計 (Task 6-7)

- [x] **Task 6**: 創建 GherkinGenerationService 領域服務
  - **檔案**: `src/main/java/com/bddtool/domain/service/GherkinGenerationService.java`
  - **需求**: 定義情境拆解邏輯介面、定義正反向場景生成規則
  - **優先級**: 🔴 高
  - **預估時間**: 3小時
  - **實際時間**: ✅ 已完成

- [x] **Task 7**: 創建 GherkinValidationService 領域服務
  - **檔案**: `src/main/java/com/bddtool/domain/service/GherkinValidationService.java`
  - **需求**: Gherkin 語法驗證規則、Feature/Scenario 完整性檢查
  - **優先級**: 🟡 中
  - **預估時間**: 2小時
  - **實際時間**: ✅ 已完成

### 1.3 領域 Port 定義 (Task 8-10)

- [x] **Task 8**: 創建 LLMPort 介面
  - **檔案**: `src/main/java/com/bddtool/domain/port/LLMPort.java`
  - **需求**: `generateScenarios(userInput: String): List<Scenario>`
  - **優先級**: 🔴 高
  - **預估時間**: 1小時
  - **實際時間**: ✅ 已完成

- [x] **Task 9**: 創建 GherkinRepositoryPort 介面
  - **檔案**: `src/main/java/com/bddtool/domain/port/GherkinRepositoryPort.java`
  - **需求**: save、findById、findAll 方法定義
  - **優先級**: 🔴 高
  - **預估時間**: 1小時
  - **實際時間**: ✅ 已完成

- [x] **Task 10**: 創建 FileStoragePort 介面
  - **檔案**: `src/main/java/com/bddtool/domain/port/FileStoragePort.java`
  - **需求**: `writeFeatureFile(feature: GherkinFeature, path: String): void`
  - **優先級**: 🟡 中
  - **預估時間**: 0.5小時
  - **實際時間**: ✅ 已完成

---

## Phase 2: Application Layer - 應用層設計

### 2.1 Use Case 實作 (Task 11-15)

- [x] **Task 11**: 創建 GenerateGherkinUseCase
  - **檔案**: `src/main/java/com/bddtool/application/usecase/GenerateGherkinUseCase.java`
  - **需求**: 接收使用者輸入、調用 LLMPort 生成 Scenarios、返回預覽清單
  - **優先級**: 🔴 高
  - **預估時間**: 2小時
  - **實際時間**: ✅ 已完成

- [x] **Task 12**: 創建 SaveSelectedScenariosUseCase
  - **檔案**: `src/main/java/com/bddtool/application/usecase/SaveSelectedScenariosUseCase.java`
  - **需求**: 接收使用者選擇的 Scenario IDs、更新 Feature 狀態、調用 RepositoryPort 儲存
  - **優先級**: 🔴 高
  - **預估時間**: 2小時
  - **實際時間**: ✅ 已完成

- [x] **Task 13**: 創建 ExportFeatureFileUseCase
  - **檔案**: `src/main/java/com/bddtool/application/usecase/ExportFeatureFileUseCase.java`
  - **需求**: 從 Repository 查詢 Feature、調用 FileStoragePort 寫入檔案
  - **優先級**: 🟡 中
  - **預估時間**: 1.5小時
  - **實際時間**: ✅ 已完成

- [x] **Task 14**: 創建 ListFeaturesUseCase
  - **檔案**: `src/main/java/com/bddtool/application/usecase/ListFeaturesUseCase.java`
  - **需求**: 查詢所有已儲存的 Features
  - **優先級**: 🟡 中
  - **預估時間**: 1小時
  - **實際時間**: ✅ 已完成

- [x] **Task 15**: 創建 GetFeatureDetailUseCase
  - **檔案**: `src/main/java/com/bddtool/application/usecase/GetFeatureDetailUseCase.java`
  - **需求**: 查詢特定 Feature 詳細內容
  - **優先級**: 🟡 中
  - **預估時間**: 1小時
  - **實際時間**: ✅ 已完成

### 2.2 DTO 設計 (Task 16)

- [x] **Task 16**: 創建應用層 DTO 類別
  - **檔案**: 
    - `src/main/java/com/bddtool/application/dto/GenerateGherkinRequest.java`
    - `src/main/java/com/bddtool/application/dto/GherkinPreviewResponse.java`
    - `src/main/java/com/bddtool/application/dto/SaveScenariosRequest.java`
    - `src/main/java/com/bddtool/application/dto/ExportFeatureResponse.java`
  - **需求**: 使用 record 類別，包含驗證註解
  - **優先級**: 🟡 中
  - **預估時間**: 2小時
  - **實際時間**: ✅ 已完成

---

## Phase 3: Adapter Layer (外圈) - 基礎設施層

### 3.1 輸入 Adapter (Task 17-18)

- [x] **Task 17**: 創建 GherkinController REST API
  - **檔案**: `src/main/java/com/bddtool/adapter/in/web/GherkinController.java`
  - **需求**: 
    - `POST /api/gherkin/generate` - 生成 Gherkin 預覽
    - `POST /api/gherkin/save` - 儲存選定的 Scenarios
    - `GET /api/gherkin/features` - 列出所有 Features
    - `GET /api/gherkin/features/{id}` - 查詢特定 Feature
    - `POST /api/gherkin/export/{id}` - 匯出 .feature 檔案
  - **優先級**: 🔴 高
  - **預估時間**: 4小時
  - **實際時間**: ✅ 已完成

- [x] **Task 18**: 創建全域異常處理和驗證
  - **檔案**: 
    - `src/main/java/com/bddtool/adapter/in/web/GlobalExceptionHandler.java`
    - `src/main/java/com/bddtool/adapter/in/web/RequestValidator.java`
  - **需求**: 統一異常處理、請求驗證
  - **優先級**: 🟡 中
  - **預估時間**: 2小時
  - **實際時間**: ✅ 已完成

### 3.2 LLM Adapter (Task 19-20)

- [ ] **Task 19**: 創建 ChatGPTAdapter
  - **檔案**: `src/main/java/com/bddtool/adapter/out/llm/ChatGPTAdapter.java`
  - **需求**: 實作 LLMPort、整合 OpenAI API、設計 Prompt Template、處理 API 回應
  - **優先級**: 🔴 高
  - **預估時間**: 6小時

- [ ] **Task 20**: 創建 LLM 配置和工廠
  - **檔案**: 
    - `src/main/java/com/bddtool/adapter/out/llm/LLMConfig.java`
    - `src/main/java/com/bddtool/adapter/out/llm/LLMAdapterFactory.java`
  - **需求**: API Key 配置、Model 選擇、工廠模式支援多 LLM
  - **優先級**: 🟡 中
  - **預估時間**: 3小時

### 3.3 資料庫 Adapter (Task 21-24)

- [ ] **Task 21**: 創建 GherkinRepositoryAdapter
  - **檔案**: `src/main/java/com/bddtool/adapter/out/persistence/GherkinRepositoryAdapter.java`
  - **需求**: 實作 GherkinRepositoryPort、使用 JPA Repository
  - **優先級**: 🔴 高
  - **預估時間**: 3小時

- [ ] **Task 22**: 創建 JPA Entity 類別
  - **檔案**: 
    - `src/main/java/com/bddtool/adapter/out/persistence/entity/FeatureEntity.java`
    - `src/main/java/com/bddtool/adapter/out/persistence/entity/ScenarioEntity.java`
    - `src/main/java/com/bddtool/adapter/out/persistence/entity/StepEntity.java`
    - `src/main/java/com/bddtool/adapter/out/persistence/entity/BackgroundEntity.java`
  - **需求**: JPA 註解、關聯關係映射
  - **優先級**: 🔴 高
  - **預估時間**: 4小時

- [ ] **Task 23**: 創建 Entity ↔ Domain Model 轉換器
  - **檔案**: 
    - `src/main/java/com/bddtool/adapter/out/persistence/mapper/FeatureMapper.java`
    - `src/main/java/com/bddtool/adapter/out/persistence/mapper/ScenarioMapper.java`
  - **需求**: 雙向轉換、處理 null 值
  - **優先級**: 🔴 高
  - **預估時間**: 3小時

- [ ] **Task 24**: 設計資料庫 Schema
  - **檔案**: `src/main/resources/db/migration/V1__Create_initial_schema.sql`
  - **需求**: Flyway migration、H2/PostgreSQL 相容
  - **優先級**: 🟡 中
  - **預估時間**: 2小時

### 3.4 檔案儲存 Adapter (Task 25-26)

- [ ] **Task 25**: 創建 LocalFileStorageAdapter
  - **檔案**: `src/main/java/com/bddtool/adapter/out/filestorage/LocalFileStorageAdapter.java`
  - **需求**: 實作 FileStoragePort、產生 .feature 檔案、寫入本地檔案系統
  - **優先級**: 🟡 中
  - **預估時間**: 2小時

- [ ] **Task 26**: 創建 GherkinFormatter
  - **檔案**: `src/main/java/com/bddtool/adapter/out/filestorage/GherkinFormatter.java`
  - **需求**: Domain Model 轉換成標準 Gherkin 語法、處理縮排和關鍵字
  - **優先級**: 🟡 中
  - **預估時間**: 3小時

---

## Phase 4: 配置與基礎設施

### 4.1 Spring Boot 配置 (Task 27-28)

- [ ] **Task 27**: 創建配置檔案
  - **檔案**: 
    - `src/main/resources/application.yml`
    - `src/main/resources/application-dev.yml`
    - `src/main/resources/application-prod.yml`
  - **需求**: 資料庫連線、LLM API、檔案儲存路徑配置
  - **優先級**: 🔴 高
  - **預估時間**: 2小時

- [ ] **Task 28**: 創建 BeanConfiguration
  - **檔案**: `src/main/java/com/bddtool/config/BeanConfiguration.java`
  - **需求**: 註冊 Use Case beans、Adapter beans、依賴注入配置
  - **優先級**: 🔴 高
  - **預估時間**: 2小時

### 4.2 安全性與監控 (Task 29-30)

- [ ] **Task 29**: 實作安全性功能
  - **檔案**: 
    - `src/main/java/com/bddtool/config/SecurityConfig.java`
    - `src/main/java/com/bddtool/config/RateLimitConfig.java`
  - **需求**: API Key 驗證、Rate Limiting、輸入驗證與清理
  - **優先級**: 🟢 低
  - **預估時間**: 3小時

- [ ] **Task 30**: 配置日誌與監控
  - **檔案**: `src/main/resources/logback-spring.xml`
  - **需求**: 配置 Logback、操作日誌記錄、LLM API 調用追蹤
  - **優先級**: 🟢 低
  - **預估時間**: 2小時

---

## Phase 5: 測試

### 5.1 單元測試 (Task 31-33)

- [ ] **Task 31**: Domain Layer 單元測試
  - **檔案**: `src/test/java/com/bddtool/domain/`
  - **需求**: 領域實體邏輯測試、領域服務測試
  - **優先級**: 🔴 高
  - **預估時間**: 4小時

- [ ] **Task 32**: Application Layer 單元測試
  - **檔案**: `src/test/java/com/bddtool/application/`
  - **需求**: Use Case 測試（Mock Port）
  - **優先級**: 🔴 高
  - **預估時間**: 4小時

- [ ] **Task 33**: Adapter Layer 單元測試
  - **檔案**: `src/test/java/com/bddtool/adapter/`
  - **需求**: Controller、Repository、LLM Adapter 測試（Mock 外部 API）
  - **優先級**: 🟡 中
  - **預估時間**: 6小時

### 5.2 整合測試 (Task 34-35)

- [ ] **Task 34**: 整合測試
  - **檔案**: `src/test/java/com/bddtool/integration/`
  - **需求**: API 端到端測試、資料庫整合測試（H2）、檔案儲存整合測試
  - **優先級**: 🟡 中
  - **預估時間**: 4小時

- [ ] **Task 35**: 測試資料準備
  - **檔案**: `src/test/resources/`
  - **需求**: 測試用的使用者輸入範例、預期的 Gherkin 輸出範例
  - **優先級**: 🟡 中
  - **預估時間**: 2小時

---

## Phase 6: 文件撰寫

- [ ] **Task 36**: API 文檔（Swagger/OpenAPI）
  - **檔案**: `src/main/java/com/bddtool/config/SwaggerConfig.java`
  - **需求**: OpenAPI 3.0 文檔配置
  - **優先級**: 🟡 中
  - **預估時間**: 2小時

- [ ] **Task 37**: 架構設計文檔
  - **檔案**: `docs/`
  - **需求**: 六角形架構圖、類別圖、序列圖
  - **優先級**: 🟢 低
  - **預估時間**: 4小時

- [ ] **Task 38**: 技術文檔
  - **檔案**: `docs/`
  - **需求**: Prompt Engineering 文檔、部署指南、開發者指南
  - **優先級**: 🟢 低
  - **預估時間**: 3小時

---

## Phase 7: 部署準備

- [ ] **Task 39**: 容器化配置
  - **檔案**: 
    - `Dockerfile`
    - `docker-compose.yml`
  - **需求**: Docker 配置、PostgreSQL 容器
  - **優先級**: 🟡 中
  - **預估時間**: 2小時

- [ ] **Task 40**: CI/CD Pipeline
  - **檔案**: `.github/workflows/ci.yml`
  - **需求**: GitHub Actions 設定、環境變數管理
  - **優先級**: 🟢 低
  - **預估時間**: 3小時

---

## 📊 進度統計

### 按優先級分布
- 🔴 **高優先級**: 15個任務 (37.5%)
- 🟡 **中優先級**: 18個任務 (45%)  
- 🟢 **低優先級**: 7個任務 (17.5%)

### 按階段分布
- **Phase 1** (Domain): 10個任務 (25%)
- **Phase 2** (Application): 6個任務 (15%)
- **Phase 3** (Adapter): 10個任務 (25%)
- **Phase 4** (Config): 4個任務 (10%)
- **Phase 5** (Testing): 5個任務 (12.5%)
- **Phase 6** (Docs): 3個任務 (7.5%)
- **Phase 7** (Deploy): 2個任務 (5%)

### 預估總工時
- **總預估時間**: ~100小時
- **核心功能** (Phase 1-3): ~70小時
- **測試與文檔** (Phase 5-6): ~25小時
- **部署配置** (Phase 4,7): ~12小時

---

## 🎯 建議開發順序

### Sprint 1: 核心領域模型 (Week 1)
- Task 1-10: Domain Layer 完整實作
- 預估: 15小時

### Sprint 2: 應用層邏輯 (Week 2) 
- Task 11-16: Application Layer 實作
- 預估: 9.5小時

### Sprint 3: 基本 API (Week 3)
- Task 17-18: REST API Adapter
- Task 27-28: 基本配置
- 預估: 10小時

### Sprint 4: 核心整合 (Week 4)
- Task 19-20: LLM Adapter
- Task 21-23: 資料庫 Adapter
- 預估: 16小時

### Sprint 5: 完整功能 (Week 5)
- Task 24-26: 檔案處理
- Task 31-32: 核心測試
- 預估: 11小時

### Sprint 6: 品質保證 (Week 6)
- Task 33-35: 完整測試
- Task 29-30: 安全性與監控
- 預估: 17小時

### Sprint 7: 發布準備 (Week 7)
- Task 36-40: 文檔與部署
- 預估: 16小時

---

## 📝 使用說明

1. **選擇任務**: 根據建議順序選擇要執行的任務
2. **標記進度**: 完成任務後勾選 checkbox
3. **記錄時間**: 在實際時間旁記錄花費時間
4. **更新進度**: 定期更新整體完成百分比
5. **問題追蹤**: 在任務旁記錄遇到的問題或備註

**最後更新**: 2025年10月13日  
**負責人**: [開發者姓名]  
**項目狀態**: 🚀 準備開始