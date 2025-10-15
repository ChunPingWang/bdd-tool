package com.bddtool.domain.service;

import com.bddtool.domain.model.Background;
import com.bddtool.domain.model.GherkinFeature;
import com.bddtool.domain.model.Scenario;
import com.bddtool.domain.model.Step;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * GherkinValidationService 領域服務
 * 
 * 負責 Gherkin 語法驗證和完整性檢查的領域服務。
 * 確保生成或編輯的 Feature 和 Scenario 符合 Gherkin 語法規範和最佳實踐。
 * 遵循六角形架構原則，這是純業務邏輯介面，不包含任何框架依賴。
 * 
 * 職責：
 * 1. 驗證 Gherkin 語法的正確性
 * 2. 檢查 Feature 和 Scenario 的完整性
 * 3. 驗證步驟的邏輯順序和語義
 * 4. 提供驗證結果和改進建議
 */
public interface GherkinValidationService {

    /**
     * 驗證結果類型枚舉
     */
    enum ValidationLevel {
        /** 錯誤：必須修正才能使用 */
        ERROR,
        /** 警告：建議修正但不強制 */
        WARNING,
        /** 資訊：提示性訊息 */
        INFO
    }

    /**
     * 驗證問題記錄
     * 包含問題的詳細資訊和位置
     */
    record ValidationIssue(
        ValidationLevel level,
        String code,
        String message,
        String location,
        String suggestion
    ) {
        /**
         * 創建驗證問題
         */
        public ValidationIssue {
            if (level == null) {
                throw new IllegalArgumentException("Level cannot be null");
            }
            code = code != null ? code : "";
            message = message != null ? message : "";
            location = location != null ? location : "";
            suggestion = suggestion != null ? suggestion : "";
        }

        /**
         * 創建錯誤級別的問題
         * 
         * @param code 錯誤代碼
         * @param message 錯誤訊息
         * @param location 問題位置
         * @return 驗證問題
         */
        public static ValidationIssue error(String code, String message, String location) {
            return new ValidationIssue(ValidationLevel.ERROR, code, message, location, "");
        }

        /**
         * 創建警告級別的問題
         * 
         * @param code 警告代碼
         * @param message 警告訊息
         * @param location 問題位置
         * @param suggestion 改進建議
         * @return 驗證問題
         */
        public static ValidationIssue warning(String code, String message, String location, String suggestion) {
            return new ValidationIssue(ValidationLevel.WARNING, code, message, location, suggestion);
        }

        /**
         * 創建資訊級別的問題
         * 
         * @param message 資訊訊息
         * @return 驗證問題
         */
        public static ValidationIssue info(String message) {
            return new ValidationIssue(ValidationLevel.INFO, "", message, "", "");
        }

        /**
         * 判斷是否為錯誤
         * 
         * @return true 如果是錯誤級別
         */
        public boolean isError() {
            return level == ValidationLevel.ERROR;
        }

        /**
         * 判斷是否為警告
         * 
         * @return true 如果是警告級別
         */
        public boolean isWarning() {
            return level == ValidationLevel.WARNING;
        }
    }

    /**
     * 驗證結果
     * 包含所有驗證問題和整體狀態
     */
    record ValidationResult(
        boolean valid,
        List<ValidationIssue> issues
    ) {
        /**
         * 創建驗證結果
         */
        public ValidationResult {
            issues = issues != null ? List.copyOf(issues) : List.of();
        }

        /**
         * 創建成功的驗證結果
         * 
         * @return 驗證結果
         */
        public static ValidationResult success() {
            return new ValidationResult(true, List.of());
        }

        /**
         * 創建失敗的驗證結果
         * 
         * @param issues 驗證問題列表
         * @return 驗證結果
         */
        public static ValidationResult failure(List<ValidationIssue> issues) {
            return new ValidationResult(false, issues);
        }

        /**
         * 獲取所有錯誤
         * 
         * @return 錯誤列表
         */
        public List<ValidationIssue> getErrors() {
            return issues.stream()
                .filter(ValidationIssue::isError)
                .toList();
        }

        /**
         * 獲取所有警告
         * 
         * @return 警告列表
         */
        public List<ValidationIssue> getWarnings() {
            return issues.stream()
                .filter(ValidationIssue::isWarning)
                .toList();
        }

        /**
         * 判斷是否有錯誤
         * 
         * @return true 如果有錯誤
         */
        public boolean hasErrors() {
            return !getErrors().isEmpty();
        }

        /**
         * 判斷是否有警告
         * 
         * @return true 如果有警告
         */
        public boolean hasWarnings() {
            return !getWarnings().isEmpty();
        }
    }

    /**
     * 驗證 GherkinFeature 的完整性和正確性
     * 
     * 檢查項目包括：
     * - Feature 標題是否存在且不為空
     * - 是否包含至少一個 Scenario
     * - Background 如果存在，是否有效
     * - 所有 Scenario 是否有效
     * - 是否符合 Gherkin 最佳實踐
     * 
     * @param feature 要驗證的 Feature
     * @return 驗證結果
     */
    ValidationResult validateFeature(GherkinFeature feature);

