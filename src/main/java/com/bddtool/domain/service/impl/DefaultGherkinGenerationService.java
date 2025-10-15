package com.bddtool.domain.service.impl;

import com.bddtool.domain.model.*;
import com.bddtool.domain.port.LLMPort;
import com.bddtool.domain.service.GherkinGenerationService;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * DefaultGherkinGenerationService
 * 
 * GherkinGenerationService 的預設實現。
 * 這個實現使用 LLMPort 來生成場景，並提供一些基本的業務邏輯處理。
 * 
 * 職責：
 * 1. 協調 LLM 生成場景
 * 2. 組裝 Feature、Scenario、Steps
 * 3. 應用業務規則和最佳實踐
 */
@Service
public class DefaultGherkinGenerationService implements GherkinGenerationService {

    private final LLMPort llmPort;

    /**
     * 建構子注入
     * 
     * @param llmPort LLM Port
     */
    public DefaultGherkinGenerationService(LLMPort llmPort) {
        this.llmPort = Objects.requireNonNull(llmPort, "LLMPort cannot be null");
    }

    @Override
    public List<ScenarioContext> decomposeIntoContexts(String userInput) {
        // 簡單實現：將用戶輸入作為單一情境
        // 實際應用中，可以使用 LLM 進行更智能的拆解
        return List.of(ScenarioContext.of(userInput));
    }

    /**
     * 根據情境和策略生成場景
     * 這是一個私有輔助方法，用於內部場景生成邏輯
     */
    private List<Scenario> generateScenariosForContext(
        ScenarioContext context, 
        GenerationStrategy strategy
    ) {
        // 使用 LLM 生成場景
        String prompt = buildPromptForContext(context, strategy);
        return llmPort.generateScenarios(prompt);
    }

    @Override
    public Scenario generatePositiveScenario(ScenarioContext context) {
        Objects.requireNonNull(context, "Context cannot be null");
        
        // 使用 LLM 生成單個正向場景
        String prompt = buildPromptForContext(context, GenerationStrategy.POSITIVE_ONLY);
        List<Scenario> scenarios = llmPort.generateScenarios(prompt);
        
        return scenarios.isEmpty() ? null : scenarios.get(0);
    }

    @Override
    public List<Scenario> generateNegativeScenarios(ScenarioContext context) {
        Objects.requireNonNull(context, "Context cannot be null");
        
        // 使用 LLM 生成反向場景
        String prompt = buildPromptForContext(context, GenerationStrategy.NEGATIVE_ONLY);
        return llmPort.generateScenarios(prompt);
    }

    @Override
    public List<Scenario> generateScenarios(ScenarioContext context, GenerationOptions options) {
        Objects.requireNonNull(context, "Context cannot be null");
        Objects.requireNonNull(options, "Generation options cannot be null");

        return generateScenariosForContext(context, options.strategy());
    }

    @Override
    public GherkinFeature generateFeature(
        String userInput,
        String featureTitle,
        String featureDescription,
        GenerationOptions options
    ) {
        Objects.requireNonNull(userInput, "User input cannot be null");
        Objects.requireNonNull(options, "Generation options cannot be null");

        // 1. 拆解情境
        List<ScenarioContext> contexts = decomposeIntoContexts(userInput);

        // 2. 為每個情境生成場景
        List<Scenario> allScenarios = new ArrayList<>();
        for (ScenarioContext context : contexts) {
            List<Scenario> scenarios = generateScenarios(context, options);
            
            // 限制每個情境的場景數量
            int limit = Math.min(scenarios.size(), options.maxScenariosPerContext());
            allScenarios.addAll(scenarios.subList(0, limit));
        }

        // 3. 生成 Background（如果需要）
        Background background = null;
        if (options.includeBackground()) {
            background = generateBackground(allScenarios);
        }

        // 4. 創建 Feature
        String title = featureTitle != null && !featureTitle.isBlank() 
            ? featureTitle 
            : inferFeatureTitle(userInput);
            
        String description = featureDescription != null && !featureDescription.isBlank()
            ? featureDescription
            : inferFeatureDescription(userInput);

        return GherkinFeature.builder()
            .title(title)
            .description(description)
            .background(background)
            .scenarios(allScenarios)
            .build();
    }

