package com.bddtool.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * Step 值物件測試
 */
@DisplayName("Step 值物件測試")
class StepTest {

    @Nested
    @DisplayName("Step 工廠方法測試")
    class FactoryMethodTests {

        @Test
        @DisplayName("given() 應該創建 GIVEN 類型步驟")
        void given_ShouldCreateGivenTypeStep() {
            // When
            Step step = Step.given("使用者已登入");

            // Then
            assertThat(step).isNotNull();
            assertThat(step.getType()).isEqualTo(Step.StepType.GIVEN);
            assertThat(step.getDescription()).isEqualTo("使用者已登入");
        }

        @Test
        @DisplayName("when() 應該創建 WHEN 類型步驟")
        void when_ShouldCreateWhenTypeStep() {
            // When
            Step step = Step.when("使用者點擊按鈕");

            // Then
            assertThat(step).isNotNull();
            assertThat(step.getType()).isEqualTo(Step.StepType.WHEN);
            assertThat(step.getDescription()).isEqualTo("使用者點擊按鈕");
        }

        @Test
        @DisplayName("then() 應該創建 THEN 類型步驟")
        void then_ShouldCreateThenTypeStep() {
            // When
            Step step = Step.then("系統顯示成功訊息");

            // Then
            assertThat(step).isNotNull();
            assertThat(step.getType()).isEqualTo(Step.StepType.THEN);
            assertThat(step.getDescription()).isEqualTo("系統顯示成功訊息");
        }

        @Test
        @DisplayName("and() 應該創建 AND 類型步驟")
        void and_ShouldCreateAndTypeStep() {
            // When
            Step step = Step.and("並且餘額足夠");

            // Then
            assertThat(step).isNotNull();
            assertThat(step.getType()).isEqualTo(Step.StepType.AND);
            assertThat(step.getDescription()).isEqualTo("並且餘額足夠");
        }

        @Test
        @DisplayName("but() 應該創建 BUT 類型步驟")
        void but_ShouldCreateButTypeStep() {
            // When
            Step step = Step.but("但是系統未啟動");

            // Then
            assertThat(step).isNotNull();
            assertThat(step.getType()).isEqualTo(Step.StepType.BUT);
            assertThat(step.getDescription()).isEqualTo("但是系統未啟動");
        }

        @Test
        @DisplayName("of() 應該創建指定類型的步驟")
        void of_ShouldCreateStepWithSpecifiedType() {
            // When
            Step givenStep = Step.of(Step.StepType.GIVEN, "前提");
            Step whenStep = Step.of(Step.StepType.WHEN, "操作");
            Step thenStep = Step.of(Step.StepType.THEN, "結果");

            // Then
            assertThat(givenStep.getType()).isEqualTo(Step.StepType.GIVEN);
            assertThat(whenStep.getType()).isEqualTo(Step.StepType.WHEN);
            assertThat(thenStep.getType()).isEqualTo(Step.StepType.THEN);
        }
    }

    @Nested
    @DisplayName("Step 驗證測試")
    class ValidationTests {

        @Test
        @DisplayName("description 為 null 應該拋出 NullPointerException")
        void description_Null_ShouldThrowNullPointerException() {
            // When & Then
            assertThatThrownBy(() -> Step.given(null))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("description cannot be null");
        }

        @Test
        @DisplayName("description 為空字串應該拋出 IllegalArgumentException")
        void description_Blank_ShouldThrowIllegalArgumentException() {
            // When & Then
            assertThatThrownBy(() -> Step.given(""))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("description cannot be blank");
        }

        @Test
        @DisplayName("description 為空白字元應該拋出 IllegalArgumentException")
        void description_WhitespaceOnly_ShouldThrowIllegalArgumentException() {
            // When & Then
            assertThatThrownBy(() -> Step.given("   "))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("description cannot be blank");
        }

        @Test
        @DisplayName("isValid() 應該對有效步驟返回 true")
        void isValid_WithValidStep_ShouldReturnTrue() {
            // Given
            Step step = Step.given("有效描述");

            // When & Then
            assertThat(step.isValid()).isTrue();
        }
    }

