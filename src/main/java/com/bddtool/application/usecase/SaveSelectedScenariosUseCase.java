package com.bddtool.application.usecase;

import com.bddtool.application.dto.*;
import com.bddtool.domain.model.*;
import com.bddtool.domain.port.GherkinRepositoryPort;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * SaveSelectedScenariosUseCase
 * 
 * 儲存使用者選定的場景到資料庫的應用層 Use Case。
 * 
 * 遵循六角形架構原則：
 * - 透過 Port 介面與外部世界互動
 * - 不包含業務邏輯（委派給 Domain Layer）
 * - 使用 DTO 作為輸入輸出
 * - 無框架註解
 * 
 * 工作流程：
 * 1. 接收並驗證儲存請求
 * 2. 查詢或創建 GherkinFeature
 * 3. 更新選中的 Scenarios
 * 4. 調用 RepositoryPort 儲存
 * 5. 返回儲存結果
 */
public class SaveSelectedScenariosUseCase {

    private final GherkinRepositoryPort repositoryPort;
    
    private static final DateTimeFormatter ISO_FORMATTER = 
        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    /**
     * 建構子注入依賴（無 @Autowired）
     * 
     * @param repositoryPort Repository Port 介面
     */
    public SaveSelectedScenariosUseCase(GherkinRepositoryPort repositoryPort) {
        this.repositoryPort = Objects.requireNonNull(
            repositoryPort, 
            "GherkinRepositoryPort cannot be null"
        );
    }

    /**
     * 執行儲存選定場景的用例
     * 
     * 支援兩種模式：
     * 1. 更新現有 Feature：使用 featureId + selectedScenarioIds
     * 2. 創建新 Feature：使用 featureTitle + scenarios + selectedScenarioIndices
     * 
     * @param request 儲存請求
     * @return 儲存結果回應
     * @throws IllegalArgumentException 如果請求無效
     */
    public SaveScenariosResponse execute(SaveScenariosRequest request) {
        // 處理 null request
        if (request == null) {
            return SaveScenariosResponse.failure(
                "請求不能為空",
                getCurrentTimestamp()
            );
        }
        
        try {
            GherkinFeature feature;
            
            if (request.isNewFeatureMode()) {
                // 模式 2：創建新 Feature
                feature = createNewFeature(request);
            } else {
                // 模式 1：更新現有 Feature
                feature = updateExistingFeature(request);
            }
            
            // 儲存到資料庫
            GherkinFeature savedFeature = repositoryPort.save(feature);
            
            // 返回成功回應
            return SaveScenariosResponse.success(
                savedFeature.getId(),
                savedFeature.getTitle(),
                savedFeature.getSelectedScenarios().size(),
                getCurrentTimestamp()
            );
            
        } catch (IllegalArgumentException e) {
            return SaveScenariosResponse.failure(
                "驗證失敗: " + e.getMessage(),
                getCurrentTimestamp()
            );
        } catch (Exception e) {
            return SaveScenariosResponse.failure(
                "儲存失敗: " + e.getMessage(),
                getCurrentTimestamp()
            );
        }
    }
    
    /**
     * 創建新 Feature（模式 2）
     * 
     * @param request 儲存請求
     * @return GherkinFeature
     */
    private GherkinFeature createNewFeature(SaveScenariosRequest request) {
        // 1. 創建 Feature Builder
        GherkinFeature.Builder builder = GherkinFeature.builder()
            .title(request.featureTitle())
            .description(request.featureDescription());
        
        // 2. 添加 Background（如果有）
        if (request.includeBackground() && request.backgroundSteps() != null) {
            Background background = convertToBackground(request.backgroundSteps());
            builder.background(background);
        }
        
        // 3. 轉換並添加選中的場景
        List<Scenario> allScenarios = request.scenarios().stream()
            .map(this::convertToScenario)
            .toList();
        
        // 4. 根據索引標記選中的場景
        for (int i = 0; i < allScenarios.size(); i++) {
            Scenario scenario = allScenarios.get(i);
            if (request.selectedScenarioIndices().contains(i)) {
                scenario.select();
            } else {
                scenario.deselect();
            }
        }
        
        // 5. 添加所有場景到 Feature
        builder.scenarios(allScenarios);
        
        return builder.build();
    }
    
