package com.bddtool.adapter.out.llm;

import com.bddtool.domain.model.Scenario;
import com.bddtool.domain.model.Step;
import com.bddtool.domain.port.LLMPort;

import java.util.*;

/**
 * MockLLMAdapter
 * 
 * Mock LLM Adapter，用於開發和測試環境。
 * 不調用真實的 LLM API，而是返回預先定義的測試資料。
 * 
 * 使用場景：
 * 1. 開發環境測試（無需 API Key）
 * 2. 單元測試和整合測試
 * 3. 離線開發
 * 4. CI/CD 環境測試
 * 
 * 遵循六角形架構原則：
 * - 實作 LLMPort 介面
 * - 可以完全替換 ChatGPTAdapter
 * - 不依賴外部服務
 */
public class MockLLMAdapter implements LLMPort {

    private final int delayMs;
    private final int scenarioCount;
    private final Random random = new Random();

    /**
     * 建構子
     * 
     * @param delayMs 模擬 API 延遲（毫秒）
     * @param scenarioCount 模擬生成的 Scenario 數量
     */
    public MockLLMAdapter(int delayMs, int scenarioCount) {
        this.delayMs = delayMs;
        this.scenarioCount = Math.max(1, Math.min(scenarioCount, 10)); // 限制 1-10 個
    }

    /**
     * 預設建構子
     */
    public MockLLMAdapter() {
        this(1000, 3);
    }

    @Override
    public List<Scenario> generateScenarios(String userInput) {
        return generateScenarios(userInput, LLMOptions.defaults());
    }

    @Override
    public List<Scenario> generateScenarios(String userInput, LLMOptions options) {
        LLMResponse response = generateScenariosWithResponse(userInput, options);
        return response.scenarios();
    }

    @Override
    public LLMResponse generateScenariosWithResponse(String userInput, LLMOptions options) {
        // 模擬 API 延遲
        simulateDelay();

        // 驗證輸入
        if (userInput == null || userInput.trim().isEmpty()) {
            throw new IllegalArgumentException("使用者輸入不能為空");
        }

        // 生成 Mock Scenarios
        List<Scenario> scenarios = generateMockScenarios(userInput);

        // 構建回應
        String rawContent = buildMockRawContent(scenarios);
        
        Map<String, Object> metadata = Map.of(
            "mock", true,
            "userInput", userInput,
            "timestamp", System.currentTimeMillis(),
            "delayMs", delayMs
        );

        return new LLMResponse(
            scenarios,
            rawContent,
            estimateTokens(rawContent),
            "mock-" + options.model(),
            metadata
        );
    }

    @Override
    public List<String> generateImprovementSuggestions(Scenario scenario) {
        simulateDelay();

        return List.of(
            "考慮增加更多的邊界條件測試",
            "步驟描述可以更具體，包含具體的數值",
            "建議增加錯誤訊息的驗證",
            "可以考慮使用 Scenario Outline 處理多組測試資料"
        );
    }

    @Override
    public Map<String, String> generateFeatureDescription(String userInput) {
        simulateDelay();

        return Map.of(
            "title", "Mock Feature: " + extractKeywords(userInput),
            "description", "這是一個 Mock 生成的 Feature 描述，用於測試目的。\n" +
                         "實際使用時，請配置真實的 LLM API。\n" +
                         "使用者輸入：" + userInput.substring(0, Math.min(100, userInput.length()))
        );
    }

    @Override
    public boolean isAvailable() {
        return true; // Mock Adapter 永遠可用
    }

    @Override
    public Map<String, Object> getHealthStatus() {
        return Map.of(
            "service", "Mock LLM",
            "model", "mock-gpt-4",
            "available", true,
            "mock", true,
            "timestamp", System.currentTimeMillis()
        );
    }

    /**
     * 生成 Mock Scenarios
     * 
     * @param userInput 使用者輸入
     * @return Scenario 列表
     */
    private List<Scenario> generateMockScenarios(String userInput) {
        List<Scenario> scenarios = new ArrayList<>();
        
        String feature = extractKeywords(userInput);

        // 生成正向場景
        int positiveCount = Math.max(1, scenarioCount - 1);
        for (int i = 1; i <= positiveCount; i++) {
            scenarios.add(createMockScenario(
                String.format("成功%s - 場景 %d", feature, i),
                Scenario.ScenarioType.POSITIVE,
                i
            ));
        }

        // 生成反向場景
        scenarios.add(createMockScenario(
            String.format("%s失敗 - 輸入無效", feature),
            Scenario.ScenarioType.NEGATIVE,
            99
        ));

        return scenarios;
    }

