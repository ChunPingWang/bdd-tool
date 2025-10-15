package com.bddtool.domain.service;

import com.bddtool.domain.model.GherkinFeature;
import com.bddtool.domain.model.Scenario;
import com.bddtool.domain.model.Step;
import java.util.List;
import java.util.Map;

/**
 * GherkinGenerationService 領域服務
 * 
 * 定義 Gherkin 場景生成的核心業務邏輯介面。
 * 此服務負責情境拆解、正反向場景生成規則的定義。
 * 遵循六角形架構原則，這是純業務邏輯介面，不包含任何框架依賴。
 * 
 * 職責：
 * 1. 將使用者輸入拆解為多個測試情境
 * 2. 為每個情境生成正向和反向場景
 * 3. 根據業務規則生成合適的 Given/When/Then 步驟
 * 4. 確保生成的場景符合 Gherkin 語法和最佳實踐
 */
public interface GherkinGenerationService {

    /**
     * 情境拆解結果
     * 包含拆解出的情境描述和相關上下文資訊
     */
    record ScenarioContext(
        String description,
        String businessRule,
        Map<String, String> context
    ) {
        /**
         * 創建情境上下文
         * 
         * @param description 情境描述
         * @param businessRule 業務規則
         * @param context 上下文資訊
         */
        public ScenarioContext {
            description = description != null ? description : "";
            businessRule = businessRule != null ? businessRule : "";
            context = context != null ? Map.copyOf(context) : Map.of();
        }

        /**
         * 創建簡單的情境上下文（僅包含描述）
         * 
         * @param description 情境描述
         * @return 情境上下文
         */
        public static ScenarioContext of(String description) {
            return new ScenarioContext(description, "", Map.of());
        }

        /**
         * 創建包含業務規則的情境上下文
         * 
         * @param description 情境描述
         * @param businessRule 業務規則
         * @return 情境上下文
         */
        public static ScenarioContext of(String description, String businessRule) {
            return new ScenarioContext(description, businessRule, Map.of());
        }
    }

    /**
     * 場景生成策略枚舉
     * 定義不同類型的場景生成方式
     */
    enum GenerationStrategy {
        /** 僅生成正向場景 */
        POSITIVE_ONLY,
        /** 僅生成反向場景 */
        NEGATIVE_ONLY,
        /** 生成正向和反向場景 */
        BOTH,
        /** 自動判斷（根據業務規則決定） */
        AUTO
    }

    /**
     * 場景生成選項
     * 配置場景生成的各種參數
     */
    record GenerationOptions(
        GenerationStrategy strategy,
        boolean includeBackground,
        boolean generateOutlines,
        int maxScenariosPerContext
    ) {
        /**
         * 創建場景生成選項
         */
        public GenerationOptions {
            if (maxScenariosPerContext <= 0) {
                throw new IllegalArgumentException("maxScenariosPerContext must be positive");
            }
        }

        /**
         * 創建預設選項
         * 
         * @return 預設生成選項
         */
        public static GenerationOptions defaults() {
            return new GenerationOptions(
                GenerationStrategy.BOTH,
                true,
                false,
                10
            );
        }

        /**
         * 創建僅生成正向場景的選項
         * 
         * @return 正向場景選項
         */
        public static GenerationOptions positiveOnly() {
            return new GenerationOptions(
                GenerationStrategy.POSITIVE_ONLY,
                true,
                false,
                10
            );
        }

        /**
         * 創建自動判斷的選項
         * 
         * @return 自動判斷選項
         */
        public static GenerationOptions auto() {
            return new GenerationOptions(
                GenerationStrategy.AUTO,
                true,
                true,
                10
            );
        }
    }

    /**
     * 將使用者輸入拆解為多個測試情境
     * 
     * 此方法負責分析使用者輸入，識別其中的業務規則、邊界條件、
     * 異常情況等，並將其拆解為多個獨立的測試情境。
     * 
     * @param userInput 使用者輸入的需求描述
     * @return 拆解出的情境列表
     * @throws IllegalArgumentException 如果輸入為空或無效
     */
    List<ScenarioContext> decomposeIntoContexts(String userInput);

