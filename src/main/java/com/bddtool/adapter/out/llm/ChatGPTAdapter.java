package com.bddtool.adapter.out.llm;

import com.bddtool.domain.model.Scenario;
import com.bddtool.domain.model.Step;
import com.bddtool.domain.port.LLMPort;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * ChatGPTAdapter
 * 
 * 實作 LLMPort 介面，整合 OpenAI ChatGPT API。
 * 這是 Adapter Layer 的一部分，負責與外部 LLM 服務的實際整合。
 * 
 * 遵循六角形架構原則：
 * - 實作 Domain Layer 定義的 LLMPort 介面
 * - 使用 Spring 註解（@Component）
 * - 包含所有技術實現細節（HTTP 調用、JSON 解析等）
 * - 可以被其他 LLM Adapter 替換（如 ClaudeAdapter）
 * 
 * 功能：
 * 1. 調用 OpenAI ChatGPT API
 * 2. 設計和管理 Prompt Template
 * 3. 解析 API 回應並轉換為 Domain Model
 * 4. 處理錯誤和重試邏輯
 * 5. 記錄 API 調用日誌
 * 
 * 注意：此 Adapter 只在 llm.provider=openai 時啟用
 */
@Slf4j
@Component
@org.springframework.boot.autoconfigure.condition.ConditionalOnProperty(
    name = "llm.provider", 
    havingValue = "openai"
)
public class ChatGPTAdapter implements LLMPort {

    private static final String OPENAI_API_URL = "https://api.openai.com/v1/chat/completions";
    
    // Prompt Template
    private static final String SCENARIO_GENERATION_PROMPT = """
        你是一個專業的 BDD (Behavior-Driven Development) 測試場景設計專家。
        請根據使用者提供的需求描述，生成詳細的 Gherkin 格式測試場景。
        
        要求：
        1. 生成正向場景（Happy Path）和反向場景（Error Cases）
        2. 每個場景包含清晰的 Given、When、Then 步驟
        3. 場景標題要具體且描述性強
        4. 步驟要可測試且具體
        5. 至少生成 3 個場景（2 個正向，1 個反向）
        
        輸出格式（JSON）：
        {
          "scenarios": [
            {
              "title": "場景標題",
              "type": "POSITIVE 或 NEGATIVE",
              "steps": {
                "given": ["Given 步驟 1", "Given 步驟 2"],
                "when": ["When 步驟"],
                "then": ["Then 步驟 1", "Then 步驟 2"]
              }
            }
          ]
        }
        
        使用者需求：
        %s
        
        請只返回 JSON 格式的回應，不要包含其他說明文字。
        """;

    private static final String FEATURE_DESCRIPTION_PROMPT = """
        請根據使用者需求，生成一個合適的 Feature 標題和描述。
        
        要求：
        1. Feature 標題要簡潔明瞭（5-15 字）
        2. Feature 描述要詳細說明功能目的和價值（30-100 字）
        3. 使用業務語言，而非技術術語
        
        輸出格式（JSON）：
        {
          "title": "Feature 標題",
          "description": "Feature 詳細描述"
        }
        
        使用者需求：
        %s
        
        請只返回 JSON 格式的回應。
        """;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final String apiKey;
    private final String defaultModel;
    private final int timeout;

    /**
     * 建構子注入
     * 
     * @param apiKey OpenAI API Key
     * @param defaultModel 預設模型
     * @param timeout 超時時間（秒）
     */
    public ChatGPTAdapter(
        @Value("${llm.openai.api-key:}") String apiKey,
        @Value("${llm.openai.model:gpt-4}") String defaultModel,
        @Value("${llm.timeout:30}") int timeout
    ) {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
        this.apiKey = apiKey;
        this.defaultModel = defaultModel;
        this.timeout = timeout;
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
        log.info("開始生成 Gherkin Scenarios，輸入長度: {} 字元，模型: {}", 
            userInput.length(), options.model());
        
        validateInput(userInput);
        
        long startTime = System.currentTimeMillis();
        
        try {
            // 1. 準備 Prompt
            String prompt = String.format(SCENARIO_GENERATION_PROMPT, userInput);
            log.debug("Prompt 準備完成，長度: {} 字元", prompt.length());
            
            // 2. 調用 ChatGPT API
            String rawResponse = callChatGPT(prompt, options);
            log.debug("ChatGPT API 回應成功，回應長度: {} 字元", rawResponse.length());
            
            // 3. 解析回應
            List<Scenario> scenarios = parseScenarios(rawResponse);
            log.info("成功生成 {} 個 Scenarios", scenarios.size());
            
            // 4. 計算 Token 和成本
            int totalTokens = estimateTokens(prompt + rawResponse);
            double estimatedCost = estimateCost(totalTokens, options.model());
            
            long duration = System.currentTimeMillis() - startTime;
            log.info("生成完成，耗時: {} ms，預估 Token: {}，預估成本: ${}", 
                duration, totalTokens, String.format("%.4f", estimatedCost));
            
            // 5. 構建回應
            Map<String, Object> metadata = Map.of(
                "userInput", userInput,
                "promptLength", prompt.length(),
                "responseLength", rawResponse.length(),
                "timestamp", System.currentTimeMillis(),
                "duration", duration,
                "estimatedCost", estimatedCost
            );
            
            return new LLMResponse(
                scenarios,
                rawResponse,
                totalTokens,
                options.model(),
                metadata
            );
            
        } catch (HttpClientErrorException e) {
            log.error("ChatGPT API 客戶端錯誤: {}", e.getStatusCode(), e);
            throw handleHttpClientError(e);
        } catch (HttpServerErrorException e) {
            log.error("ChatGPT API 伺服器錯誤: {}", e.getStatusCode(), e);
            throw handleHttpServerError(e);
        } catch (Exception e) {
            log.error("生成 Scenarios 失敗: {}", e.getMessage(), e);
            throw new LLMException(
                "生成 Scenarios 失敗: " + e.getMessage(),
                "GENERATION_ERROR",
                Map.of("userInput", userInput),
                e
            );
        }
    }

