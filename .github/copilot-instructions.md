# GitHub Copilot Instructions for BDD Tool Project

## 項目概述
這是一個基於六角形架構的 BDD (Behavior-Driven Development) 工具，用於生成和管理 Gherkin 格式的測試場景。項目使用 Spring Boot、JPA、OpenAI API 等技術棧。

## 架構原則

### 六角形架構分層
- **Domain Layer (內圈)**: 純 Java 業務邏輯，無框架依賴，定義 Port 介面但不實作
  - 詳細規範請參考：[domain.instructions.md](./instructions/domain.instructions.md)
- **Application Layer**: 依賴 Domain Layer，使用 Port 介面，無框架註解
  - 詳細規範請參考：[application.instructions.md](./instructions/application.instructions.md)
- **Adapter Layer (外圈)**: 實作 Port 介面，包含所有框架相關代碼
  - 詳細規範請參考：[adapter.instructions.md](./instructions/adapter.instructions.md)

### 依賴規則
- 內圈不依賴外圈
- Domain Layer 完全獨立，無任何框架依賴
- Application Layer 透過 Port 介面與外部世界互動
- Adapter Layer 實作 Port 介面，包含所有技術實現細節

## 開發任務清單

> 📋 **詳細的任務清單請參考**: [tasks.md](./tasks.md)
> 
> tasks.md 包含完整的 40 個開發任務，包括：
> - 每個任務的檔案路徑和詳細需求
> - 優先級標記（🔴高 🟡中 🟢低）
> - 預估工時和實際花費時間追蹤
> - 7個 Sprint 的詳細規劃
> - 進度統計和管理功能

## 編碼規範

詳細的編碼規範請參考各層級的專屬指令檔案：
- **Domain Layer**: [domain.instructions.md](./instructions/domain.instructions.md)
- **Application Layer**: [application.instructions.md](./instructions/application.instructions.md)
- **Adapter Layer**: [adapter.instructions.md](./instructions/adapter.instructions.md)

## 技術棧

### 核心框架
- **Spring Boot 3.x**: 主框架
- **Spring Web**: REST API
- **Spring Data JPA**: 資料持久化
- **Spring Security**: 安全性（如需要）

### 資料庫
- **H2**: 開發環境
- **PostgreSQL**: 生產環境
- **Flyway/Liquibase**: 資料庫遷移

### 外部整合
- **OpenAI API**: LLM 服務
- **Jackson**: JSON 處理

### 測試
- **JUnit 5**: 單元測試框架
- **Mockito**: Mock 框架
- **TestContainers**: 整合測試
- **WireMock**: API Mock

### 建構和部署
- **Maven**: 建構工具
- **Docker**: 容器化
- **GitHub Actions**: CI/CD

## 建議開發順序

1. **Phase 1** (Task 1-10): 領域模型 - 最核心，先定義清楚
2. **Phase 2** (Task 11-16): 應用層 Use Cases
3. **Phase 3.1** (Task 17-18): REST API Adapter - 先做一個端點測試流程
4. **Phase 3.2.1** (Task 19-20): LLM Adapter - 核心功能
5. **Phase 3.2.2** (Task 21-24): 資料庫 Adapter
6. **Phase 3.2.3** (Task 25-26): 檔案儲存 Adapter
7. **Phase 4** (Task 27-30): 配置整合
8. **Phase 5** (Task 31-35): 測試補齊
9. **Phase 6-7** (Task 36-40): 文件與部署

## 架構分層檢查清單

### Domain Layer（內圈）
- ✅ 無任何框架依賴
- ✅ 僅包含純 Java 業務邏輯
- ✅ 定義 Port 介面但不實作
- 📖 詳細規範：[domain.instructions.md](./instructions/domain.instructions.md)

### Application Layer
- ✅ 依賴 Domain Layer
- ✅ 使用 Port 介面（不依賴具體實作）
- ✅ 無框架註解（如 @Service）
- 📖 詳細規範：[application.instructions.md](./instructions/application.instructions.md)

### Adapter Layer（外圈）
- ✅ 實作 Port 介面
- ✅ 依賴 Application Layer
- ✅ 包含所有框架相關代碼（Spring, JPA, HTTP 等）
- 📖 詳細規範：[adapter.instructions.md](./instructions/adapter.instructions.md)

## GitHub Copilot 使用指導

### 提示詞建議
- 在生成代碼時，明確指定要實作的 Task 編號（參考 [tasks.md](./tasks.md)）
- 說明所在的架構層級（Domain/Application/Adapter）
- 提及相關的設計模式（如六角形架構、Repository Pattern）

### 範例提示詞
```
// 實作 Task 1: 創建 GherkinFeature 領域實體
// 請遵循六角形架構原則，這是 Domain Layer 的核心實體
// 不應該有任何框架依賴，純 Java 業務邏輯
```

## 專案結構範例

```
src/
├── main/
│   ├── java/
│   │   └── com/bddtool/
│   │       ├── domain/
│   │       │   ├── model/
│   │       │   ├── service/
│   │       │   └── port/
│   │       ├── application/
│   │       │   ├── usecase/
│   │       │   └── dto/
│   │       ├── adapter/
│   │       │   ├── in/web/
│   │       │   └── out/
│   │       │       ├── llm/
│   │       │       ├── persistence/
│   │       │       └── filestorage/
│   │       └── config/
│   └── resources/
│       ├── application.yml
│       └── db/migration/
└── test/
    └── java/
        └── com/bddtool/
```

## 工作流程指導

### 開發工作流程
1. **選擇任務**: 從 tasks.md 清單中選擇一個 Task
2. **閱讀需求**: 理解該 Task 的具體要求和檔案位置
3. **生成代碼**: 使用 GitHub Copilot 生成初始代碼
4. **驗證架構**: 確保符合六角形架構原則
5. **編寫測試**: 為新代碼編寫對應的測試
6. **標記完成**: 在 tasks.md 中勾選已完成的 Task

### 代碼審查要點
- 檢查依賴方向是否正確（內圈不依賴外圈）
- 確認介面和實作分離
- 驗證命名規範一致性
- 檢查錯誤處理機制
- 確保有適當的測試覆蓋率

## 額外資源

- 📋 **任務清單**: [tasks.md](./tasks.md) - 完整的 40 個開發任務和進度追蹤
- 📝 **需求規格**: [prompts/spec.prompt.md](./prompts/spec.prompt.md) - 原始需求和工作清單
- 🏗️ **架構文檔**: 待建立於 `docs/` 目錄
