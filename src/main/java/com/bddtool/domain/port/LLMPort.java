package com.bddtool.domain.port;

import com.bddtool.domain.model.Scenario;
import java.util.List;
import java.util.Map;

/**
 * LLMPort 輸出埠（介面）
 * 
 * 定義與 LLM（大型語言模型）交互的介面。
 * 此 Port 遵循六角形架構原則，由 Domain Layer 定義，在 Adapter Layer 實作。
 * Domain Layer 和 Application Layer 依賴此介面，而不依賴具體的 LLM 實作。
 * 
 * 職責：
 * 1. 接收使用者輸入並生成 Gherkin Scenarios
 * 2. 提供統一的 LLM 調用介面
 * 3. 隔離 Domain Layer 與外部 LLM 服務的具體實作
 */
public interface LLMPort {

    /**
     * LLM 配置選項
     * 用於控制 LLM 的行為和輸出品質
     */
    record LLMOptions(
        double temperature,
        int maxTokens,
        String model,
        Map<String, Object> additionalParams
    ) {
        /**
         * 創建 LLM 選項
         */
        public LLMOptions {
            if (temperature < 0.0 || temperature > 2.0) {
                throw new IllegalArgumentException("Temperature must be between 0.0 and 2.0");
            }
            if (maxTokens <= 0) {
                throw new IllegalArgumentException("MaxTokens must be positive");
            }
            model = model != null ? model : "gpt-4";
            additionalParams = additionalParams != null ? Map.copyOf(additionalParams) : Map.of();
        }

        /**
         * 創建預設選項
         * 
         * @return 預設 LLM 選項
         */
        public static LLMOptions defaults() {
            return new LLMOptions(0.7, 2000, "gpt-4", Map.of());
        }

        /**
         * 創建高創造性選項（temperature 較高）
         * 
         * @return 高創造性選項
         */
        public static LLMOptions creative() {
            return new LLMOptions(1.2, 2000, "gpt-4", Map.of());
        }

        /**
         * 創建低創造性選項（temperature 較低，更確定性）
         * 
         * @return 低創造性選項
         */
        public static LLMOptions deterministic() {
            return new LLMOptions(0.3, 2000, "gpt-4", Map.of());
        }

        /**
         * 使用特定模型創建選項
         * 
         * @param model 模型名稱
         * @return LLM 選項
         */
        public static LLMOptions withModel(String model) {
            return new LLMOptions(0.7, 2000, model, Map.of());
        }
    }

    /**
     * LLM 回應結果
     * 包含生成的內容和元資訊
     */
    record LLMResponse(
        List<Scenario> scenarios,
        String rawContent,
        int tokensUsed,
        String model,
        Map<String, Object> metadata
    ) {
        /**
         * 創建 LLM 回應
         */
        public LLMResponse {
            scenarios = scenarios != null ? List.copyOf(scenarios) : List.of();
            rawContent = rawContent != null ? rawContent : "";
            model = model != null ? model : "";
            metadata = metadata != null ? Map.copyOf(metadata) : Map.of();
        }

        /**
         * 判斷是否成功生成 Scenarios
         * 
         * @return true 如果生成了至少一個 Scenario
         */
        public boolean hasScenarios() {
            return !scenarios.isEmpty();
        }

        /**
         * 獲取 Scenario 數量
         * 
         * @return Scenario 數量
         */
        public int scenarioCount() {
            return scenarios.size();
        }
    }

    /**
     * 根據使用者輸入生成 Gherkin Scenarios
     * 
     * 此方法是 LLMPort 的核心方法，接收使用者的需求描述，
     * 調用 LLM 生成符合 Gherkin 格式的測試場景。
     * 
     * @param userInput 使用者輸入的需求描述
     * @return 生成的 Scenario 列表
     * @throws LLMException 如果 LLM 調用失敗
     * @throws IllegalArgumentException 如果輸入為空或無效
     */
    List<Scenario> generateScenarios(String userInput);

    /**
     * 根據使用者輸入和選項生成 Gherkin Scenarios
     * 
     * 此方法提供更多控制選項，允許調整 LLM 的行為。
     * 
     * @param userInput 使用者輸入的需求描述
     * @param options LLM 配置選項
     * @return 生成的 Scenario 列表
     * @throws LLMException 如果 LLM 調用失敗
     * @throws IllegalArgumentException 如果參數無效
     */
    List<Scenario> generateScenarios(String userInput, LLMOptions options);

