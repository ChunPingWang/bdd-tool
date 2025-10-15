# 🔧 編譯錯誤快速修復指南

## 📊 錯誤總結

**總共**: 79 個編譯錯誤  
**詳細報告**: 參見 `.github/test-execution-report.md`

## 🎯 快速修復方案

由於錯誤太多且涉及多個文件的修改，建議採用以下方案之一：

### 方案 A：暫時移除 Swagger 註解（最快）⭐ 推薦

**優點**:
- 可以立即編譯通過
- 專注於核心功能測試
- 稍後再補回 Swagger 文檔

**步驟**:
1. 暫時註解掉或刪除 `GherkinController.java` 中的所有 Swagger imports 和註解
2. 修復其他領域模型相關錯誤（約20個）
3. 編譯並測試核心功能
4. 功能驗證後再添加 Swagger 支援

### 方案 B：完整修復（需要時間）

**需要修復的文件數量**: 至少 8 個文件  
**預估時間**: 30-40 分鐘

需要修復的文件：
1. `pom.xml` - 添加 Swagger 依賴
2. `GherkinController.java` - 保持 Swagger 註解
3. `MockLLMAdapter.java` - 修復 Step 創建（約10處）
4. `ChatGPTAdapter.java` - 修復 Step 訪問（約2處）
5. `FeatureMapper.java` - 修復 Step/Background（約5處）
6. `ScenarioMapper.java` - 修復 Step（約5處）
7. `DefaultGherkinGenerationService.java` - 修復 Feature 創建和介面實現（約10處）
8. `GherkinRepositoryAdapter.java` - 修復方法簽名（約3處）
9. `GenerateGherkinUseCase.java` - 修復 Background 訪問（1處）
10. `GetFeatureDetailUseCase.java` - 修復 Background 訪問（1處）

## 🚀 我的建議：方案 A

讓我先幫您快速驗證核心功能是否運作，步驟如下：

### Step 1: 移除 Swagger 註解

創建一個簡化版的 `GherkinController.java`（無 Swagger 註解）

### Step 2: 修復核心錯誤

只修復關鍵的 Domain Model 使用錯誤：
- `Step.of(type, description)` 創建方式
- `Background.of(steps)` 創建方式  
- `GherkinFeature.builder()` 使用方式
- Repository 方法簽名

### Step 3: 快速測試

```bash
mvn clean compile
mvn spring-boot:run
```

### Step 4: 測試 API

```bash
# 生成場景（Mock 模式）
curl -X POST http://localhost:8080/api/gherkin/generate \
  -H "Content-Type: application/json" \
  -d '{"userInput": "測試使用者登入功能"}'
```

## ❓ 您想要哪個方案？

**選項 1**: 🚀 使用方案 A（暫時移除 Swagger，快速驗證功能）  
**選項 2**: 🔧 使用方案 B（完整修復所有錯誤）  
**選項 3**: 📋 先看一下核心錯誤的修復範例，再決定

---

## 📝 如果選擇方案 A

我會：
1. 創建簡化版 Controller（無 Swagger）
2. 修復 Step 創建問題（使用 `Step.of()`）
3. 修復 Background 創建（使用 `Background.of()`）
4. 修復 GherkinFeature 創建（使用 Builder）
5. 修復 Repository 介面實現
6. 修復 Service 介面實現
7. 編譯並啟動測試

**預估時間**: 15-20 分鐘

---

## 📝 如果選擇方案 B

我會：
1. 先添加 Swagger 依賴到 pom.xml
2. 逐個修復所有文件的錯誤
3. 保留完整的 API 文檔註解
4. 編譯並測試

**預估時間**: 30-40 分鐘

---

## 🎯 我的建議

**推薦方案 A**，原因：
- ✅ 可以快速驗證核心功能
- ✅ 確認 LLM + Database 整合是否正常
- ✅ 確認 Flyway migration 是否成功
- ✅ 測試 API 端點是否運作
- ✅ Swagger 可以稍後補充

核心功能驗證後，我們可以在下一階段：
- 補充 Swagger 文檔
- 補充單元測試
- 補充整合測試

**請告訴我您的選擇！** 🙋