    @Nested
    @DisplayName("Step 相等性測試")
    class EqualityTests {

        @Test
        @DisplayName("相同類型和描述的步驟應該相等")
        void steps_WithSameTypeAndDescription_ShouldBeEqual() {
            // Given
            Step step1 = Step.given("使用者已登入");
            Step step2 = Step.given("使用者已登入");

            // When & Then
            assertThat(step1).isEqualTo(step2);
            assertThat(step1.hashCode()).isEqualTo(step2.hashCode());
        }

        @Test
        @DisplayName("不同類型的步驟不應該相等")
        void steps_WithDifferentTypes_ShouldNotBeEqual() {
            // Given
            Step step1 = Step.given("使用者已登入");
            Step step2 = Step.when("使用者已登入");

            // When & Then
            assertThat(step1).isNotEqualTo(step2);
        }

        @Test
        @DisplayName("不同描述的步驟不應該相等")
        void steps_WithDifferentDescriptions_ShouldNotBeEqual() {
            // Given
            Step step1 = Step.given("使用者已登入");
            Step step2 = Step.given("使用者未登入");

            // When & Then
            assertThat(step1).isNotEqualTo(step2);
        }

        @Test
        @DisplayName("步驟應該與 null 不相等")
        void step_ShouldNotEqualNull() {
            // Given
            Step step = Step.given("測試");

            // When & Then
            assertThat(step).isNotEqualTo(null);
        }

        @Test
        @DisplayName("步驟應該與其他類型物件不相等")
        void step_ShouldNotEqualDifferentType() {
            // Given
            Step step = Step.given("測試");
            String other = "測試";

            // When & Then
            assertThat(step).isNotEqualTo(other);
        }
    }

    @Nested
    @DisplayName("Step 方法測試")
    class MethodTests {

        @Test
        @DisplayName("getFullText() 應該返回包含關鍵字的完整文本")
        void getFullText_ShouldReturnTextWithKeyword() {
            // Given
            Step givenStep = Step.given("前提條件");
            Step whenStep = Step.when("執行操作");
            Step thenStep = Step.then("預期結果");

            // When & Then
            assertThat(givenStep.getFullText()).isEqualTo("Given 前提條件");
            assertThat(whenStep.getFullText()).isEqualTo("When 執行操作");
            assertThat(thenStep.getFullText()).isEqualTo("Then 預期結果");
        }

        @Test
        @DisplayName("toString() 應該返回 getFullText() 的結果")
        void toString_ShouldReturnFullText() {
            // Given
            Step step = Step.given("測試描述");

            // When & Then
            assertThat(step.toString()).isEqualTo(step.getFullText());
            assertThat(step.toString()).isEqualTo("Given 測試描述");
        }
    }

    @Nested
    @DisplayName("StepType 枚舉測試")
    class StepTypeTests {

        @Test
        @DisplayName("isPrimary() 應該對 Given/When/Then 返回 true")
        void isPrimary_ForGivenWhenThen_ShouldReturnTrue() {
            // When & Then
            assertThat(Step.StepType.GIVEN.isPrimary()).isTrue();
            assertThat(Step.StepType.WHEN.isPrimary()).isTrue();
            assertThat(Step.StepType.THEN.isPrimary()).isTrue();
        }

        @Test
        @DisplayName("isPrimary() 應該對 And/But 返回 false")
        void isPrimary_ForAndBut_ShouldReturnFalse() {
            // When & Then
            assertThat(Step.StepType.AND.isPrimary()).isFalse();
            assertThat(Step.StepType.BUT.isPrimary()).isFalse();
        }

        @Test
        @DisplayName("isConnector() 應該對 And/But 返回 true")
        void isConnector_ForAndBut_ShouldReturnTrue() {
            // When & Then
            assertThat(Step.StepType.AND.isConnector()).isTrue();
            assertThat(Step.StepType.BUT.isConnector()).isTrue();
        }

