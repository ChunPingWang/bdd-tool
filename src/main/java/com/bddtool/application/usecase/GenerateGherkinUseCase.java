package com.bddtool.application.usecase;

import com.bddtool.application.dto.*;
import com.bddtool.domain.model.*;
import com.bddtool.domain.port.LLMPort;
import com.bddtool.domain.service.GherkinGenerationService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * GenerateGherkinUseCase
 * 
 * 生成 Gherkin 場景的應用層 Use Case。
 * 此類負責協調 LLMPort 和 GherkinGenerationService 來生成場景預覽。
 * 
 * 遵循六角形架構原則：
 * - 透過 Port 介面與外部世界互動
 * - 不包含業務邏輯（委派給 Domain Layer）
 * - 使用 DTO 作為輸入輸出
 * - 無框架註解
 * 
 * 工作流程：
 * 1. 接收並驗證使用者輸入
 * 2. 調用 LLMPort 生成場景（或使用 GherkinGenerationService）
 * 3. 將 Domain Model 轉換為 DTO
 * 4. 返回預覽結果
 */
public class GenerateGherkinUseCase {

    private final LLMPort llmPort;
    private final GherkinGenerationService generationService;
    
    private static final DateTimeFormatter ISO_FORMATTER = 
        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    /**
     * 建構子注入依賴（無 @Autowired）
     * 
     * @param llmPort LLM Port 介面
     * @param generationService Gherkin 生成服務
     */
    public GenerateGherkinUseCase(
        LLMPort llmPort,
        GherkinGenerationService generationService
    ) {
        this.llmPort = Objects.requireNonNull(llmPort, "LLMPort cannot be null");
        this.generationService = Objects.requireNonNull(
            generationService, 
            "GherkinGenerationService cannot be null"
        );
    }

    /**
     * 執行生成 Gherkin 場景的用例
     * 
     * @param request 生成請求
     * @return 包含生成場景的預覽回應
     * @throws IllegalArgumentException 如果請求無效
     */
    public GherkinPreviewResponse execute(GenerateGherkinRequest request) {
        // 處理 null request
        if (request == null) {
            return GherkinPreviewResponse.failure(
                "請求不能為空",
                getCurrentTimestamp()
            );
        }
        
        try {
            // 1. 驗證輸入
            validateRequest(request);
            
            // 2. 準備生成選項
            GherkinGenerationService.GenerationOptions options = buildGenerationOptions(request);
            
            // 3. 推斷 Feature 標題（如果未提供）
            String featureTitle = request.featureTitle() != null && !request.featureTitle().isBlank()
                ? request.featureTitle()
                : inferFeatureTitle(request.userInput());
            
            String featureDescription = request.featureDescription();
            
            // 4. 使用 GherkinGenerationService 生成完整的 Feature
            GherkinFeature feature = generationService.generateFeature(
                request.userInput(),
                featureTitle,
                featureDescription,
                options
            );
            
            // 5. 轉換為 DTO 並返回
            return convertToPreviewResponse(feature);
            
        } catch (IllegalArgumentException e) {
            // 處理驗證錯誤
            return GherkinPreviewResponse.failure(
                "輸入驗證失敗: " + e.getMessage(),
                getCurrentTimestamp()
            );
        } catch (Exception e) {
            // 處理其他錯誤
            return GherkinPreviewResponse.failure(
                "生成場景時發生錯誤: " + e.getMessage(),
                getCurrentTimestamp()
            );
        }
    }

    /**
     * 驗證請求參數
     * 
     * @param request 請求
     * @throws IllegalArgumentException 如果請求無效
     */
    private void validateRequest(GenerateGherkinRequest request) {
        if (request.userInput() == null || request.userInput().isBlank()) {
            throw new IllegalArgumentException("使用者輸入不能為空");
        }
        
        if (request.userInput().length() < 10) {
            throw new IllegalArgumentException("使用者輸入至少需要 10 個字元");
        }
        
        if (request.userInput().length() > 10000) {
            throw new IllegalArgumentException("使用者輸入不能超過 10000 個字元");
        }
    }

    /**
     * 根據請求建立生成選項
     * 
     * @param request 請求
     * @return 生成選項
     */
    private GherkinGenerationService.GenerationOptions buildGenerationOptions(
        GenerateGherkinRequest request
    ) {
        GherkinGenerationService.GenerationStrategy strategy = 
            parseStrategy(request.generationStrategy());
        
        boolean includeBackground = request.includeBackground() != null 
            ? request.includeBackground() 
            : true;
        
        boolean generateOutlines = request.generateOutlines() != null
            ? request.generateOutlines()
            : false;
        
        int maxScenariosPerContext = request.maxScenariosPerContext() != null
            ? request.maxScenariosPerContext()
            : 10;
        
        return new GherkinGenerationService.GenerationOptions(
            strategy,
            includeBackground,
            generateOutlines,
            maxScenariosPerContext
        );
    }

    /**
     * 解析生成策略
     * 
     * @param strategyStr 策略字串
     * @return GenerationStrategy
     */
    private GherkinGenerationService.GenerationStrategy parseStrategy(String strategyStr) {
        if (strategyStr == null || strategyStr.isBlank()) {
            return GherkinGenerationService.GenerationStrategy.BOTH;
        }
        
        return switch (strategyStr.toUpperCase()) {
            case "POSITIVE_ONLY" -> GherkinGenerationService.GenerationStrategy.POSITIVE_ONLY;
            case "NEGATIVE_ONLY" -> GherkinGenerationService.GenerationStrategy.NEGATIVE_ONLY;
            case "BOTH" -> GherkinGenerationService.GenerationStrategy.BOTH;
            case "AUTO" -> GherkinGenerationService.GenerationStrategy.AUTO;
            default -> throw new IllegalArgumentException("無效的生成策略: " + strategyStr);
        };
    }

    /**
     * 從使用者輸入推斷 Feature 標題
     * 
     * @param userInput 使用者輸入
     * @return 推斷的標題
     */
    private String inferFeatureTitle(String userInput) {
        // 簡單實作：取前 50 個字元或第一行作為標題
        String firstLine = userInput.lines().findFirst().orElse(userInput);
        
        if (firstLine.length() > 50) {
            return firstLine.substring(0, 47) + "...";
        }
        
        return firstLine;
    }

    /**
     * 將 GherkinFeature 轉換為預覽回應 DTO
     * 
     * @param feature GherkinFeature 領域模型
     * @return GherkinPreviewResponse DTO
     */
    private GherkinPreviewResponse convertToPreviewResponse(GherkinFeature feature) {
        // 轉換 Background 步驟
        List<StepDTO> backgroundSteps = null;
        if (feature.getBackground() != null) {
            backgroundSteps = convertSteps(feature.getBackground().getGivenSteps());
        }
        
        // 轉換 Scenarios
        List<ScenarioDTO> scenarioDTOs = feature.getScenarios().stream()
            .map(this::convertScenario)
            .toList();
        
        return new GherkinPreviewResponse(
            feature.getId(),
            feature.getTitle(),
            feature.getDescription(),
            backgroundSteps,
            scenarioDTOs,
            "SUCCESS",
            "成功生成 " + scenarioDTOs.size() + " 個場景",
            getCurrentTimestamp()
        );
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
     * 獲取當前時間戳（ISO 8601 格式）
     * 
     * @return 時間戳字串
     */
    private String getCurrentTimestamp() {
        return LocalDateTime.now().format(ISO_FORMATTER);
    }
}