    /**
     * 創建 Mock Scenario
     * 
     * @param title 標題
     * @param type 類型
     * @param seed 隨機種子
     * @return Scenario
     */
    private Scenario createMockScenario(String title, Scenario.ScenarioType type, int seed) {
        List<Step> givenSteps = List.of(
            Step.of(Step.StepType.GIVEN, "系統已初始化完成"),
            Step.of(Step.StepType.GIVEN, String.format("使用者已登入（Mock ID: %d）", seed))
        );

        List<Step> whenSteps = List.of(
            Step.of(Step.StepType.WHEN, String.format("執行操作 %d", seed))
        );

        List<Step> thenSteps = type == Scenario.ScenarioType.POSITIVE
            ? List.of(
                Step.of(Step.StepType.THEN, "操作成功完成"),
                Step.of(Step.StepType.THEN, "系統返回成功訊息")
            )
            : List.of(
                Step.of(Step.StepType.THEN, "系統返回錯誤訊息"),
                Step.of(Step.StepType.THEN, "操作未被執行")
            );

        return Scenario.builder()
            .title(title)
            .type(type)
            .givenSteps(givenSteps)
            .whenSteps(whenSteps)
            .thenSteps(thenSteps)
            .selected(false)
            .build();
    }

    /**
     * 建構 Mock 原始內容
     * 
     * @param scenarios Scenario 列表
     * @return JSON 格式的原始內容
     */
    private String buildMockRawContent(List<Scenario> scenarios) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"scenarios\": [\n");
        
        for (int i = 0; i < scenarios.size(); i++) {
            Scenario scenario = scenarios.get(i);
            sb.append("    {\n");
            sb.append(String.format("      \"title\": \"%s\",\n", scenario.getTitle()));
            sb.append(String.format("      \"type\": \"%s\",\n", scenario.getType()));
            sb.append("      \"steps\": {\n");
            sb.append(String.format("        \"given\": %s,\n", formatStepsForJson(scenario.getGivenSteps())));
            sb.append(String.format("        \"when\": %s,\n", formatStepsForJson(scenario.getWhenSteps())));
            sb.append(String.format("        \"then\": %s\n", formatStepsForJson(scenario.getThenSteps())));
            sb.append("      }\n");
            sb.append("    }");
            
            if (i < scenarios.size() - 1) {
                sb.append(",");
            }
            sb.append("\n");
        }
        
        sb.append("  ]\n");
        sb.append("}");
        
        return sb.toString();
    }

    /**
     * 格式化步驟為 JSON 陣列
     * 
     * @param steps 步驟列表
     * @return JSON 陣列字串
     */
    private String formatStepsForJson(List<Step> steps) {
        if (steps == null || steps.isEmpty()) {
            return "[]";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("[");
        
        for (int i = 0; i < steps.size(); i++) {
            sb.append("\"").append(steps.get(i).getDescription()).append("\"");
            if (i < steps.size() - 1) {
                sb.append(", ");
            }
        }
        
        sb.append("]");
        return sb.toString();
    }

    /**
     * 提取使用者輸入的關鍵字
     * 
     * @param userInput 使用者輸入
     * @return 關鍵字
     */
    private String extractKeywords(String userInput) {
        if (userInput == null || userInput.trim().isEmpty()) {
            return "功能";
        }

        // 簡化邏輯：取前 20 個字元作為關鍵字
        String keywords = userInput.trim();
        if (keywords.length() > 20) {
            keywords = keywords.substring(0, 20) + "...";
        }

        return keywords;
    }

    /**
     * 模擬 API 延遲
     */
    private void simulateDelay() {
        if (delayMs > 0) {
            try {
                // 加入一些隨機性（±20%）
                int actualDelay = (int) (delayMs * (0.8 + random.nextDouble() * 0.4));
                Thread.sleep(actualDelay);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * 估算 Token 數量
     * 
     * @param text 文字
     * @return 估算的 token 數量
     */
    private int estimateTokens(String text) {
        if (text == null) return 0;
        return text.length() / 4; // 簡化估算
    }
}