    /**
     * 根據使用者輸入生成 Scenarios 並返回完整回應
     * 
     * 此方法返回更詳細的回應資訊，包括原始內容和元資料。
     * 
     * @param userInput 使用者輸入的需求描述
     * @param options LLM 配置選項
     * @return LLM 回應，包含 Scenarios 和元資訊
     * @throws LLMException 如果 LLM 調用失敗
     * @throws IllegalArgumentException 如果參數無效
     */
    LLMResponse generateScenariosWithResponse(String userInput, LLMOptions options);

    /**
     * 根據現有 Scenario 生成改進建議
     * 
     * 使用 LLM 分析現有的 Scenario，提供改進建議。
     * 
     * @param scenario 要分析的 Scenario
     * @return 改進建議列表
     * @throws LLMException 如果 LLM 調用失敗
     */
    List<String> generateImprovementSuggestions(Scenario scenario);

    /**
     * 根據使用者輸入生成 Feature 描述
     * 
     * 使用 LLM 根據使用者輸入生成合適的 Feature 標題和描述。
     * 
     * @param userInput 使用者輸入的需求描述
     * @return Map，包含 "title" 和 "description" 鍵
     * @throws LLMException 如果 LLM 調用失敗
     */
    Map<String, String> generateFeatureDescription(String userInput);

    /**
     * 驗證 LLM 連接是否正常
     * 
     * 測試與 LLM 服務的連接，確保可以正常使用。
     * 
     * @return true 如果連接正常
     */
    boolean isAvailable();

    /**
     * 獲取 LLM 服務的健康狀態
     * 
     * @return 健康狀態資訊
     */
    Map<String, Object> getHealthStatus();

    /**
     * LLM 異常
     * 
     * 當 LLM 調用失敗時拋出的異常
     */
    class LLMException extends RuntimeException {
        private final String errorCode;
        private final Map<String, Object> details;

        /**
         * 創建 LLM 異常
         * 
         * @param message 錯誤訊息
         */
        public LLMException(String message) {
            super(message);
            this.errorCode = "UNKNOWN";
            this.details = Map.of();
        }

        /**
         * 創建帶錯誤代碼的 LLM 異常
         * 
         * @param message 錯誤訊息
         * @param errorCode 錯誤代碼
         */
        public LLMException(String message, String errorCode) {
            super(message);
            this.errorCode = errorCode;
            this.details = Map.of();
        }

        /**
         * 創建帶詳細資訊的 LLM 異常
         * 
         * @param message 錯誤訊息
         * @param errorCode 錯誤代碼
         * @param details 詳細資訊
         */
        public LLMException(String message, String errorCode, Map<String, Object> details) {
            super(message);
            this.errorCode = errorCode;
            this.details = details != null ? Map.copyOf(details) : Map.of();
        }

        /**
         * 創建帶原因的 LLM 異常
         * 
         * @param message 錯誤訊息
         * @param cause 原因
         */
        public LLMException(String message, Throwable cause) {
            super(message, cause);
            this.errorCode = "UNKNOWN";
            this.details = Map.of();
        }

        /**
         * 創建完整的 LLM 異常
         * 
         * @param message 錯誤訊息
         * @param errorCode 錯誤代碼
         * @param details 詳細資訊
         * @param cause 原因
         */
        public LLMException(String message, String errorCode, Map<String, Object> details, Throwable cause) {
            super(message, cause);
            this.errorCode = errorCode;
            this.details = details != null ? Map.copyOf(details) : Map.of();
        }

        /**
         * 獲取錯誤代碼
         * 
         * @return 錯誤代碼
         */
        public String getErrorCode() {
            return errorCode;
        }

        /**
         * 獲取詳細資訊
         * 
         * @return 詳細資訊
         */
        public Map<String, Object> getDetails() {
            return details;
        }

        /**
         * 判斷是否為速率限制錯誤
         * 
         * @return true 如果是速率限制錯誤
         */
        public boolean isRateLimitError() {
            return "RATE_LIMIT".equals(errorCode);
        }

        /**
         * 判斷是否為認證錯誤
         * 
         * @return true 如果是認證錯誤
         */
        public boolean isAuthenticationError() {
            return "AUTHENTICATION".equals(errorCode);
        }

        /**
         * 判斷是否為網路錯誤
         * 
         * @return true 如果是網路錯誤
         */
        public boolean isNetworkError() {
            return "NETWORK".equals(errorCode);
        }
    }
}
