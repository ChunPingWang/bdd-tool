package com.bddtool.domain.service;

import com.bddtool.domain.model.GherkinFeature;
import com.bddtool.domain.model.Scenario;
import com.bddtool.domain.model.Step;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

/**
 * GherkinGenerationService 領域服務測試
 * 
 * 測試範圍：
 * - ScenarioContext 值物件
 * - GenerationStrategy 枚舉
 * - GenerationOptions 值物件
 * - 介面方法簽名和預設行為（如果有）
 */
@DisplayName("GherkinGenerationService 領域服務測試")
class GherkinGenerationServiceTest {

    @Nested
    @DisplayName("ScenarioContext 測試")
    class ScenarioContextTests {

        @Test
        @DisplayName("應該成功建立 ScenarioContext")
        void shouldCreateScenarioContext() {
            // Given
            String description = "使用者登入功能";
            String businessRule = "使用者必須提供有效的帳號密碼";
            Map<String, String> context = Map.of("role", "user");

            // When
            var scenarioContext = new GherkinGenerationService.ScenarioContext(
                description, businessRule, context
            );

            // Then
            assertThat(scenarioContext.description()).isEqualTo(description);
            assertThat(scenarioContext.businessRule()).isEqualTo(businessRule);
            assertThat(scenarioContext.context()).containsEntry("role", "user");
        }

        @Test
        @DisplayName("應該使用 of() 工廠方法建立簡單的 ScenarioContext")
        void shouldCreateScenarioContext_UsingFactoryMethod() {
            // When
            var scenarioContext = GherkinGenerationService.ScenarioContext.of("測試描述");

            // Then
            assertThat(scenarioContext.description()).isEqualTo("測試描述");
            assertThat(scenarioContext.businessRule()).isEmpty();
            assertThat(scenarioContext.context()).isEmpty();
        }

        @Test
        @DisplayName("應該使用 of() 工廠方法建立包含業務規則的 ScenarioContext")
        void shouldCreateScenarioContext_WithBusinessRule() {
            // When
            var scenarioContext = GherkinGenerationService.ScenarioContext.of(
                "測試描述", "業務規則"
            );

            // Then
            assertThat(scenarioContext.description()).isEqualTo("測試描述");
            assertThat(scenarioContext.businessRule()).isEqualTo("業務規則");
            assertThat(scenarioContext.context()).isEmpty();
        }

        @Test
        @DisplayName("應該處理 null 參數")
        void shouldHandleNullParameters() {
            // When
            var scenarioContext = new GherkinGenerationService.ScenarioContext(
                null, null, null
            );

            // Then
            assertThat(scenarioContext.description()).isEmpty();
            assertThat(scenarioContext.businessRule()).isEmpty();
            assertThat(scenarioContext.context()).isEmpty();
        }

        @Test
        @DisplayName("Context Map 應該是不可變的")
        void context_ShouldBeImmutable() {
            // Given
            Map<String, String> mutableMap = new java.util.HashMap<>();
            mutableMap.put("key", "value");
            
            var scenarioContext = new GherkinGenerationService.ScenarioContext(
                "desc", "rule", mutableMap
            );

            // When & Then
            assertThatThrownBy(() -> scenarioContext.context().put("newKey", "newValue"))
                .isInstanceOf(UnsupportedOperationException.class);
        }

        @Test
        @DisplayName("修改原始 Map 不應影響 ScenarioContext")
        void modifyingOriginalMap_ShouldNotAffectContext() {
            // Given
            Map<String, String> mutableMap = new java.util.HashMap<>();
            mutableMap.put("key", "value");
            
            var scenarioContext = new GherkinGenerationService.ScenarioContext(
                "desc", "rule", mutableMap
            );
            
            // When
            mutableMap.put("newKey", "newValue");

            // Then
            assertThat(scenarioContext.context()).hasSize(1);
            assertThat(scenarioContext.context()).containsOnlyKeys("key");
        }
    }

    @Nested
    @DisplayName("GenerationStrategy 測試")
    class GenerationStrategyTests {