    @Override
    public List<String> generateImprovementSuggestions(Scenario scenario) {
        String prompt = String.format("""
            請分析以下 Gherkin Scenario 並提供改進建議：
            
            Scenario: %s
            Given:
            %s
            When:
            %s
            Then:
            %s
            
            請提供 3-5 個具體的改進建議，格式為 JSON 陣列：
            ["建議1", "建議2", "建議3"]
            """,
            scenario.getTitle(),
            formatSteps(scenario.getGivenSteps()),
            formatSteps(scenario.getWhenSteps()),
            formatSteps(scenario.getThenSteps())
        );

        try {
            String response = callChatGPT(prompt, LLMOptions.defaults());
            JsonNode root = objectMapper.readTree(response);
            
            List<String> suggestions = new ArrayList<>();
            if (root.isArray()) {
                for (JsonNode node : root) {
                    suggestions.add(node.asText());
                }
            }
            
            return suggestions;
            
        } catch (Exception e) {
            throw new LLMException(
                "生成改進建議失敗: " + e.getMessage(),
                "SUGGESTION_ERROR",
                Map.of("scenarioTitle", scenario.getTitle()),
                e
            );
        }
    }

    @Override
    public Map<String, String> generateFeatureDescription(String userInput) {
        validateInput(userInput);
        
        try {
            String prompt = String.format(FEATURE_DESCRIPTION_PROMPT, userInput);
            String response = callChatGPT(prompt, LLMOptions.defaults());
            
            JsonNode root = objectMapper.readTree(response);
            
            return Map.of(
                "title", root.get("title").asText(),
                "description", root.get("description").asText()
            );
            
        } catch (Exception e) {
            throw new LLMException(
                "生成 Feature 描述失敗: " + e.getMessage(),
                "DESCRIPTION_ERROR",
                Map.of("userInput", userInput),
                e
            );
        }
    }

    @Override
    public boolean isAvailable() {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            log.warn("ChatGPT 不可用：API Key 未配置");
            return false;
        }
        
