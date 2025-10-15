package com.bddtool.application.usecase;

import com.bddtool.application.dto.FeatureListResponse;
import com.bddtool.application.dto.FeatureListResponse.FeatureSummaryDTO;
import com.bddtool.domain.model.GherkinFeature;
import com.bddtool.domain.port.GherkinRepositoryPort;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

/**
 * ListFeaturesUseCase
 * 
 * 查詢所有已儲存 Features 的應用層 Use Case。
 * 
 * 遵循六角形架構原則：
 * - 透過 Port 介面與外部世界互動
 * - 不包含業務邏輯（委派給 Domain Layer）
 * - 使用 DTO 作為輸入輸出
 * - 無框架註解
 * 
 * 工作流程：
 * 1. 調用 RepositoryPort 查詢所有 Features
 * 2. 將 Domain Model 轉換為 DTO
 * 3. 返回列表回應
 */
public class ListFeaturesUseCase {

    private final GherkinRepositoryPort repositoryPort;
    
    private static final DateTimeFormatter ISO_FORMATTER = 
        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    /**
     * 建構子注入依賴（無 @Autowired）
     * 
     * @param repositoryPort Repository Port 介面
     */
    public ListFeaturesUseCase(GherkinRepositoryPort repositoryPort) {
        this.repositoryPort = Objects.requireNonNull(
            repositoryPort, 
            "GherkinRepositoryPort cannot be null"
        );
    }

    /**
     * 執行查詢所有 Features 的用例
     * 
     * @return Feature 列表回應
     */
    public FeatureListResponse execute() {
        try {
            // 1. 查詢所有 Features
            List<GherkinFeature> features = repositoryPort.findAll();
            
            // 2. 轉換為 DTO
            List<FeatureSummaryDTO> summaries = features.stream()
                .map(this::convertToSummary)
                .toList();
            
            // 3. 返回成功回應
            return FeatureListResponse.success(
                summaries,
                getCurrentTimestamp()
            );
            
        } catch (Exception e) {
            // 返回空列表而非錯誤（或根據需求決定）
            return FeatureListResponse.success(
                List.of(),
                getCurrentTimestamp()
            );
        }
    }

    /**
     * 將 GherkinFeature 轉換為 FeatureSummaryDTO
     * 
     * @param feature GherkinFeature
     * @return FeatureSummaryDTO
     */
    private FeatureSummaryDTO convertToSummary(GherkinFeature feature) {
        return new FeatureSummaryDTO(
            feature.getId(),
            feature.getTitle(),
            feature.getDescription(),
            feature.getScenarios().size(),
            formatDateTime(feature.getCreatedAt()),
            formatDateTime(feature.getUpdatedAt())
        );
    }

    /**
     * 格式化 LocalDateTime 為字串
     * 
     * @param dateTime LocalDateTime
     * @return 格式化的字串
     */
    private String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
        return dateTime.format(ISO_FORMATTER);
    }

    /**
     * 獲取當前時間戳（ISO 8601 格式）
     * 
     * @return 時間戳字串
     */
    private String getCurrentTimestamp() {
        return LocalDateTime.now().format(ISO_FORMATTER);
    }
}