        @Test
        @DisplayName("應該有所有預期的策略")
        void shouldHaveAllExpectedStrategies() {
            // When & Then
            assertThat(GherkinGenerationService.GenerationStrategy.values())
                .hasSize(4)
                .contains(
                    GherkinGenerationService.GenerationStrategy.POSITIVE_ONLY,
                    GherkinGenerationService.GenerationStrategy.NEGATIVE_ONLY,
                    GherkinGenerationService.GenerationStrategy.BOTH,
                    GherkinGenerationService.GenerationStrategy.AUTO
                );
        }

        @Test
        @DisplayName("應該能夠通過名稱取得策略")
        void shouldGetStrategyByName() {
            // When
            var strategy = GherkinGenerationService.GenerationStrategy.valueOf("POSITIVE_ONLY");

            // Then
            assertThat(strategy).isEqualTo(GherkinGenerationService.GenerationStrategy.POSITIVE_ONLY);
        }
    }

    @Nested
    @DisplayName("GenerationOptions 測試")
    class GenerationOptionsTests {

        @Test
        @DisplayName("應該成功建立 GenerationOptions")
        void shouldCreateGenerationOptions() {
            // When
            var options = new GherkinGenerationService.GenerationOptions(
                GherkinGenerationService.GenerationStrategy.BOTH,
                true,
                false,
                10
            );

            // Then
            assertThat(options.strategy()).isEqualTo(GherkinGenerationService.GenerationStrategy.BOTH);
            assertThat(options.includeBackground()).isTrue();
            assertThat(options.generateOutlines()).isFalse();
            assertThat(options.maxScenariosPerContext()).isEqualTo(10);
        }

        @Test
        @DisplayName("應該使用 defaults() 建立預設選項")
        void shouldCreateDefaultOptions() {
            // When
            var options = GherkinGenerationService.GenerationOptions.defaults();

            // Then
            assertThat(options.strategy()).isEqualTo(GherkinGenerationService.GenerationStrategy.BOTH);
            assertThat(options.includeBackground()).isTrue();
            assertThat(options.generateOutlines()).isFalse();
            assertThat(options.maxScenariosPerContext()).isEqualTo(10);
        }

        @Test
        @DisplayName("應該使用 positiveOnly() 建立僅正向場景選項")
        void shouldCreatePositiveOnlyOptions() {
            // When
            var options = GherkinGenerationService.GenerationOptions.positiveOnly();

            // Then
            assertThat(options.strategy()).isEqualTo(GherkinGenerationService.GenerationStrategy.POSITIVE_ONLY);
            assertThat(options.includeBackground()).isTrue();
            assertThat(options.generateOutlines()).isFalse();
        }

        @Test
        @DisplayName("應該使用 auto() 建立自動判斷選項")
        void shouldCreateAutoOptions() {
            // When
            var options = GherkinGenerationService.GenerationOptions.auto();

            // Then
            assertThat(options.strategy()).isEqualTo(GherkinGenerationService.GenerationStrategy.AUTO);
            assertThat(options.includeBackground()).isTrue();
            assertThat(options.generateOutlines()).isTrue();
        }

        @Test
        @DisplayName("應該拋出異常 - maxScenariosPerContext 為 0")
        void shouldThrowException_WhenMaxScenariosIsZero() {
            // When & Then
            assertThatThrownBy(() -> new GherkinGenerationService.GenerationOptions(
                GherkinGenerationService.GenerationStrategy.BOTH,
                true,
                false,
                0
            )).isInstanceOf(IllegalArgumentException.class)
              .hasMessageContaining("must be positive");
        }

        @Test
        @DisplayName("應該拋出異常 - maxScenariosPerContext 為負數")
        void shouldThrowException_WhenMaxScenariosIsNegative() {
            // When & Then
            assertThatThrownBy(() -> new GherkinGenerationService.GenerationOptions(
                GherkinGenerationService.GenerationStrategy.BOTH,
                true,
                false,
                -1
            )).isInstanceOf(IllegalArgumentException.class)
              .hasMessageContaining("must be positive");
        }

        @Test
        @DisplayName("應該允許設定不同的 maxScenariosPerContext 值")
        void shouldAllowDifferentMaxScenarios() {
            // When
            var options1 = new GherkinGenerationService.GenerationOptions(
                GherkinGenerationService.GenerationStrategy.BOTH, true, false, 5
            );
            var options2 = new GherkinGenerationService.GenerationOptions(
                GherkinGenerationService.GenerationStrategy.BOTH, true, false, 20
            );

            // Then
            assertThat(options1.maxScenariosPerContext()).isEqualTo(5);
            assertThat(options2.maxScenariosPerContext()).isEqualTo(20);
        }
    }