        @Test
        @DisplayName("isConnector() 應該對 Given/When/Then 返回 false")
        void isConnector_ForGivenWhenThen_ShouldReturnFalse() {
            // When & Then
            assertThat(Step.StepType.GIVEN.isConnector()).isFalse();
            assertThat(Step.StepType.WHEN.isConnector()).isFalse();
            assertThat(Step.StepType.THEN.isConnector()).isFalse();
        }

        @Test
        @DisplayName("getKeyword() 應該返回正確的關鍵字")
        void getKeyword_ShouldReturnCorrectKeyword() {
            // When & Then
            assertThat(Step.StepType.GIVEN.getKeyword()).isEqualTo("Given");
            assertThat(Step.StepType.WHEN.getKeyword()).isEqualTo("When");
            assertThat(Step.StepType.THEN.getKeyword()).isEqualTo("Then");
            assertThat(Step.StepType.AND.getKeyword()).isEqualTo("And");
            assertThat(Step.StepType.BUT.getKeyword()).isEqualTo("But");
        }
    }

    @Nested
    @DisplayName("Background 集成測試")
    class BackgroundIntegrationTests {

        @Test
        @DisplayName("Background 應該能夠包含 Given 步驟")
        void background_ShouldAcceptGivenSteps() {
            // Given
            Step step1 = Step.given("系統已啟動");
            Step step2 = Step.and("資料庫已連接");

            // When
            Background background = Background.of(java.util.List.of(step1, step2));

            // Then
            assertThat(background.getGivenSteps()).hasSize(2);
            assertThat(background.getGivenSteps()).contains(step1, step2);
        }

        @Test
        @DisplayName("Background 應該拒絕非 Given 類型的步驟")
        void background_ShouldRejectNonGivenSteps() {
            // Given
            Step whenStep = Step.when("執行操作");

            // When & Then
            assertThatThrownBy(() -> Background.of(java.util.List.of(whenStep)))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Background can only contain Given, And, or But steps");
        }
    }

    @Nested
    @DisplayName("Scenario 集成測試")
    class ScenarioIntegrationTests {

        @Test
        @DisplayName("Scenario 應該能夠添加各種類型的步驟")
        void scenario_ShouldAcceptAllStepTypes() {
            // Given
            Scenario scenario = Scenario.builder()
                    .title("支付功能測試")
                    .build();

            Step givenStep = Step.given("使用者已登入");
            Step whenStep = Step.when("點擊支付按鈕");
            Step thenStep = Step.then("支付成功");

            // When
            scenario.addGivenStep(givenStep);
            scenario.addWhenStep(whenStep);
            scenario.addThenStep(thenStep);

            // Then
            assertThat(scenario.getGivenSteps()).contains(givenStep);
            assertThat(scenario.getWhenSteps()).contains(whenStep);
            assertThat(scenario.getThenSteps()).contains(thenStep);
        }

        @Test
        @DisplayName("Scenario 應該拒絕錯誤類型的步驟")
        void scenario_ShouldRejectWrongStepTypes() {
            // Given
            Scenario scenario = Scenario.builder()
                    .title("測試場景")
                    .build();

            Step whenStep = Step.when("操作");

            // When & Then
            assertThatThrownBy(() -> scenario.addGivenStep(whenStep))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Step type must be GIVEN");
        }

        @Test
        @DisplayName("getAllSteps() 應該按 Given-When-Then 順序返回")
        void getAllSteps_ShouldReturnInGivenWhenThenOrder() {
            // Given
            Step givenStep = Step.given("前提");
            Step whenStep = Step.when("操作");
            Step thenStep = Step.then("結果");

            Scenario scenario = Scenario.builder()
                    .title("測試場景")
                    .addGivenStep(givenStep)
                    .addWhenStep(whenStep)
                    .addThenStep(thenStep)
                    .build();

            // When
            var allSteps = scenario.getAllSteps();

            // Then
            assertThat(allSteps).hasSize(3);
            assertThat(allSteps.get(0)).isEqualTo(givenStep);
            assertThat(allSteps.get(1)).isEqualTo(whenStep);
            assertThat(allSteps.get(2)).isEqualTo(thenStep);
        }
    }
}
