---
applyTo: 'src/main/java/com/bddtool/adapter'
---

# Adapter Layer 開發規範

## 架構原則

### Adapter Layer（外圈）
- ✅ 實作 Port 介面
- ✅ 依賴 Application Layer
- ✅ 包含所有框架相關代碼（Spring, JPA, HTTP 等）

## 編碼規範

### Java 編碼風格
- 使用 Java 17+ 特性
- 遵循 Google Java Style Guide
- 使用 record 類別作為 DTO（API 層）
- 使用 Optional 處理可能為空的返回值

### 命名規範
- Adapter 類別以 `Adapter` 結尾
- Controller 類別以 `Controller` 結尾
- Entity 類別以 `Entity` 結尾
- Mapper 類別以 `Mapper` 結尾
- 類別名稱使用 PascalCase
- 方法和變數使用 camelCase

### 注釋和文檔
- 所有 public 類別和方法必須有 Javadoc
- API 端點需要 Swagger/OpenAPI 註解
- 複雜的轉換邏輯需要註釋說明

### 錯誤處理
- 統一異常處理機制
- 將技術異常轉換為業務異常
- 適當的日誌記錄
- HTTP 錯誤碼要正確

## Adapter Layer 職責

### 輸入 Adapter（Primary/Driving Adapter）

#### REST Controller
- 接收 HTTP 請求
- 調用 Use Case
- 返回 HTTP 響應
- 使用 Spring Web 註解（@RestController, @RequestMapping 等）
- 範例：`GherkinController`

#### 全域異常處理
- 統一處理異常
- 返回標準錯誤格式
- 記錄錯誤日誌
- 範例：`GlobalExceptionHandler`

### 輸出 Adapter（Secondary/Driven Adapter）

#### Repository Adapter
- 實作 `GherkinRepositoryPort`
- 使用 JPA Repository
- Entity ↔ Domain Model 轉換
- 範例：`GherkinRepositoryAdapter`

#### LLM Adapter
- 實作 `LLMPort`
- 整合外部 LLM API（OpenAI, Claude 等）
- Prompt 設計與管理
- API 回應解析
- 範例：`ChatGPTAdapter`

#### File Storage Adapter
- 實作 `FileStoragePort`
- 檔案系統操作
- Gherkin 格式化
- 範例：`LocalFileStorageAdapter`, `GherkinFormatter`

## 設計原則

### 依賴規則
- Adapter 依賴 Application 和 Domain Layer
- 實作 Port 介面
- 可以使用框架註解（@Component, @Repository, @RestController 等）
- 包含所有技術實現細節

### 職責分離
- Adapter 只負責技術實現
- 不包含業務邏輯
- 資料轉換（External Format ↔ Domain Model）

### 可替換性
- 透過 Port 介面隔離
- 可以替換不同的技術實現
- 例如：H2 ↔ PostgreSQL, OpenAI ↔ Claude

## REST Controller 設計模式

### 標準結構
```java
@RestController
@RequestMapping("/api/gherkin")
public class GherkinController {
    private final GenerateGherkinUseCase generateUseCase;
    
    @Autowired
    public GherkinController(GenerateGherkinUseCase generateUseCase) {
        this.generateUseCase = generateUseCase;
    }
    
    @PostMapping("/generate")
    @Operation(summary = "生成 Gherkin 預覽")
    public ResponseEntity<GherkinPreviewResponse> generate(
        @Valid @RequestBody GenerateGherkinRequest request
    ) {
        var response = generateUseCase.execute(request);
        return ResponseEntity.ok(response);
    }
}
```

## Repository Adapter 設計模式

### 標準結構
```java
@Component
public class GherkinRepositoryAdapter implements GherkinRepositoryPort {
    private final JpaFeatureRepository jpaRepository;
    private final FeatureMapper mapper;
    
    @Autowired
    public GherkinRepositoryAdapter(
        JpaFeatureRepository jpaRepository,
        FeatureMapper mapper
    ) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }
    
    @Override
    public GherkinFeature save(GherkinFeature feature) {
        var entity = mapper.toEntity(feature);
        var saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }
}
```

## JPA Entity 設計

### 注意事項
- 使用 JPA 註解（@Entity, @Table, @Column 等）
- 建立適當的關聯關係（@OneToMany, @ManyToOne 等）
- 考慮 Cascade 和 Fetch 策略
- 與 Domain Model 分離

## Mapper 設計

### 職責
- Entity ↔ Domain Model 雙向轉換
- 處理 null 值
- 處理集合轉換
- 保持轉換邏輯清晰

## LLM Adapter 設計

### 關鍵點
- API Key 安全管理
- Prompt Template 設計
- 回應解析與驗證
- 錯誤處理與重試機制
- Rate Limiting
- 日誌記錄（不記錄敏感資訊）

## 技術框架使用

### Spring Framework
- 使用依賴注入（@Autowired）
- 使用 @Component, @Repository, @RestController
- 使用 @Transactional（資料庫操作）

### Spring Web
- RESTful API 設計
- 使用 @Valid 驗證
- 統一異常處理 @ControllerAdvice
- Swagger/OpenAPI 文檔

### Spring Data JPA
- JPA Repository
- Entity 設計
- 關聯關係映射
- Query Method

## 開發檢查清單

開發 Adapter Layer 時，請確認：

- [ ] 實作對應的 Port 介面
- [ ] 使用適當的框架註解
- [ ] REST API 遵循 RESTful 設計
- [ ] 所有端點都有 Swagger 註解
- [ ] 輸入驗證完整（@Valid）
- [ ] 異常處理完善
- [ ] Entity 和 Domain Model 正確轉換
- [ ] JPA 關聯關係正確配置
- [ ] 外部 API 調用有錯誤處理
- [ ] 敏感資訊（API Key）安全管理
- [ ] 適當的日誌記錄
- [ ] 可以透過替換 Adapter 切換實現