    /**
     * 驗證 Scenario 的完整性和正確性
     * 
     * 檢查項目包括：
     * - Scenario 標題是否存在且不為空
     * - 是否包含必要的步驟（至少有 Given 和 Then）
     * - 步驟的邏輯順序是否正確（Given → When → Then）
     * - 步驟類型是否正確使用
     * - And/But 是否正確連接前一個步驟
     * 
     * @param scenario 要驗證的 Scenario
     * @return 驗證結果
     */
    ValidationResult validateScenario(Scenario scenario);

    /**
     * 驗證 Background 的正確性
     * 
     * 檢查項目包括：
     * - 是否只包含 Given 步驟（可以有 And/But）
     * - 步驟內容是否有意義
     * 
     * @param background 要驗證的 Background
     * @return 驗證結果
     */
    ValidationResult validateBackground(Background background);

    /**
     * 驗證步驟列表的邏輯順序
     * 
     * 確保步驟遵循正確的順序：Given → When → Then
     * And 和 But 必須跟在相同類型的主要步驟之後
     * 
     * @param steps 步驟列表
     * @return 驗證結果
     */
    ValidationResult validateStepSequence(List<Step> steps);

    /**
     * 驗證步驟內容的語義正確性
     * 
     * 檢查項目包括：
     * - Given 步驟應描述前置條件或狀態
     * - When 步驟應描述動作或事件
     * - Then 步驟應描述預期結果或斷言
     * - 步驟描述是否清晰且可理解
     * 
     * @param step 要驗證的步驟
     * @return 驗證結果
     */
    ValidationResult validateStepSemantics(Step step);

    /**
     * 檢查 Feature 是否符合 Gherkin 最佳實踐
     * 
     * 檢查項目包括：
     * - Feature 描述是否提供足夠的業務背景
     * - Scenario 標題是否清晰且具描述性
     * - 步驟是否使用領域語言（Domain Language）
     * - 是否避免技術實現細節
     * - Scenario 是否過於冗長（建議不超過 10 個步驟）
     * 
     * @param feature 要檢查的 Feature
     * @return 驗證結果（包含警告和建議）
     */
    ValidationResult checkBestPractices(GherkinFeature feature);

    /**
     * 驗證 Scenario 標題的唯一性
     * 
     * 在同一個 Feature 中，Scenario 標題應該是唯一的
     * 
     * @param feature 包含 Scenario 的 Feature
     * @return 驗證結果
     */
    ValidationResult validateScenarioTitleUniqueness(GherkinFeature feature);

    /**
     * 檢查步驟是否過於技術化
     * 
     * Gherkin 步驟應該使用業務語言，避免過多的技術細節
     * 例如：應該說「使用者登入」而不是「發送 POST 請求到 /api/login」
     * 
     * @param steps 要檢查的步驟列表
     * @return 驗證結果（包含改進建議）
     */
    ValidationResult checkStepBusinessLanguage(List<Step> steps);

    /**
     * 檢查 Scenario 的複雜度
     * 
     * 過於複雜的 Scenario 應該拆分為多個較小的 Scenario
     * 檢查項目包括：
     * - 步驟數量（建議不超過 10 個）
     * - When 步驟數量（通常應該只有 1 個）
     * - Then 步驟是否過多（建議不超過 5 個）
     * 
     * @param scenario 要檢查的 Scenario
     * @return 驗證結果（包含複雜度分析）
     */
    ValidationResult checkScenarioComplexity(Scenario scenario);

    /**
     * 驗證步驟是否使用了禁用的關鍵字或模式
     * 
     * 某些關鍵字或模式應該避免使用，例如：
     * - 在步驟中使用「和」「或」等邏輯連接詞（應該拆分為多個步驟）
     * - 使用模糊的詞語如「等等」「之類」
     * 
     * @param steps 要檢查的步驟列表
     * @return 驗證結果
     */
    ValidationResult checkForbiddenPatterns(List<Step> steps);

    /**
     * 檢查是否有重複的步驟
     * 
     * 重複的步驟可能表示應該使用 Background 或 Scenario Outline
     * 
     * @param feature 要檢查的 Feature
     * @return 驗證結果（包含重複步驟的位置）
     */
    ValidationResult checkDuplicateSteps(GherkinFeature feature);

    /**
     * 驗證步驟描述的可讀性
     * 
     * 檢查項目包括：
     * - 步驟長度是否適中（建議不超過 100 字元）
     * - 是否使用清晰的語言
     * - 是否包含必要的上下文資訊
     * 
     * @param step 要檢查的步驟
     * @return 驗證結果
     */
    ValidationResult checkStepReadability(Step step);

    /**
     * 獲取所有支援的驗證規則代碼
     * 
     * @return 驗證規則代碼集合
     */
    Set<String> getSupportedValidationCodes();

    /**
     * 根據驗證規則代碼獲取詳細說明
     * 
     * @param code 驗證規則代碼
     * @return 規則說明，如果代碼不存在則返回空字串
     */
    String getValidationRuleDescription(String code);

    /**
     * 執行完整的驗證流程
     * 
     * 對 Feature 執行所有可用的驗證規則，包括：
     * - 基本語法驗證
     * - 完整性檢查
     * - 最佳實踐檢查
     * - 複雜度分析
     * 
     * @param feature 要驗證的 Feature
     * @param includeWarnings 是否包含警告級別的問題
     * @return 完整的驗證結果
     */
    ValidationResult performFullValidation(GherkinFeature feature, boolean includeWarnings);
}