    /**
     * 更新現有 Feature（模式 1）
     * 
     * @param request 儲存請求
     * @return GherkinFeature
     */
    private GherkinFeature updateExistingFeature(SaveScenariosRequest request) {
        // 1. 查詢現有 Feature
        Optional<GherkinFeature> existing = repositoryPort.findById(request.featureId());
        
        if (existing.isEmpty()) {
            throw new IllegalArgumentException(
                "找不到 ID 為 " + request.featureId() + " 的 Feature"
            );
        }
        
        GherkinFeature feature = existing.get();
        
        // 2. 更新選中的 Scenarios
        updateSelectedScenarios(feature, request.selectedScenarioIds());
        
        // 3. 更新 Background（如果提供）
        if (request.includeBackground() && request.backgroundSteps() != null) {
            Background background = convertToBackground(request.backgroundSteps());
            feature.setBackground(background);
        }
        
        return feature;
    }

    /**
     * 將 ScenarioDTO 轉換為 Scenario
     * 
     * @param scenarioDTO ScenarioDTO
     * @return Scenario
     */
    private Scenario convertToScenario(ScenarioDTO scenarioDTO) {
        // 轉換步驟
        List<Step> givenSteps = scenarioDTO.givenSteps() != null 
            ? scenarioDTO.givenSteps().stream().map(this::convertToStep).toList()
            : List.of();
        
        List<Step> whenSteps = scenarioDTO.whenSteps() != null
            ? scenarioDTO.whenSteps().stream().map(this::convertToStep).toList()
            : List.of();
        
        List<Step> thenSteps = scenarioDTO.thenSteps() != null
            ? scenarioDTO.thenSteps().stream().map(this::convertToStep).toList()
            : List.of();
        
        // 創建 Scenario
        Scenario.ScenarioType type = Scenario.ScenarioType.valueOf(scenarioDTO.type());
        
        return Scenario.builder()
            .title(scenarioDTO.title())
            .type(type)
            .givenSteps(givenSteps)
            .whenSteps(whenSteps)
            .thenSteps(thenSteps)
            .build();
    }

    /**
     * 更新 Feature 中選中的 Scenarios（模式 1：使用 ID）
     * 
     * @param feature GherkinFeature
     * @param selectedIds 選中的 Scenario IDs
     */
    private void updateSelectedScenarios(GherkinFeature feature, List<Long> selectedIds) {
        // 將所有 Scenario 標記為未選中
        feature.getScenarios().forEach(Scenario::deselect);
        
        // 將選中的 Scenario 標記為已選中
        feature.getScenarios().stream()
            .filter(scenario -> selectedIds.contains(scenario.getId()))
            .forEach(Scenario::select);
        
        // 驗證是否有無效的 ID
        long selectedCount = feature.getScenarios().stream()
            .filter(Scenario::isSelected)
            .count();
        
        if (selectedCount == 0) {
            throw new IllegalArgumentException("沒有找到任何匹配的場景");
        }
        
        if (selectedCount < selectedIds.size()) {
            throw new IllegalArgumentException(
                "部分場景 ID 無效，期望選中 " + selectedIds.size() + 
                " 個，實際只找到 " + selectedCount + " 個"
            );
        }
    }

    /**
     * 將 StepDTO 列表轉換為 Background
     * 
     * @param stepDTOs StepDTO 列表
     * @return Background
     */
    private Background convertToBackground(List<StepDTO> stepDTOs) {
        if (stepDTOs == null || stepDTOs.isEmpty()) {
            return null;
        }
        
        List<Step> steps = stepDTOs.stream()
            .map(this::convertToStep)
            .toList();
        
        return Background.of(steps);
    }

    /**
     * 將 StepDTO 轉換為 Step
     * 
     * @param stepDTO StepDTO
     * @return Step
     */
    private Step convertToStep(StepDTO stepDTO) {
        Step.StepType type = Step.StepType.valueOf(stepDTO.type());
        return Step.of(type, stepDTO.description());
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