    /**
     * 生成 Background（私有輔助方法）
     */
    private Background generateBackground(List<Scenario> scenarios) {
        // 簡單實現：找出所有場景共同的前置步驟
        if (scenarios == null || scenarios.isEmpty()) {
            return null;
        }

        // 找出第一個場景的 Given 步驟作為候選
        List<Step> commonSteps = new ArrayList<>();
        
        Scenario firstScenario = scenarios.get(0);
        if (firstScenario.getGivenSteps() != null && !firstScenario.getGivenSteps().isEmpty()) {
            // 取前幾個共同步驟
            List<Step> candidateSteps = firstScenario.getGivenSteps();
            
            for (Step step : candidateSteps) {
                // 檢查是否所有場景都有類似的步驟
                boolean isCommon = scenarios.stream()
                    .allMatch(scenario -> hasStep(scenario.getGivenSteps(), step));
                    
                if (isCommon) {
                    commonSteps.add(step);
                } else {
                    break; // 不再是共同步驟，停止
                }
            }
        }

        return commonSteps.isEmpty() ? null : Background.of(commonSteps);
    }

    /**
     * 驗證場景是否有效（私有輔助方法）
     */
    private boolean isValidScenario(Scenario scenario) {
        if (scenario == null || scenario.getTitle() == null || scenario.getTitle().isBlank()) {
            return false;
        }

        // 至少需要有 When 和 Then 步驟
        boolean hasWhen = scenario.getWhenSteps() != null && !scenario.getWhenSteps().isEmpty();
        boolean hasThen = scenario.getThenSteps() != null && !scenario.getThenSteps().isEmpty();

        return hasWhen && hasThen;
    }

    /**
     * 推斷場景類型（私有輔助方法）
     */
    private Scenario.ScenarioType inferScenarioType(Scenario scenario) {
        if (scenario == null || scenario.getTitle() == null) {
            return Scenario.ScenarioType.POSITIVE;
        }

        String title = scenario.getTitle().toLowerCase();
        
        // 檢查是否包含負向關鍵字
        List<String> negativeKeywords = List.of(
            "錯誤", "失敗", "無效", "不應該", "不能", "拒絕",
            "error", "fail", "invalid", "should not", "cannot", "reject"
        );

        boolean isNegative = negativeKeywords.stream()
            .anyMatch(title::contains);

        return isNegative ? Scenario.ScenarioType.NEGATIVE : Scenario.ScenarioType.POSITIVE;
    }

    @Override
    public Map<String, List<String>> extractEntitiesAndActions(String businessRule) {
        // 簡單實現：使用 LLM 或規則提取實體和動作
        // 這裡先返回空 Map，實際應用中可以使用 NLP 或 LLM
        Map<String, List<String>> result = new HashMap<>();
        result.put("entities", new ArrayList<>());
        result.put("actions", new ArrayList<>());
        return result;
    }

    @Override
    public List<String> identifyBoundaryConditions(ScenarioContext context) {
        // 簡單實現：識別常見的邊界條件
        List<String> boundaryConditions = new ArrayList<>();
        
        String description = context.description().toLowerCase();
        
        // 檢測數字相關的邊界條件
        if (description.contains("數量") || description.contains("數字") || description.contains("number") || description.contains("quantity")) {
            boundaryConditions.add("零值");
            boundaryConditions.add("負值");
            boundaryConditions.add("最大值");
        }
        
        // 檢測長度相關的邊界條件
        if (description.contains("長度") || description.contains("字元") || description.contains("length") || description.contains("character")) {
            boundaryConditions.add("空字串");
            boundaryConditions.add("超長字串");
            boundaryConditions.add("最小長度");
        }
        
        // 檢測日期相關的邊界條件
        if (description.contains("日期") || description.contains("時間") || description.contains("date") || description.contains("time")) {
            boundaryConditions.add("過去日期");
            boundaryConditions.add("未來日期");
            boundaryConditions.add("無效日期");
        }
        
        // 如果沒有識別到特定邊界條件，返回通用的
        if (boundaryConditions.isEmpty()) {
            boundaryConditions.add("空值");
            boundaryConditions.add("無效輸入");
        }
        
        return boundaryConditions;
    }

    @Override
    public boolean shouldGenerateNegativeScenarios(ScenarioContext context) {
        // 簡單實現：根據業務規則判斷是否應該生成反向場景
        if (context == null || context.businessRule() == null || context.businessRule().isBlank()) {
            return true; // 預設生成反向場景
        }
        
        String rule = context.businessRule().toLowerCase();
        
        // 如果業務規則中包含驗證、檢查相關關鍵字，應該生成反向場景
        List<String> validationKeywords = List.of(
            "驗證", "檢查", "確認", "必須", "不能", "禁止",
            "validate", "check", "verify", "must", "cannot", "forbidden"
        );
        
        return validationKeywords.stream().anyMatch(rule::contains);
    }