    @Nested
    @DisplayName("介面方法簽名測試")
    class InterfaceMethodTests {

        @Test
        @DisplayName("應該定義所有必要的方法")
        void shouldDefineAllNecessaryMethods() {
            // When
            var methods = GherkinGenerationService.class.getDeclaredMethods();

            // Then
            assertThat(methods).isNotEmpty();
            
            // 驗證關鍵方法存在
            assertThat(methods)
                .extracting(java.lang.reflect.Method::getName)
                .contains(
                    "decomposeIntoContexts",
                    "generatePositiveScenario",
                    "generateNegativeScenarios",
                    "generateScenarios",
                    "generateFeature",
                    "validateStepsBestPractices",
                    "suggestGivenSteps",
                    "suggestWhenSteps",
                    "suggestThenSteps",
                    "shouldGenerateNegativeScenarios",
                    "identifyBoundaryConditions",
                    "extractEntitiesAndActions"
                );
        }

        @Test
        @DisplayName("decomposeIntoContexts 方法應該接受 String 參數")
        void decomposeIntoContexts_ShouldAcceptStringParameter() throws NoSuchMethodException {
            // When
            var method = GherkinGenerationService.class.getMethod("decomposeIntoContexts", String.class);

            // Then
            assertThat(method.getReturnType()).isEqualTo(List.class);
            assertThat(method.getParameterCount()).isEqualTo(1);
        }

        @Test
        @DisplayName("generatePositiveScenario 方法應該接受 ScenarioContext 參數")
        void generatePositiveScenario_ShouldAcceptScenarioContext() throws NoSuchMethodException {
            // When
            var method = GherkinGenerationService.class.getMethod(
                "generatePositiveScenario",
                GherkinGenerationService.ScenarioContext.class
            );

            // Then
            assertThat(method.getReturnType()).isEqualTo(Scenario.class);
        }

        @Test
        @DisplayName("generateFeature 方法應該接受正確的參數")
        void generateFeature_ShouldAcceptCorrectParameters() throws NoSuchMethodException {
            // When
            var method = GherkinGenerationService.class.getMethod(
                "generateFeature",
                String.class,
                String.class,
                String.class,
                GherkinGenerationService.GenerationOptions.class
            );

            // Then
            assertThat(method.getReturnType()).isEqualTo(GherkinFeature.class);
            assertThat(method.getParameterCount()).isEqualTo(4);
        }
    }

    @Nested
    @DisplayName("業務邏輯概念測試")
    class BusinessLogicConceptTests {

        @Test
        @DisplayName("ScenarioContext 應該能攜帶完整的業務上下文")
        void scenarioContext_ShouldCarryCompleteBusinessContext() {
            // Given
            var context = new GherkinGenerationService.ScenarioContext(
                "使用者支付功能",
                "餘額必須大於等於支付金額",
                Map.of(
                    "user", "premium_user",
                    "currency", "TWD",
                    "payment_method", "credit_card"
                )
            );

            // When & Then
            assertThat(context.description()).contains("支付");
            assertThat(context.businessRule()).contains("餘額");
            assertThat(context.context()).hasSize(3);
        }

        @Test
        @DisplayName("GenerationOptions 應該支援多種組合")
        void generationOptions_ShouldSupportVariousCombinations() {
            // When
            var option1 = new GherkinGenerationService.GenerationOptions(
                GherkinGenerationService.GenerationStrategy.POSITIVE_ONLY, false, false, 5
            );
            var option2 = new GherkinGenerationService.GenerationOptions(
                GherkinGenerationService.GenerationStrategy.NEGATIVE_ONLY, true, true, 15
            );

            // Then
            assertThat(option1.strategy()).isEqualTo(GherkinGenerationService.GenerationStrategy.POSITIVE_ONLY);
            assertThat(option1.includeBackground()).isFalse();
            assertThat(option2.generateOutlines()).isTrue();
        }
    }
}
