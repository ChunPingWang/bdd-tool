package com.bddtool.application.dto;

import java.util.List;

/**
 * FeatureDetailResponse DTO
 * 
 * 用於返回 Feature 詳細資訊的回應。
 */
public record FeatureDetailResponse(
    /**
     * Feature ID
     */
    Long id,
    
    /**
     * Feature 標題
     */
    String title,
    
    /**
     * Feature 描述
     */
    String description,
    
    /**
     * Background 步驟
     */
    List<StepDTO> backgroundSteps,
    
    /**
     * Scenario 列表
     */
    List<ScenarioDTO> scenarios,
    
    /**
     * 建立時間
     */
    String createdAt,
    
    /**
     * 更新時間
     */
    String updatedAt,
    
    /**
     * 狀態
     */
    String status,
    
    /**
     * 訊息
     */
    String message,
    
    /**
     * 時間戳
     */
    String timestamp
) {
    /**
     * 建立成功的回應
     * 
     * @param id Feature ID
     * @param title 標題
     * @param description 描述
     * @param backgroundSteps Background 步驟
     * @param scenarios Scenario 列表
     * @param createdAt 建立時間
     * @param updatedAt 更新時間
     * @param timestamp 時間戳
     * @return FeatureDetailResponse 實例
     */
    public static FeatureDetailResponse success(
        Long id,
        String title,
        String description,
        List<StepDTO> backgroundSteps,
        List<ScenarioDTO> scenarios,
        String createdAt,
        String updatedAt,
        String timestamp
    ) {
        return new FeatureDetailResponse(
            id,
            title,
            description,
            backgroundSteps,
            scenarios,
            createdAt,
            updatedAt,
            "SUCCESS",
            "成功查詢 Feature 詳細資訊",
            timestamp
        );
    }
    
    /**
     * 建立失敗的回應（Feature 不存在）
     * 
     * @param featureId Feature ID
     * @param timestamp 時間戳
     * @return FeatureDetailResponse 實例
     */
    public static FeatureDetailResponse notFound(Long featureId, String timestamp) {
        return new FeatureDetailResponse(
            featureId,
            null,
            null,
            null,
            null,
            null,
            null,
            "NOT_FOUND",
            "找不到 ID 為 " + featureId + " 的 Feature",
            timestamp
        );
    }
}
