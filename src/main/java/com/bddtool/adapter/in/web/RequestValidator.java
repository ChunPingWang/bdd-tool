package com.bddtool.adapter.in.web;

import java.util.regex.Pattern;

/**
 * RequestValidator
 * 
 * 請求驗證器，提供通用的輸入驗證邏輯。
 * 這是 Adapter Layer 的輔助類別，用於在 Controller 層進行額外的驗證。
 * 
 * 遵循六角形架構原則：
 * - 這是 Adapter Layer 的工具類別
 * - 不包含業務邏輯（業務規則在 Domain Layer）
 * - 僅負責技術層面的輸入驗證
 * 
 * 使用場景：
 * - Controller 中需要額外的驗證邏輯
 * - 補充 @Valid 註解無法處理的驗證規則
 * - 提供可重用的驗證方法
 */
public class RequestValidator {

    // 檔案路徑驗證：不允許包含 .. 或特殊字元（防止路徑遍歷攻擊）
    private static final Pattern FILE_PATH_PATTERN = 
        Pattern.compile("^[a-zA-Z0-9_/\\-\\.]+$");
    
    // Feature 名稱驗證：允許字母、數字、空格、中文、基本標點符號
    private static final Pattern FEATURE_NAME_PATTERN = 
        Pattern.compile("^[\\w\\s\\u4e00-\\u9fa5\\p{Punct}]+$");
    
    // Gherkin 關鍵字
    private static final String[] GHERKIN_KEYWORDS = {
        "Feature", "Scenario", "Given", "When", "Then", "And", "But", "Background"
    };

    /**
     * 私有建構子，防止實例化
     */
    private RequestValidator() {
        throw new IllegalStateException("Utility class - do not instantiate");
    }

