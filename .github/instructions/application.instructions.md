---
applyTo: 'src/main/java/com/bddtool/application'
---

# Application Layer 開發規範

## 架構原則

### Application Layer
- ✅ 依賴 Domain Layer
- ✅ 使用 Port 介面（不依賴具體實作）
- ✅ 無框架註解（如 @Service）

## 編碼規範

### Java 編碼風格
- 使用 Java 17+ 特性
- 遵循 Google Java Style Guide
- 使用 record 類別作為 DTO
- 使用 Optional 處理可能為空的返回值

### 命名規範
- Use Case 類別以 `UseCase` 結尾
- DTO 類別以 `Request` 或 `Response` 結尾
- 類別名稱使用 PascalCase
- 方法和變數使用 camelCase
- 包名使用小寫點分隔

### 注釋和文檔
- 所有 public 類別和方法必須有 Javadoc
- Use Case 需要清楚說明使用場景
- DTO 需要說明各欄位用途

### 錯誤處理
- 將領域異常轉換為應用層異常（如需要）
- 適當的日誌記錄
- 驗證輸入資料

## Application Layer 職責

### Use Case
- 協調領域物件完成業務流程
- 透過 Port 介面與外部世界互動
- 不包含業務規則（委派給 Domain）
- 輸入輸出使用 DTO
- 範例：`GenerateGherkinUseCase`, `SaveSelectedScenariosUseCase`

### DTO（Data Transfer Object）
- 使用 record 類別實現
- 用於跨層傳遞資料
- 包含驗證註解（如 @NotNull, @NotBlank）
- 與領域模型分離
- 範例：`GenerateGherkinRequest`, `GherkinPreviewResponse`

## 設計原則

### 依賴規則
- Application Layer 依賴 Domain Layer
- 透過 Port 介面使用外部能力
- 不依賴 Adapter Layer 的具體實作
- 不引入框架相關的 annotation（如 @Service）

### 職責分離
- Use Case 只負責編排流程
- 業務邏輯在 Domain Layer
- 資料轉換（Domain ↔ DTO）在此層處理

### 測試友善
- Use Case 可以透過 Mock Port 進行單元測試
- 不需要啟動框架即可測試

## Use Case 設計模式

### 標準結構
```java
public class SomeUseCase {
    private final SomePort port;
    
    // 建構子注入（無 @Autowired）
    public SomeUseCase(SomePort port) {
        this.port = port;
    }
    
    // 主要執行方法
    public ResponseDTO execute(RequestDTO request) {
        // 1. 驗證輸入
        // 2. 調用 Domain Service 或 Repository
        // 3. 轉換為 DTO 返回
    }
}
```

## DTO 設計模式

### 使用 record 類別
```java
// Request DTO
public record SomeRequest(
    @NotBlank String field1,
    @NotNull Integer field2
) {}

// Response DTO
public record SomeResponse(
    String id,
    String status,
    List<ItemDTO> items
) {}
```

## 開發檢查清單

開發 Application Layer 時，請確認：

- [ ] 沒有使用框架註解（@Service, @Component 等）
- [ ] Use Case 透過建構子注入 Port 介面
- [ ] 不直接依賴 Adapter Layer 的實作
- [ ] DTO 使用 record 類別
- [ ] DTO 包含適當的驗證註解
- [ ] 所有 public 方法都有 Javadoc
- [ ] Use Case 只負責編排，不包含業務邏輯
- [ ] 輸入驗證完整
- [ ] 異常處理適當