        try {
            log.debug("檢查 ChatGPT 服務可用性...");
            // 簡單的健康檢查：發送一個最小的請求
            String prompt = "Say 'OK'";
            callChatGPT(prompt, LLMOptions.deterministic());
            log.info("ChatGPT 服務可用");
            return true;
        } catch (Exception e) {
            log.warn("ChatGPT 服務不可用: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public Map<String, Object> getHealthStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("service", "OpenAI ChatGPT");
        status.put("model", defaultModel);
        status.put("available", isAvailable());
        status.put("apiKeyConfigured", apiKey != null && !apiKey.trim().isEmpty());
        status.put("timestamp", System.currentTimeMillis());
        
        return status;
    }

    /**
     * 調用 ChatGPT API
     * 
     * @param prompt Prompt 內容
     * @param options LLM 選項
     * @return API 回應內容
     * @throws LLMException 如果調用失敗
     */
    private String callChatGPT(String prompt, LLMOptions options) {
        // 檢查 API Key
        if (apiKey == null || apiKey.trim().isEmpty()) {
            log.error("OpenAI API Key 未配置");
            throw new LLMException(
                "OpenAI API Key 未配置",
                "AUTHENTICATION",
                Map.of("hint", "請在 application.yml 中設定 llm.openai.api-key")
            );
        }

        log.debug("準備調用 ChatGPT API，模型: {}，Temperature: {}，Max Tokens: {}", 
            options.model(), options.temperature(), options.maxTokens());

        try {
            // 準備請求
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", options.model());
            requestBody.put("temperature", options.temperature());
            requestBody.put("max_tokens", options.maxTokens());
            requestBody.put("messages", List.of(
                Map.of("role", "user", "content", prompt)
            ));

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

            log.debug("發送請求到 OpenAI API: {}", OPENAI_API_URL);
            long startTime = System.currentTimeMillis();

            // 發送請求
            ResponseEntity<String> response = restTemplate.exchange(
                OPENAI_API_URL,
                HttpMethod.POST,
                request,
                String.class
            );

            long duration = System.currentTimeMillis() - startTime;
            log.debug("API 調用成功，耗時: {} ms", duration);

            // 解析回應
            JsonNode root = objectMapper.readTree(response.getBody());
            String content = root
                .get("choices")
                .get(0)
                .get("message")
                .get("content")
                .asText();

            // 記錄 Token 使用量（如果 API 有返回）
            if (root.has("usage")) {
                JsonNode usage = root.get("usage");
                int promptTokens = usage.get("prompt_tokens").asInt();
                int completionTokens = usage.get("completion_tokens").asInt();
                int totalTokens = usage.get("total_tokens").asInt();
                
                log.info("Token 使用量 - Prompt: {}, Completion: {}, Total: {}", 
                    promptTokens, completionTokens, totalTokens);
            }

            return content.trim();

        } catch (HttpClientErrorException | HttpServerErrorException e) {
            log.warn("HTTP 錯誤: {} - {}", e.getStatusCode(), e.getStatusText());
            throw e; // 讓上層處理 HTTP 錯誤
        } catch (Exception e) {
            log.error("調用 ChatGPT API 失敗: {}", e.getMessage(), e);
            throw new LLMException(
                "調用 ChatGPT API 失敗: " + e.getMessage(),
                "API_CALL_ERROR",
                Map.of("model", options.model()),
                e
            );
        }
    }

    /**
     * 解析 Scenarios
     * 
     * @param jsonResponse JSON 回應
     * @return Scenario 列表
     */
    private List<Scenario> parseScenarios(String jsonResponse) {
        try {
            // 提取 JSON（可能包含在 markdown code block 中）
            String cleanJson = extractJson(jsonResponse);
            
            JsonNode root = objectMapper.readTree(cleanJson);
            JsonNode scenariosNode = root.get("scenarios");
            
            if (scenariosNode == null || !scenariosNode.isArray()) {
                throw new LLMException(
                    "回應格式不正確：缺少 'scenarios' 陣列",
                    "PARSE_ERROR",
                    Map.of("response", jsonResponse)
                );
            }

            List<Scenario> scenarios = new ArrayList<>();
            
            for (JsonNode scenarioNode : scenariosNode) {
                Scenario scenario = parseScenario(scenarioNode);
                scenarios.add(scenario);
            }

            if (scenarios.isEmpty()) {
                throw new LLMException(
                    "未能生成任何 Scenario",
                    "EMPTY_RESULT",
                    Map.of("response", jsonResponse)
                );
            }

            return scenarios;
            
        } catch (LLMException e) {
            throw e;
        } catch (Exception e) {
            throw new LLMException(
                "解析 Scenarios 失敗: " + e.getMessage(),
                "PARSE_ERROR",
                Map.of("response", jsonResponse),
                e
            );
        }
    }

    /**
     * 解析單個 Scenario
     * 
     * @param scenarioNode JSON 節點
     * @return Scenario
     */
    private Scenario parseScenario(JsonNode scenarioNode) {
        String title = scenarioNode.get("title").asText();
        String typeStr = scenarioNode.get("type").asText();
        Scenario.ScenarioType type = Scenario.ScenarioType.valueOf(typeStr);
        
        JsonNode stepsNode = scenarioNode.get("steps");
        
        List<Step> givenSteps = parseSteps(stepsNode.get("given"), Step.StepType.GIVEN);
        List<Step> whenSteps = parseSteps(stepsNode.get("when"), Step.StepType.WHEN);
        List<Step> thenSteps = parseSteps(stepsNode.get("then"), Step.StepType.THEN);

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
     * 解析步驟列表
     * 
     * @param stepsNode JSON 節點
     * @param stepType 步驟類型
     * @return Step 列表
     */
    private List<Step> parseSteps(JsonNode stepsNode, Step.StepType stepType) {
        List<Step> steps = new ArrayList<>();
        
        if (stepsNode != null && stepsNode.isArray()) {
            for (JsonNode stepNode : stepsNode) {
                String description = stepNode.asText();
                steps.add(Step.of(stepType, description));
            }
        }
        
        return steps;
    }

    /**
     * 提取 JSON（從可能包含 markdown 的回應中）
     * 
     * @param response 原始回應
     * @return 清理後的 JSON
     */
    private String extractJson(String response) {
        // 移除 markdown code block
        Pattern pattern = Pattern.compile("```(?:json)?\\s*([\\s\\S]*?)```");
        Matcher matcher = pattern.matcher(response);
        
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        
        return response.trim();
    }

    /**
     * 格式化步驟（用於 prompt）
     * 
     * @param steps 步驟列表
     * @return 格式化的步驟字串
     */
    private String formatSteps(List<Step> steps) {
        if (steps == null || steps.isEmpty()) {
            return "（無）";
        }
        
        StringBuilder sb = new StringBuilder();
        for (Step step : steps) {
            sb.append("  - ").append(step.getDescription()).append("\n");
        }
        return sb.toString();
    }

    /**
     * 驗證輸入
     * 
     * @param userInput 使用者輸入
     * @throws IllegalArgumentException 如果輸入無效
     */
    private void validateInput(String userInput) {
        if (userInput == null || userInput.trim().isEmpty()) {
            throw new IllegalArgumentException("使用者輸入不能為空");
        }
        
        if (userInput.length() < 10) {
            throw new IllegalArgumentException(
                "使用者輸入太短，請提供更詳細的描述（至少 10 個字元）"
            );
        }
        
        if (userInput.length() > 10000) {
            throw new IllegalArgumentException(
                "使用者輸入太長，請限制在 10000 個字元以內"
            );
        }
    }

    /**
     * 估算 Token 數量
     * 
     * 簡單估算：1 token ≈ 4 characters（英文）或 1.5 characters（中文）
     * 
     * @param text 文字
     * @return 估算的 token 數量
     */
    private int estimateTokens(String text) {
        if (text == null) return 0;
        
        // 簡化的估算邏輯
        int chineseChars = text.replaceAll("[^\\u4e00-\\u9fa5]", "").length();
        int otherChars = text.length() - chineseChars;
        
        return (int) (chineseChars / 1.5 + otherChars / 4.0);
    }

    /**
     * 估算 API 調用成本
     * 
     * 基於 OpenAI 官方定價（2024年1月）：
     * - GPT-4: $0.03 / 1K input tokens, $0.06 / 1K output tokens
     * - GPT-4-Turbo: $0.01 / 1K input tokens, $0.03 / 1K output tokens
     * - GPT-3.5-Turbo: $0.0015 / 1K input tokens, $0.002 / 1K output tokens
     * 
     * 注意：這是簡化的估算，實際成本可能不同
     * 
     * @param totalTokens 總 token 數
     * @param model 模型名稱
     * @return 估算成本（美元）
     */
    private double estimateCost(int totalTokens, String model) {
        double costPer1KTokens;
        
        if (model.contains("gpt-4-turbo")) {
            costPer1KTokens = 0.02; // 平均值 (input + output) / 2
        } else if (model.contains("gpt-4")) {
            costPer1KTokens = 0.045; // 平均值 (input + output) / 2
        } else if (model.contains("gpt-3.5")) {
            costPer1KTokens = 0.00175; // 平均值 (input + output) / 2
        } else {
            costPer1KTokens = 0.02; // 預設值
        }
        
        return (totalTokens / 1000.0) * costPer1KTokens;
    }

    /**
     * 處理 HTTP 客戶端錯誤（4xx）
     * 
     * @param e HTTP 客戶端異常
     * @return LLMException
     */
    private LLMException handleHttpClientError(HttpClientErrorException e) {
        HttpStatus status = (HttpStatus) e.getStatusCode();
        String responseBody = e.getResponseBodyAsString();
        
        Map<String, Object> details = Map.of(
            "statusCode", status.value(),
            "statusText", status.getReasonPhrase(),
            "responseBody", responseBody
        );

        if (status == HttpStatus.UNAUTHORIZED || status == HttpStatus.FORBIDDEN) {
            return new LLMException(
                "OpenAI API 認證失敗，請檢查 API Key",
                "AUTHENTICATION",
                details,
                e
            );
        } else if (status == HttpStatus.TOO_MANY_REQUESTS) {
            return new LLMException(
                "OpenAI API 速率限制，請稍後再試",
                "RATE_LIMIT",
                details,
                e
            );
        } else {
            return new LLMException(
                "OpenAI API 請求錯誤: " + status.getReasonPhrase(),
                "CLIENT_ERROR",
                details,
                e
            );
        }
    }

    /**
     * 處理 HTTP 伺服器錯誤（5xx）
     * 
     * @param e HTTP 伺服器異常
     * @return LLMException
     */
    private LLMException handleHttpServerError(HttpServerErrorException e) {
        HttpStatus status = (HttpStatus) e.getStatusCode();
        
        Map<String, Object> details = Map.of(
            "statusCode", status.value(),
            "statusText", status.getReasonPhrase()
        );

        return new LLMException(
            "OpenAI API 伺服器錯誤，請稍後再試",
            "SERVER_ERROR",
            details,
            e
        );
    }
}