    @Override
    public boolean validateStepsBestPractices(List<Step> steps) {
        if (steps == null || steps.isEmpty()) {
            return false;
        }

        // 檢查步驟順序是否合理
        Step.StepType lastType = null;
        for (Step step : steps) {
            if (step.getType() == null) {
                return false;
            }
            
            // Given 不應該在 When 或 Then 之後
            if (step.getType() == Step.StepType.GIVEN && 
                (lastType == Step.StepType.WHEN || lastType == Step.StepType.THEN)) {
                return false;
            }
            
            // When 不應該在 Then 之後
            if (step.getType() == Step.StepType.WHEN && lastType == Step.StepType.THEN) {
                return false;
            }
            
            lastType = step.getType();
        }

        return true;
    }

    @Override
    public List<Step> suggestGivenSteps(ScenarioContext context) {
        // 簡單實現：基於情境上下文建議 Given 步驟
        List<Step> steps = new ArrayList<>();
        
        if (!context.context().isEmpty()) {
            for (Map.Entry<String, String> entry : context.context().entrySet()) {
                String description = String.format("已有%s為\"%s\"", entry.getKey(), entry.getValue());
                steps.add(Step.of(Step.StepType.GIVEN, description));
            }
        }
        
        // 如果沒有上下文，返回通用前置條件
        if (steps.isEmpty()) {
            steps.add(Step.of(Step.StepType.GIVEN, "系統已就緒"));
        }
        
        return steps;
    }

    @Override
    public List<Step> suggestWhenSteps(ScenarioContext context) {
        // 簡單實現：基於情境描述建議 When 步驟
        List<Step> steps = new ArrayList<>();
        
        if (!context.description().isBlank()) {
            steps.add(Step.of(Step.StepType.WHEN, context.description()));
        } else {
            steps.add(Step.of(Step.StepType.WHEN, "執行操作"));
        }
        
        return steps;
    }

    @Override
    public List<Step> suggestThenSteps(ScenarioContext context, boolean isPositive) {
        // 簡單實現：基於情境和場景類型建議 Then 步驟
        List<Step> steps = new ArrayList<>();
        
        if (isPositive) {
            steps.add(Step.of(Step.StepType.THEN, "操作應該成功"));
            steps.add(Step.of(Step.StepType.AND, "系統應該返回正確結果"));
        } else {
            steps.add(Step.of(Step.StepType.THEN, "操作應該失敗"));
            steps.add(Step.of(Step.StepType.AND, "系統應該返回錯誤訊息"));
        }
        
        return steps;
    }

    // ========== Private Helper Methods ==========

    /**
     * 為情境建構 Prompt
     */
    private String buildPromptForContext(ScenarioContext context, GenerationStrategy strategy) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("請為以下情境生成 Gherkin 測試場景：\n\n");
        prompt.append(context.description()).append("\n\n");
        
        if (!context.businessRule().isBlank()) {
            prompt.append("業務規則：").append(context.businessRule()).append("\n\n");
        }

        switch (strategy) {
            case POSITIVE_ONLY -> prompt.append("只生成正向測試場景。\n");
            case NEGATIVE_ONLY -> prompt.append("只生成負向測試場景。\n");
            case BOTH -> prompt.append("同時生成正向和負向測試場景。\n");
            case AUTO -> prompt.append("根據情境自動判斷需要哪些類型的測試場景。\n");
        }

        return prompt.toString();
    }

    /**
     * 從使用者輸入推斷 Feature 標題
     */
    private String inferFeatureTitle(String userInput) {
        String firstLine = userInput.lines().findFirst().orElse(userInput);
        if (firstLine.length() > 50) {
            return firstLine.substring(0, 47) + "...";
        }
        return firstLine;
    }

    /**
     * 從使用者輸入推斷 Feature 描述
     */
    private String inferFeatureDescription(String userInput) {
        // 取前 200 個字元作為描述
        if (userInput.length() > 200) {
            return userInput.substring(0, 197) + "...";
        }
        return userInput;
    }

    /**
     * 檢查步驟列表是否包含特定步驟
     */
    private boolean hasStep(List<Step> steps, Step targetStep) {
        if (steps == null || steps.isEmpty()) {
            return false;
        }
        
        return steps.stream()
            .anyMatch(step -> step.getDescription().equals(targetStep.getDescription()));
    }
}
