# 🧪 BDD Tool 測試執行報告

**日期**: 2025年10月14日  
**階段**: Sprint 4 完成後測試  
**狀態**: ⚠️ 編譯失敗 - 需要修復  

## 📋 測試計劃

### ✅ 已完成
1. 創建 Spring Boot 主程序 (`BddToolApplication.java`)
2. 配置 LLM Config 屬性類
3. 創建 DefaultGherkinGenerationService 實現
4. 更新 application.yml 配置為 Mock 模式

### ❌ 編譯錯誤總結

**總共 79 個編譯錯誤**，主要分為以下類別：

#### 1. **缺少 Swagger/OpenAPI 依賴** (45個錯誤)
- **位置**: `GherkinController.java`
- **問題**: 缺少 `springdoc-openapi-starter-webmvc-ui` 依賴
- **影響**: 所有 API 文檔註解無法編譯
- **修復**: 在 `pom.xml` 添加依賴

```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.3.0</version>
</dependency>
```

#### 2. **Domain Model API 不一致** (24個錯誤)

##### 2.1 Step 類問題 (12個錯誤)
- **問題**: `Step` 是 record 類，建構子是私有的，應該使用 `new Step(...)`
- **位置**: 
  - `MockLLMAdapter.java`
  - `ChatGPTAdapter.java`
  - `FeatureMapper.java`
  - `ScenarioMapper.java`
- **修復**: 使用 `new Step(StepType.GIVEN, "description")` 替代私有建構子調用

##### 2.2 Background 類問題 (4個錯誤)
- **問題**: `Background.getSteps()` 方法不存在，record 應該用 `steps()`
- **位置**: 
  - `GenerateGherkinUseCase.java`
  - `GetFeatureDetailUseCase.java`
  - `DefaultGherkinGenerationService.java`
  - `FeatureMapper.java`
- **修復**: 將 `getSteps()` 改為 `steps()`

##### 2.3 Step record 訪問器問題 (8個錯誤)
- **問題**: record 的訪問器是 `type()` 和 `description()`，不是 `getType()` 和 `getDescription()`
- **位置**:
  - `MockLLMAdapter.java`
  - `ChatGPTAdapter.java`
  - `FeatureMapper.java`
  - `ScenarioMapper.java`
- **修復**: 使用 record 訪問器 `step.type()` 和 `step.description()`

#### 3. **GherkinFeature 建構子問題** (1個錯誤)
- **位置**: `DefaultGherkinGenerationService.java:91`
- **問題**: `GherkinFeature` 使用 Builder 模式，不是直接建構子
- **修復**: 使用 Builder 模式創建

```java
return GherkinFeature.builder()
    .title(title)
    .description(description)
    .background(background)
    .scenarios(allScenarios)
    .build();
```

#### 4. **GherkinRepositoryPort 介面不匹配** (3個錯誤)
- **位置**: `GherkinRepositoryAdapter.java`
- **問題**:
  - 缺少 `findAllPaged(int, int)` 方法實現
  - `deleteById` 返回類型應該是 `boolean` 不是 `void`
  - `findByTitle` 返回類型應該是 `List<GherkinFeature>` 不是 `Optional<GherkinFeature>`

#### 5. **GherkinGenerationService 介面不匹配** (6個錯誤)
- **位置**: `DefaultGherkinGenerationService.java`
- **問題**: 缺少 `extractEntitiesAndActions(String)` 方法實現
- **修復**: 實現缺失的抽象方法

## 🔧 修復優先級

### 🔴 高優先級（阻止編譯）

1. **添加 Swagger 依賴** - 1分鐘
2. **修復 Step record 訪問** - 5分鐘
3. **修復 Background.steps()** - 2分鐘
4. **修復 GherkinFeature Builder** - 3分鐘
5. **實現缺失的介面方法** - 10分鐘

### 🟡 中優先級

6. **修復 Repository 方法簽名** - 5分鐘
7. **修復 Service 實現** - 10分鐘

## 📝 修復步驟

### Step 1: 添加 Swagger 依賴

編輯 `pom.xml`，在 `<dependencies>` 區塊添加：

```xml
<!-- Swagger/OpenAPI Documentation -->
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.3.0</version>
</dependency>
```

### Step 2: 修復 Domain Model 訪問

#### 2.1 Step 使用 record 語法

**錯誤用法**:
```java
new Step(StepType.GIVEN, "description")  // ❌ 私有建構子
step.getType()  // ❌ 不是 getter
step.getDescription()  // ❌ 不是 getter
```

**正確用法**:
```java
new Step(StepType.GIVEN, "description")  // ✅ public 建構子
step.type()  // ✅ record 訪問器
step.description()  // ✅ record 訪問器
```

