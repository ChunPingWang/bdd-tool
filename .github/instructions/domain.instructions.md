---
applyTo: 'src/main/java/com/bddtool/domain'
---

# Domain Layer 開發規範

## 架構原則

### Domain Layer（內圈）
- ✅ 無任何框架依賴
- ✅ 僅包含純 Java 業務邏輯
- ✅ 定義 Port 介面但不實作

## 編碼規範

### Java 編碼風格
- 使用 Java 17+ 特性
- 遵循 Google Java Style Guide
- 使用 record 類別作為值物件（如 Step, Background）
- 使用 Optional 處理可能為空的返回值

### 命名規範
- 類別名稱使用 PascalCase
- 方法和變數使用 camelCase
- 常數使用 UPPER_SNAKE_CASE
- 包名使用小寫點分隔

### 注釋和文檔
- 所有 public 類別和方法必須有 Javadoc
- 複雜邏輯需要內聯註釋說明
- 領域概念需要清楚的文檔說明

### 錯誤處理
- 使用自定義領域異常類別
- 異常應該具有業務意義
- 適當的日誌記錄

## Domain Layer 職責

### 領域實體（Entity）
- 包含業務邏輯和狀態
- 具有唯一識別碼（如 GherkinFeature）
- 負責維護自身的不變性約束
- 範例：`GherkinFeature`, `Scenario`, `ScenarioOutline`

### 值物件（Value Object）
- 使用 record 類別實現
- 不可變對象
- 透過值相等性比較
- 範例：`Step`, `Background`

### 領域服務（Domain Service）
- 包含跨多個實體的業務邏輯
- 無狀態服務
- 不依賴任何框架
- 範例：`GherkinGenerationService`, `GherkinValidationService`

### Port 介面（Output Port）
- 定義領域需要的外部能力
- 只定義介面，不實作
- 由 Adapter 層實作
- 範例：`LLMPort`, `GherkinRepositoryPort`, `FileStoragePort`

## 設計原則

### 依賴規則
- Domain Layer 不依賴任何外層
- 不引入任何框架相關的 annotation（如 @Service, @Component）
- 不引入 JPA、Spring、Jackson 等依賴

### 純粹性
- 所有類別都是 POJO
- 業務邏輯完全獨立於技術實現
- 可以在沒有框架的情況下單元測試

## 開發檢查清單

開發 Domain Layer 時，請確認：

- [ ] 沒有使用任何框架註解
- [ ] 沒有引入框架相關依賴
- [ ] 所有 public 方法都有 Javadoc
- [ ] 使用 record 作為值物件
- [ ] 使用 Optional 處理可能為空的返回值
- [ ] Port 介面只定義方法簽名
- [ ] 領域邏輯封裝在實體或服務中
- [ ] 異常類別具有業務意義
