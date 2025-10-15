package com.bddtool.application.dto;

import java.util.List;

/**
 * FeatureListResponse DTO
 * 
 * 用於返回 Feature 列表的回應。
 */
public record FeatureListResponse(
    /**
     * Feature 摘要列表
     */
    List<FeatureSummaryDTO> features,
    
    /**
     * 總數
     */
    int totalCount,
    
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
     * Feature 摘要 DTO
     */
    public record FeatureSummaryDTO(
        Long id,
        String title,
        String description,
        int scenarioCount,
        String createdAt,
        String updatedAt
    ) {}
    
    /**
     * 建立成功的回應
     * 
     * @param features Feature 列表
     * @param timestamp 時間戳
     * @return FeatureListResponse 實例
     */
    public static FeatureListResponse success(
        List<FeatureSummaryDTO> features,
        String timestamp
    ) {
        return new FeatureListResponse(
            features,
            features.size(),
            "SUCCESS",
            "成功查詢 " + features.size() + " 個 Features",
            timestamp
        );
    }
}
