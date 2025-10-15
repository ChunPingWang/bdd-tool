# Application Layer (應用層)

## 📋 概述

Application Layer 是六角形架構中的應用邏輯層，負責協調 Domain Layer 和 Adapter Layer 之間的互動。

## 🎯 職責

- 定義應用程式的 Use Cases（用例）
- 協調領域物件完成業務流程
- 透過 Port 介面與外部世界互動
- 處理資料轉換（Domain Model ↔ DTO）
- **不包含業務邏輯**（委派給 Domain Layer）

## 📁 目錄結構

```
application/
├── usecase/                          # Use Cases
│   ├── GenerateGherkinUseCase.java   # 生成 Gherkin 場景
│   ├── SaveSelectedScenariosUseCase.java   # 儲存選定場景
│   ├── ExportFeatureFileUseCase.java # 匯出 Feature 檔案
│   ├── ListFeaturesUseCase.java      # 列出所有 Features
│   └── GetFeatureDetailUseCase.java  # 獲取 Feature 詳情
└── dto/                              # Data Transfer Objects
    ├── GenerateGherkinRequest.java   # 生成請求 DTO
    ├── GherkinPreviewResponse.java   # 預覽回應 DTO
    ├── SaveScenariosRequest.java     # 儲存請求 DTO
    ├── SaveScenariosResponse.java    # 儲存回應 DTO
    ├── ExportFeatureResponse.java    # 匯出回應 DTO
    ├── FeatureListResponse.java      # Feature 列表回應 DTO
    ├── FeatureDetailResponse.java    # Feature 詳情回應 DTO
    ├── ScenarioDTO.java              # Scenario DTO
    └── StepDTO.java                  # Step DTO
```

## 🔧 Use Cases

### 1. GenerateGherkinUseCase

**職責**: 生成 Gherkin 場景預覽

**流程**:
1. 接收使用者輸入（`GenerateGherkinRequest`）
2. 調用 `GherkinGenerationService` 生成 Feature
3. 將 Domain Model 轉換為 DTO
4. 返回預覽結果（`GherkinPreviewResponse`）

**依賴**:
- `LLMPort` - 與 LLM 服務互動
- `GherkinGenerationService` - 領域服務

### 2. SaveSelectedScenariosUseCase

**職責**: 儲存使用者選定的場景

**流程**:
1. 接收儲存請求（`SaveScenariosRequest`）
2. 查詢或創建 `GherkinFeature`
3. 更新選中的 Scenarios
4. 調用 `GherkinRepositoryPort` 儲存
5. 返回儲存結果（`SaveScenariosResponse`）

**依賴**:
- `GherkinRepositoryPort` - 資料持久化

### 3. ExportFeatureFileUseCase

**職責**: 匯出 Feature 為 .feature 檔案

**流程**:
1. 從 Repository 查詢 Feature
2. 驗證 Feature 完整性
3. 調用 `FileStoragePort` 寫入檔案
4. 返回匯出結果（`ExportFeatureResponse`）

**依賴**:
- `GherkinRepositoryPort` - 查詢 Feature
- `FileStoragePort` - 檔案操作

### 4. ListFeaturesUseCase

**職責**: 列出所有已儲存的 Features

**流程**:
1. 調用 `GherkinRepositoryPort.findAll()`
2. 將 Domain Model 轉換為 Summary DTO
3. 返回列表回應（`FeatureListResponse`）

**依賴**:
- `GherkinRepositoryPort` - 查詢所有 Features

### 5. GetFeatureDetailUseCase

**職責**: 獲取特定 Feature 的詳細資訊

**流程**:
1. 接收 Feature ID
2. 調用 `GherkinRepositoryPort.findById()`
3. 將 Domain Model 轉換為詳細 DTO
4. 返回詳細資訊（`FeatureDetailResponse`）

**依賴**:
- `GherkinRepositoryPort` - 查詢 Feature

## 📦 DTO 設計原則

### Request DTOs
- 使用 `record` 類別
- 包含驗證註解（`@NotNull`, `@NotBlank`, `@Size` 等）
- 提供緊湊構造函數進行驗證
- 提供靜態工廠方法方便創建

### Response DTOs
- 使用 `record` 類別
- 包含狀態碼和訊息
- 包含時間戳
- 提供靜態工廠方法（如 `success()`, `failure()`）

## 🏗️ 架構原則

### ✅ 遵循的原則

1. **無框架依賴**
   - 不使用 `@Service`, `@Component` 等註解
   - 透過建構子注入依賴
   - 純 Java 類別

2. **依賴反轉**
   - 依賴 Port 介面，不依賴具體實作
   - 不依賴 Adapter Layer

3. **單一職責**
   - 每個 Use Case 只負責一個用例
   - 不包含業務邏輯（委派給 Domain）

4. **資料轉換**
   - 負責 Domain Model ↔ DTO 的轉換
   - 使用私有方法進行轉換

### ❌ 禁止的做法

1. ❌ 使用框架註解（`@Service`, `@Autowired` 等）
2. ❌ 直接依賴 Adapter Layer 的實作
3. ❌ 在 Use Case 中包含業務邏輯
4. ❌ 直接操作資料庫或外部服務（必須透過 Port）

## 🧪 測試策略

Use Cases 應該透過 Mock Port 介面進行單元測試：

```java
@Test
void shouldGenerateGherkinSuccessfully() {
    // Given
    LLMPort mockLLMPort = mock(LLMPort.class);
    GherkinGenerationService mockService = mock(GherkinGenerationService.class);
    GenerateGherkinUseCase useCase = new GenerateGherkinUseCase(mockLLMPort, mockService);
    
    // When
    GherkinPreviewResponse response = useCase.execute(request);
    
    // Then
    assertThat(response.status()).isEqualTo("SUCCESS");
}
```

## 📝 命名規範

- **Use Case 類別**: 以 `UseCase` 結尾（如 `GenerateGherkinUseCase`）
- **Request DTO**: 以 `Request` 結尾（如 `GenerateGherkinRequest`）
- **Response DTO**: 以 `Response` 結尾（如 `GherkinPreviewResponse`）
- **執行方法**: 統一使用 `execute()` 方法名

## 🔄 資料流

```
外部請求 → Controller (Adapter)
    ↓
Request DTO → Use Case (Application)
    ↓
Domain Model ← Port Interface → Domain Service
    ↓
Response DTO → Controller (Adapter)
    ↓
HTTP 回應
```

## 📚 相關文檔

- [Domain Layer 開發規範](../../.github/instructions/domain.instructions.md)
- [Application Layer 開發規範](../../.github/instructions/application.instructions.md)
- [Adapter Layer 開發規範](../../.github/instructions/adapter.instructions.md)
- [任務清單](../../.github/tasks.md)

---

**最後更新**: 2025年10月14日  
**狀態**: ✅ Sprint 2 完成
