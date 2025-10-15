package com.bddtool.application.dto;

import java.util.List;

/**
 * GherkinPreviewResponse DTO
 * 
 * 用於返回生成的 Gherkin 場景預覽。
 * 遵循六角形架構原則，此 DTO 用於 Application Layer，
 * 作為 Use Case 的輸出結果。
 */
public record GherkinPreviewResponse(
    /**
     * Feature ID（如果已儲存）
     */
    Long featureId,
    
    /**
     * Feature 標題
     */
    String featureTitle,
    
    /**
     * Feature 描述
     */
    String featureDescription,
    
    /**
     * Background 步驟
     * 可選，如果沒有 Background 則為 null
     */
    List<StepDTO> backgroundSteps,
    
    /**
     * 生成的 Scenario 列表
     */
    List<ScenarioDTO> scenarios,
    
    /**
     * 生成狀態
     * 例如: "SUCCESS", "PARTIAL_SUCCESS", "FAILED"
     */
    String status,
    
    /**
     * 生成訊息
     * 用於提供額外的資訊或錯誤訊息
     */
    String message,
    
    /**
     * 生成時間戳（ISO 8601 格式）
     */
    String timestamp
) {
    /**
     * 建立成功的預覽回應
     * 
     * @param featureTitle Feature 標題
     * @param featureDescription Feature 描述
     * @param scenarios Scenario 列表
     * @param timestamp 時間戳
     * @return GherkinPreviewResponse 實例
     */
    public static GherkinPreviewResponse success(
        String featureTitle,
        String featureDescription,
        List<ScenarioDTO> scenarios,
        String timestamp
    ) {
        return new GherkinPreviewResponse(
            null,
            featureTitle,
            featureDescription,
            null,
            scenarios,
            "SUCCESS",
            "成功生成 " + scenarios.size() + " 個場景",
            timestamp
        );
    }
    
    /**
     * 建立包含 Background 的成功回應
     * 
     * @param featureTitle Feature 標題
     * @param featureDescription Feature 描述
     * @param backgroundSteps Background 步驟
     * @param scenarios Scenario 列表
     * @param timestamp 時間戳
     * @return GherkinPreviewResponse 實例
     */
    public static GherkinPreviewResponse successWithBackground(
        String featureTitle,
        String featureDescription,
        List<StepDTO> backgroundSteps,
        List<ScenarioDTO> scenarios,
        String timestamp
    ) {
        return new GherkinPreviewResponse(
            null,
            featureTitle,
            featureDescription,
            backgroundSteps,
            scenarios,
            "SUCCESS",
            "成功生成 " + scenarios.size() + " 個場景（含 Background）",
            timestamp
        );
    }
    
    /**
     * 建立失敗的回應
     * 
     * @param message 錯誤訊息
     * @param timestamp 時間戳
     * @return GherkinPreviewResponse 實例
     */
    public static GherkinPreviewResponse failure(String message, String timestamp) {
        return new GherkinPreviewResponse(
            null,
            null,
            null,
            null,
            List.of(),
            "FAILED",
            message,
            timestamp
        );
    }
}