    /**
     * 驗證字串不為空且長度在範圍內
     * 
     * @param value 要驗證的字串
     * @param fieldName 欄位名稱（用於錯誤訊息）
     * @param minLength 最小長度
     * @param maxLength 最大長度
     * @throws IllegalArgumentException 如果驗證失敗
     */
    public static void validateStringLength(
        String value,
        String fieldName,
        int minLength,
        int maxLength
    ) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(
                fieldName + " 不能為空"
            );
        }

        int length = value.trim().length();
        if (length < minLength) {
            throw new IllegalArgumentException(
                String.format("%s 長度不能少於 %d 個字元（目前：%d）", 
                    fieldName, minLength, length)
            );
        }

        if (length > maxLength) {
            throw new IllegalArgumentException(
                String.format("%s 長度不能超過 %d 個字元（目前：%d）", 
                    fieldName, maxLength, length)
            );
        }
    }

    /**
     * 驗證使用者輸入（用於 Gherkin 生成）
     * 
     * @param userInput 使用者輸入
     * @throws IllegalArgumentException 如果驗證失敗
     */
    public static void validateUserInput(String userInput) {
        validateStringLength(userInput, "使用者輸入", 10, 10000);
        
        // 檢查是否包含基本的測試場景描述
        String trimmed = userInput.trim().toLowerCase();
        if (trimmed.length() < 20) {
            throw new IllegalArgumentException(
                "使用者輸入內容太簡短，請提供更詳細的測試場景描述（至少 20 個字元）"
            );
        }
    }

    /**
     * 驗證 Feature 標題
     * 
     * @param featureTitle Feature 標題
     * @throws IllegalArgumentException 如果驗證失敗
     */
    public static void validateFeatureTitle(String featureTitle) {
        validateStringLength(featureTitle, "Feature 標題", 3, 200);
        
        if (!FEATURE_NAME_PATTERN.matcher(featureTitle).matches()) {
            throw new IllegalArgumentException(
                "Feature 標題包含不允許的特殊字元"
            );
        }
    }

    /**
     * 驗證檔案路徑
     * 
     * 防止路徑遍歷攻擊（Path Traversal）
     * 
     * @param filePath 檔案路徑
     * @throws IllegalArgumentException 如果驗證失敗
     */
    public static void validateFilePath(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("檔案路徑不能為空");
        }

        String trimmed = filePath.trim();
        
        // 不允許包含 ..（防止路徑遍歷）
        if (trimmed.contains("..")) {
            throw new IllegalArgumentException(
                "檔案路徑不能包含 '..'（路徑遍歷攻擊）"
            );
        }

        // 驗證路徑格式
        if (!FILE_PATH_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException(
                "檔案路徑格式不正確，只允許字母、數字、底線、斜線、連字號和點號"
            );
        }

        // 檔案路徑長度限制
        if (trimmed.length() > 500) {
            throw new IllegalArgumentException(
                "檔案路徑長度不能超過 500 個字元"
            );
        }
    }

    /**
     * 驗證 Feature ID
     * 
     * @param featureId Feature ID
     * @throws IllegalArgumentException 如果驗證失敗
     */
    public static void validateFeatureId(Long featureId) {
        if (featureId == null) {
            throw new IllegalArgumentException("Feature ID 不能為空");
        }

        if (featureId <= 0) {
            throw new IllegalArgumentException(
                "Feature ID 必須是正整數（目前：" + featureId + "）"
            );
        }
    }

    /**
     * 驗證 Scenario ID 列表
     * 
     * @param scenarioIds Scenario ID 列表
     * @throws IllegalArgumentException 如果驗證失敗
     */
    public static void validateScenarioIds(java.util.List<Long> scenarioIds) {
        if (scenarioIds == null || scenarioIds.isEmpty()) {
            throw new IllegalArgumentException(
                "至少需要選擇一個 Scenario"
            );
        }

        for (Long id : scenarioIds) {
            if (id == null || id <= 0) {
                throw new IllegalArgumentException(
                    "Scenario ID 必須是正整數（發現無效 ID：" + id + "）"
                );
            }
        }

        // 檢查是否有重複的 ID
        long distinctCount = scenarioIds.stream().distinct().count();
        if (distinctCount != scenarioIds.size()) {
            throw new IllegalArgumentException(
                "Scenario ID 列表包含重複的 ID"
            );
        }
    }

    /**
     * 驗證生成策略
     * 
     * @param strategy 策略字串（如 "all", "positive_only" 等）
     * @throws IllegalArgumentException 如果驗證失敗
     */
    public static void validateGenerationStrategy(String strategy) {
        if (strategy == null || strategy.trim().isEmpty()) {
            // 策略可選，為空時使用預設值
            return;
        }

        String trimmed = strategy.trim().toLowerCase();
        String[] validStrategies = {"all", "positive_only", "negative_only"};
        
        boolean isValid = false;
        for (String validStrategy : validStrategies) {
            if (validStrategy.equals(trimmed)) {
                isValid = true;
                break;
            }
        }

        if (!isValid) {
            throw new IllegalArgumentException(
                "無效的生成策略：" + strategy + 
                "（允許的值：all, positive_only, negative_only）"
            );
        }
    }

    /**
     * 清理使用者輸入
     * 
     * 移除潛在的危險字元，但保留業務需要的內容
     * 
     * @param input 原始輸入
     * @return 清理後的輸入
     */
    public static String sanitizeInput(String input) {
        if (input == null) {
            return null;
        }

        // 移除控制字元（除了換行和 tab）
        String sanitized = input.replaceAll("[\\p{Cntrl}&&[^\r\n\t]]", "");
        
        // 移除多餘的空白
        sanitized = sanitized.trim();
        
        return sanitized;
    }

    /**
     * 驗證 Gherkin 內容是否包含必要的關鍵字
     * 
     * 這是一個簡單的初步檢查，詳細驗證在 Domain Layer
     * 
     * @param gherkinContent Gherkin 內容
     * @return true 如果包含至少一個 Gherkin 關鍵字
     */
    public static boolean containsGherkinKeywords(String gherkinContent) {
        if (gherkinContent == null || gherkinContent.trim().isEmpty()) {
            return false;
        }

        for (String keyword : GHERKIN_KEYWORDS) {
            if (gherkinContent.contains(keyword)) {
                return true;
            }
        }

        return false;
    }

    /**
     * 驗證匯出格式
     * 
     * @param format 匯出格式（如 "feature", "json" 等）
     * @throws IllegalArgumentException 如果驗證失敗
     */
    public static void validateExportFormat(String format) {
        if (format == null || format.trim().isEmpty()) {
            // 格式可選，為空時使用預設值
            return;
        }

        String trimmed = format.trim().toLowerCase();
        String[] validFormats = {"feature", "json"};
        
        boolean isValid = false;
        for (String validFormat : validFormats) {
            if (validFormat.equals(trimmed)) {
                isValid = true;
                break;
            }
        }

        if (!isValid) {
            throw new IllegalArgumentException(
                "無效的匯出格式：" + format + 
                "（允許的值：feature, json）"
            );
        }
    }
}
