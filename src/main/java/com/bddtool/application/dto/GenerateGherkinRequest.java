package com.bddtool.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * GenerateGherkinRequest DTO
 * 
 * 用於接收生成 Gherkin 場景的請求參數。
 * 遵循六角形架構原則，此 DTO 用於 Application Layer，
 * 作為 Use Case 的輸入參數。
 */
public record GenerateGherkinRequest(
    /**
     * 使用者輸入的需求描述
     * 將用於生成 Gherkin 場景
     */
    @NotBlank(message = "使用者輸入不能為空")
    @Size(min = 10, max = 10000, message = "輸入長度必須在 10 到 10000 字元之間")
    String userInput,
    
    /**
     * Feature 標題
     * 可選，如未提供將從使用者輸入中推斷
     */
    String featureTitle,
    
    /**
     * Feature 描述
     * 可選，用於補充 Feature 的額外說明
     */
    String featureDescription,
    
    /**
     * 場景生成策略
     * 可選，預設為 "BOTH"（同時生成正向和反向場景）
     * 可選值: "POSITIVE_ONLY", "NEGATIVE_ONLY", "BOTH", "AUTO"
     */
    String generationStrategy,
    
    /**
     * 是否包含 Background
     * 可選，預設為 true
     */
    Boolean includeBackground,
    
    /**
     * 是否生成 Scenario Outline
     * 可選，預設為 false
     */
    Boolean generateOutlines,
    
    /**
     * 每個情境最多生成的場景數
     * 可選，預設為 10
     */
    Integer maxScenariosPerContext
) {
    /**
     * 緊湊構造函數，提供預設值
     */
    public GenerateGherkinRequest {
        // 提供預設值
        if (generationStrategy == null || generationStrategy.isBlank()) {
            generationStrategy = "BOTH";
        }
        if (includeBackground == null) {
            includeBackground = true;
        }
        if (generateOutlines == null) {
            generateOutlines = false;
        }
        if (maxScenariosPerContext == null || maxScenariosPerContext <= 0) {
            maxScenariosPerContext = 10;
        }
        
        // 驗證 generationStrategy
        if (!isValidStrategy(generationStrategy)) {
            throw new IllegalArgumentException(
                "無效的生成策略: " + generationStrategy + 
                "，必須是 POSITIVE_ONLY, NEGATIVE_ONLY, BOTH 或 AUTO 之一"
            );
        }
    }
    
    /**
     * 建立簡單的請求（僅包含使用者輸入）
     * 
     * @param userInput 使用者輸入
     * @return GenerateGherkinRequest 實例
     */
    public static GenerateGherkinRequest simple(String userInput) {
        return new GenerateGherkinRequest(userInput, null, null, null, null, null, null);
    }
    
    /**
     * 建立包含標題的請求
     * 
     * @param userInput 使用者輸入
     * @param featureTitle Feature 標題
     * @return GenerateGherkinRequest 實例
     */
    public static GenerateGherkinRequest withTitle(String userInput, String featureTitle) {
        return new GenerateGherkinRequest(userInput, featureTitle, null, null, null, null, null);
    }
    
    /**
     * 驗證生成策略是否有效
     * 
     * @param strategy 策略字串
     * @return true 如果策略有效
     */
    private static boolean isValidStrategy(String strategy) {
        return strategy != null && (
            strategy.equals("POSITIVE_ONLY") ||
            strategy.equals("NEGATIVE_ONLY") ||
            strategy.equals("BOTH") ||
            strategy.equals("AUTO")
        );
    }
}
