package com.bddtool.application.usecase;

import com.bddtool.application.dto.FeatureDetailResponse;
import com.bddtool.application.dto.ScenarioDTO;
import com.bddtool.application.dto.StepDTO;
import com.bddtool.domain.model.GherkinFeature;
import com.bddtool.domain.model.Scenario;
import com.bddtool.domain.model.Step;
import com.bddtool.domain.port.GherkinRepositoryPort;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * GetFeatureDetailUseCase
 * 
 * 查詢特定 Feature 詳細內容的應用層 Use Case。
 * 
 * 遵循六角形架構原則：
 * - 透過 Port 介面與外部世界互動
 * - 不包含業務邏輯（委派給 Domain Layer）
 * - 使用 DTO 作為輸入輸出
 * - 無框架註解
 * 
 * 工作流程：
 * 1. 接收 Feature ID
 * 2. 調用 RepositoryPort 查詢
 * 3. 將 Domain Model 轉換為詳細 DTO
 * 4. 返回詳細資訊回應
 */
public class GetFeatureDetailUseCase {

    private final GherkinRepositoryPort repositoryPort;
    
    private static final DateTimeFormatter ISO_FORMATTER = 
        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    /**
     * 建構子注入依賴（無 @Autowired）
     * 
     * @param repositoryPort Repository Port 介面
     */
    public GetFeatureDetailUseCase(GherkinRepositoryPort repositoryPort) {
        this.repositoryPort = Objects.requireNonNull(
            repositoryPort, 
            "GherkinRepositoryPort cannot be null"
        );
    }

    /**
     * 執行查詢 Feature 詳細資訊的用例
     * 
     * @param featureId Feature ID
     * @return Feature 詳細資訊回應
     */
    public FeatureDetailResponse execute(Long featureId) {
        Objects.requireNonNull(featureId, "Feature ID cannot be null");
        
        try {
            // 1. 查詢 Feature
            Optional<GherkinFeature> featureOpt = repositoryPort.findById(featureId);
            
            if (featureOpt.isEmpty()) {
                return FeatureDetailResponse.notFound(
                    featureId,
                    getCurrentTimestamp()
                );
            }
            
            GherkinFeature feature = featureOpt.get();
            
            // 2. 轉換 Background 步驟
            List<StepDTO> backgroundSteps = null;
            if (feature.getBackground() != null) {
                backgroundSteps = convertSteps(feature.getBackground().getGivenSteps());
            }
            
            // 3. 轉換 Scenarios
            List<ScenarioDTO> scenarios = feature.getScenarios().stream()
                .map(this::convertScenario)
                .toList();
            
            // 4. 返回成功回應
            return FeatureDetailResponse.success(
                feature.getId(),
                feature.getTitle(),
                feature.getDescription(),
                backgroundSteps,
                scenarios,
                formatDateTime(feature.getCreatedAt()),
                formatDateTime(feature.getUpdatedAt()),
                getCurrentTimestamp()
            );
            
        } catch (Exception e) {
            return FeatureDetailResponse.notFound(
                featureId,
                getCurrentTimestamp()
            );
        }
    }

    /**
     * 將 Scenario 轉換為 ScenarioDTO
     * 
     * @param scenario Scenario 領域模型
     * @return ScenarioDTO
     */
    private ScenarioDTO convertScenario(Scenario scenario) {
        return new ScenarioDTO(
            scenario.getId(),
            scenario.getTitle(),
            scenario.getType().name(),
            convertSteps(scenario.getGivenSteps()),
            convertSteps(scenario.getWhenSteps()),
            convertSteps(scenario.getThenSteps()),
            scenario.isSelected()
        );
    }

    /**
     * 將 Step 列表轉換為 StepDTO 列表
     * 
     * @param steps Step 列表
     * @return StepDTO 列表
     */
    private List<StepDTO> convertSteps(List<Step> steps) {
        if (steps == null || steps.isEmpty()) {
            return new ArrayList<>();
        }
        
        return steps.stream()
            .map(step -> new StepDTO(
                step.getType().name(),
                step.getDescription()
            ))
            .toList();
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