    /**
     * 根據情境上下文生成正向場景
     * 
     * 正向場景（Happy Path）描述系統在正常情況下的預期行為。
     * 
     * @param context 情境上下文
     * @return 生成的正向場景
     * @throws IllegalArgumentException 如果上下文無效
     */
    Scenario generatePositiveScenario(ScenarioContext context);

    /**
     * 根據情境上下文生成反向場景列表
     * 
     * 反向場景（Negative/Unhappy Path）描述系統在異常情況下的行為，
     * 包括錯誤處理、邊界條件、異常輸入等情況。
     * 
     * @param context 情境上下文
     * @return 生成的反向場景列表
     * @throws IllegalArgumentException 如果上下文無效
     */
    List<Scenario> generateNegativeScenarios(ScenarioContext context);

    /**
     * 根據情境上下文和選項生成所有場景
     * 
     * 此方法是高層次的場景生成方法，根據配置的選項決定生成哪些類型的場景。
     * 
     * @param context 情境上下文
     * @param options 生成選項
     * @return 生成的場景列表
     * @throws IllegalArgumentException 如果參數無效
     */
    List<Scenario> generateScenarios(ScenarioContext context, GenerationOptions options);

    /**
     * 從使用者輸入生成完整的 GherkinFeature
     * 
     * 此方法整合了情境拆解和場景生成的完整流程：
     * 1. 拆解使用者輸入為多個情境
     * 2. 為每個情境生成相應的場景
     * 3. 組合成完整的 Feature
     * 
     * @param userInput 使用者輸入
     * @param featureTitle Feature 標題
     * @param featureDescription Feature 描述
     * @param options 生成選項
     * @return 生成的 GherkinFeature
     * @throws IllegalArgumentException 如果參數無效
     */
    GherkinFeature generateFeature(
        String userInput,
        String featureTitle,
        String featureDescription,
        GenerationOptions options
    );

    /**
     * 驗證生成的步驟是否符合 Gherkin 最佳實踐
     * 
     * 檢查項目包括：
     * - Given 步驟應描述前置條件
     * - When 步驟應描述動作
     * - Then 步驟應描述預期結果
     * - And/But 步驟的正確使用
     * 
     * @param steps 要驗證的步驟列表
     * @return true 如果步驟符合最佳實踐
     */
    boolean validateStepsBestPractices(List<Step> steps);

    /**
     * 為情境上下文建議合適的 Given 步驟
     * 
     * 根據情境的業務規則和上下文資訊，建議合適的前置條件步驟。
     * 
     * @param context 情境上下文
     * @return 建議的 Given 步驟列表
     */
    List<Step> suggestGivenSteps(ScenarioContext context);

    /**
     * 為情境上下文建議合適的 When 步驟
     * 
     * 根據情境描述，建議執行的動作步驟。
     * 
     * @param context 情境上下文
     * @return 建議的 When 步驟列表
     */
    List<Step> suggestWhenSteps(ScenarioContext context);

    /**
     * 為情境上下文建議合適的 Then 步驟
     * 
     * 根據情境的預期結果，建議驗證步驟。
     * 
     * @param context 情境上下文
     * @param isPositive 是否為正向場景
     * @return 建議的 Then 步驟列表
     */
    List<Step> suggestThenSteps(ScenarioContext context, boolean isPositive);

    /**
     * 判斷情境是否需要生成反向場景
     * 
     * 某些情境可能不需要反向場景（例如單純的查詢操作），
     * 此方法根據業務規則判斷是否需要生成反向場景。
     * 
     * @param context 情境上下文
     * @return true 如果需要生成反向場景
     */
    boolean shouldGenerateNegativeScenarios(ScenarioContext context);

    /**
     * 識別情境中的邊界條件
     * 
     * 分析情境上下文，識別可能的邊界條件，用於生成邊界值測試場景。
     * 
     * @param context 情境上下文
     * @return 識別出的邊界條件描述列表
     */
    List<String> identifyBoundaryConditions(ScenarioContext context);

    /**
     * 從業務規則中提取關鍵實體和動作
     * 
     * 分析業務規則文本，提取其中的關鍵實體（名詞）和動作（動詞），
     * 用於生成更精確的測試步驟。
     * 
     * @param businessRule 業務規則描述
     * @return 包含實體和動作的 Map
     */
    Map<String, List<String>> extractEntitiesAndActions(String businessRule);
}