#### 2.2 Background 使用 record 語法

**錯誤用法**:
```java
background.getSteps()  // ❌
new Background(steps)  // ❌ 私有建構子
```

**正確用法**:
```java
background.steps()  // ✅
new Background(steps)  // ✅ - 檢查 record 定義
```

### Step 3: 修復 GherkinFeature 創建

**錯誤用法**:
```java
new GherkinFeature(null, title, description, background, scenarios)
```

**正確用法**:
```java
GherkinFeature.builder()
    .title(title)
    .description(description)
    .background(background)
    .scenarios(scenarios)
    .build()
```

### Step 4: 修復 Repository 介面實現

需要實現:
- `List<GherkinFeature> findAllPaged(int page, int size)`
- `boolean deleteById(Long id)` - 返回 boolean
- `List<GherkinFeature> findByTitle(String title)` - 返回 List

### Step 5: 修復 Service 介面實現

需要實現:
- `Map<String, List<String>> extractEntitiesAndActions(String userInput)`

## 🎯 修復後測試計劃

修復所有編譯錯誤後：

### 階段 1: 編譯測試
```bash
mvn clean compile
```
**預期**: ✅ 編譯成功

### 階段 2: 啟動測試
```bash
mvn spring-boot:run
```
**預期**: 
- ✅ 應用啟動成功
- ✅ Flyway migration 執行
- ✅ H2 資料庫初始化
- ✅ Mock LLM 配置生效

### 階段 3: API 測試

#### 3.1 健康檢查
```bash
curl http://localhost:8080/api/actuator/health
```

#### 3.2 生成 Gherkin 場景（Mock 模式）
```bash
curl -X POST http://localhost:8080/api/gherkin/generate \
  -H "Content-Type: application/json" \
  -d '{
    "userInput": "測試使用者登入功能",
    "featureTitle": "使用者登入",
    "generationStrategy": "BOTH"
  }'
```

**預期回應**:
```json
{
  "id": null,
  "title": "使用者登入",
  "description": "測試使用者登入功能",
  "scenarios": [
    {
      "id": 1,
      "title": "成功登入（正向場景）",
      "type": "POSITIVE",
      "givenSteps": [...],
      "whenSteps": [...],
      "thenSteps": [...]
    }
  ],
  "status": "SUCCESS"
}
```

#### 3.3 儲存場景
```bash
curl -X POST http://localhost:8080/api/gherkin/save \
  -H "Content-Type: application/json" \
  -d '{
    "featureId": 1,
    "selectedScenarioIds": [1, 2, 3]
  }'
```

#### 3.4 查詢所有 Features
```bash
curl http://localhost:8080/api/gherkin/features
```

#### 3.5 查詢特定 Feature
```bash
curl http://localhost:8080/api/gherkin/features/1
```

### 階段 4: 資料庫驗證

訪問 H2 Console:
```
http://localhost:8080/api/h2-console
```

**連線資訊**:
- JDBC URL: `jdbc:h2:mem:bddtool_dev`
- Username: `sa`
- Password: (空)

**驗證 SQL**:
```sql
-- 檢查表是否創建
SELECT * FROM features;
SELECT * FROM scenarios;
SELECT * FROM steps;
SELECT * FROM backgrounds;

-- 檢查索引
SELECT * FROM INFORMATION_SCHEMA.INDEXES 
WHERE TABLE_NAME IN ('FEATURES', 'SCENARIOS', 'STEPS', 'BACKGROUNDS');
```

## 📊 成功標準

### ✅ 編譯成功
- 無編譯錯誤
- 所有類別正確打包

### ✅ 啟動成功
- Spring Boot 啟動
- Flyway migration 完成
- H2 資料庫可訪問
- Mock LLM 運作

### ✅ API 可用
- 所有端點返回正確響應
- JSON 格式正確
- 錯誤處理適當

### ✅ 資料持久化
- Feature 可以儲存
- Scenario 可以查詢
- 關聯關係正確

## 🚀 下一步

修復完成並測試通過後：

1. **Sprint 5**: 實作檔案儲存功能
2. **Sprint 6**: 補充測試（單元測試、整合測試）
3. **考慮**: 切換到真實 OpenAI API 測試

## 📌 備註

- 目前使用 **Mock LLM** 模式（無需 API Key）
- H2 **記憶體資料庫**（重啟後資料消失）
- 開發模式：詳細日誌輸出
- Swagger UI: `http://localhost:8080/api/swagger-ui.html`

---

**預估修復時間**: 30-40 分鐘  
**預估測試時間**: 20-30 分鐘  
**總計**: ~1 小時
