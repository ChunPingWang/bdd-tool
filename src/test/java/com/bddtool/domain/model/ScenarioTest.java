package com.bddtool.domain.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * Scenario 領域實體單元測試
 * 
 * 測試範圍：
 * - 建構子和 Builder
 * - 步驟管理
 * - Selected 狀態管理
 * - 場景類型（正向/反向）
 * - 驗證邏輯
 */
@DisplayName("Scenario 領域實體測試")
class ScenarioTest {

    private List<Step> givenSteps;
    private List<Step> whenSteps;
    private List<Step> thenSteps;

    @BeforeEach
    void setUp() {
        givenSteps = List.of(
            Step.given("使用者已登入"),
            Step.given("帳戶餘額為 1000 元")
        );
        
        whenSteps = List.of(
            Step.when("使用者點擊支付按鈕"),
            Step.when("輸入支付金額 500 元")
        );
        
        thenSteps = List.of(
            Step.then("支付成功"),
            Step.then("餘額變為 500 元")
        );
    }

    @Nested
    @DisplayName("建構子測試")
    class ConstructorTests {

        @Test
        @DisplayName("應該成功建立正向場景")
        void shouldCreatePositiveScenario() {
            // When
            Scenario scenario = new Scenario.Builder()
                .title("成功支付")
                .type(Scenario.ScenarioType.POSITIVE)
                .givenSteps(givenSteps)
                .whenSteps(whenSteps)
                .thenSteps(thenSteps)
                .build();

            // Then
            assertThat(scenario).isNotNull();
            assertThat(scenario.getTitle()).isEqualTo("成功支付");
            assertThat(scenario.getType()).isEqualTo(Scenario.ScenarioType.POSITIVE);
            assertThat(scenario.getGivenSteps()).hasSize(2);
            assertThat(scenario.getWhenSteps()).hasSize(2);
            assertThat(scenario.getThenSteps()).hasSize(2);
            assertThat(scenario.isSelected()).isFalse(); // 預設為 false
        }

        @Test
        @DisplayName("應該成功建立反向場景")
        void shouldCreateNegativeScenario() {
            // When
            Scenario scenario = new Scenario.Builder()
                .title("餘額不足支付失敗")
                .type(Scenario.ScenarioType.NEGATIVE)
                .givenSteps(List.of(Step.given("餘額為 0")))
                .whenSteps(whenSteps)
                .thenSteps(List.of(Step.then("顯示錯誤訊息")))
                .build();

            // Then
            assertThat(scenario.getType()).isEqualTo(Scenario.ScenarioType.NEGATIVE);
        }

        @Test
        @DisplayName("應該設定 selected 狀態")
        void shouldSetSelectedState() {
            // When
            Scenario scenario = new Scenario.Builder()
                .title("測試場景")
                .type(Scenario.ScenarioType.POSITIVE)
                .givenSteps(givenSteps)
                .whenSteps(whenSteps)
                .thenSteps(thenSteps)
                .selected(true)
                .build();

            // Then
            assertThat(scenario.isSelected()).isTrue();
        }

        @Test
        @DisplayName("應該拋出異常 - 缺少標題")
        void shouldThrowException_WhenTitleIsMissing() {
            // Given
            Scenario.Builder builder = new Scenario.Builder()
                .type(Scenario.ScenarioType.POSITIVE)
                .givenSteps(givenSteps)
                .whenSteps(whenSteps)
                .thenSteps(thenSteps);

            // When & Then
            assertThatThrownBy(builder::build)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Title");
        }
    }

    @Nested
    @DisplayName("步驟管理測試")
    class StepManagementTests {

        @Test
        @DisplayName("應該正確儲存所有步驟")
        void shouldStoreAllSteps() {
            // When
            Scenario scenario = new Scenario.Builder()
                .title("完整場景")
                .type(Scenario.ScenarioType.POSITIVE)
                .givenSteps(givenSteps)
                .whenSteps(whenSteps)
                .thenSteps(thenSteps)
                .build();

            // Then
            assertThat(scenario.getGivenSteps())
                .hasSize(2)
                .containsExactlyElementsOf(givenSteps);
            assertThat(scenario.getWhenSteps())
                .hasSize(2)
                .containsExactlyElementsOf(whenSteps);
            assertThat(scenario.getThenSteps())
                .hasSize(2)
                .containsExactlyElementsOf(thenSteps);
        }

        @Test
        @DisplayName("應該處理空步驟列表")
        void shouldHandleEmptyStepLists() {
            // When
            Scenario scenario = new Scenario.Builder()
                .title("最小場景")
                .type(Scenario.ScenarioType.POSITIVE)
                .givenSteps(List.of())
                .whenSteps(List.of())
                .thenSteps(List.of())
                .build();

            // Then
            assertThat(scenario.getGivenSteps()).isEmpty();
            assertThat(scenario.getWhenSteps()).isEmpty();
            assertThat(scenario.getThenSteps()).isEmpty();
        }

        @Test
        @DisplayName("應該處理 null 步驟列表")
        void shouldHandleNullStepLists() {
            // When
            Scenario scenario = new Scenario.Builder()
                .title("Null 步驟場景")
                .type(Scenario.ScenarioType.POSITIVE)
                .givenSteps(null)
                .whenSteps(null)
                .thenSteps(null)
                .build();

            // Then
            assertThat(scenario.getGivenSteps()).isEmpty();
            assertThat(scenario.getWhenSteps()).isEmpty();
            assertThat(scenario.getThenSteps()).isEmpty();
        }

        @Test
        @DisplayName("返回的步驟列表應該是不可變的")
        void returnedStepLists_ShouldBeImmutable() {
            // Given
            Scenario scenario = new Scenario.Builder()
                .title("測試場景")
                .type(Scenario.ScenarioType.POSITIVE)
                .givenSteps(new ArrayList<>(givenSteps))
                .whenSteps(new ArrayList<>(whenSteps))
                .thenSteps(new ArrayList<>(thenSteps))
                .build();

            // When & Then
            assertThatThrownBy(() -> scenario.getGivenSteps().add(
                Step.given("新步驟")
            )).isInstanceOf(UnsupportedOperationException.class);

            assertThatThrownBy(() -> scenario.getWhenSteps().clear())
                .isInstanceOf(UnsupportedOperationException.class);

            assertThatThrownBy(() -> scenario.getThenSteps().remove(0))
                .isInstanceOf(UnsupportedOperationException.class);
        }
    }

    @Nested
    @DisplayName("Selected 狀態管理測試")
    class SelectedStateTests {

        private Scenario scenario;

        @BeforeEach
        void setUp() {
            scenario = new Scenario.Builder()
                .title("測試場景")
                .type(Scenario.ScenarioType.POSITIVE)
                .givenSteps(givenSteps)
                .whenSteps(whenSteps)
                .thenSteps(thenSteps)
                .build();
        }

        @Test
        @DisplayName("應該正確切換 selected 狀態")
        void shouldToggleSelectedState() {
            // Initially false
            assertThat(scenario.isSelected()).isFalse();

            // Set to true
            scenario.select();
            assertThat(scenario.isSelected()).isTrue();

            // Set to false
            scenario.deselect();
            assertThat(scenario.isSelected()).isFalse();
        }

        @Test
        @DisplayName("預設 selected 應為 false")
        void defaultSelected_ShouldBeFalse() {
            // Then
            assertThat(scenario.isSelected()).isFalse();
        }
    }

    @Nested
    @DisplayName("驗證邏輯測試")
    class ValidationTests {

        @Test
        @DisplayName("應該驗證為有效 - 完整場景")
        void shouldBeValid_WithCompleteScenario() {
            // Given
            Scenario scenario = new Scenario.Builder()
                .title("完整場景")
                .type(Scenario.ScenarioType.POSITIVE)
                .givenSteps(givenSteps)
                .whenSteps(whenSteps)
                .thenSteps(thenSteps)
                .build();

            // When & Then
            assertThat(scenario.isValid()).isTrue();
        }

        @Test
        @DisplayName("應該驗證為有效 - 最少步驟")
        void shouldBeValid_WithMinimalSteps() {
            // Given
            Scenario scenario = new Scenario.Builder()
                .title("最小場景")
                .type(Scenario.ScenarioType.POSITIVE)
                .givenSteps(List.of(Step.given("前提")))
                .whenSteps(List.of(Step.when("操作")))
                .thenSteps(List.of(Step.then("結果")))
                .build();

            // When & Then
            assertThat(scenario.isValid()).isTrue();
        }

        @Test
        @DisplayName("應該驗證為無效 - 缺少所有步驟")
        void shouldBeInvalid_WithoutAnySteps() {
            // Given
            Scenario scenario = new Scenario.Builder()
                .title("無步驟場景")
                .type(Scenario.ScenarioType.POSITIVE)
                .build();

            // When & Then
            assertThat(scenario.isValid()).isFalse();
        }

        @Test
        @DisplayName("應該驗證為無效 - 只有 Given 步驟")
        void shouldBeInvalid_WithOnlyGivenSteps() {
            // Given
            Scenario scenario = new Scenario.Builder()
                .title("僅 Given")
                .type(Scenario.ScenarioType.POSITIVE)
                .givenSteps(givenSteps)
                .build();

            // When & Then
            assertThat(scenario.isValid()).isFalse();
        }

        @Test
        @DisplayName("應該驗證為無效 - 缺少 Then 步驟")
        void shouldBeInvalid_WithoutThenSteps() {
            // Given
            Scenario scenario = new Scenario.Builder()
                .title("無 Then")
                .type(Scenario.ScenarioType.POSITIVE)
                .givenSteps(givenSteps)
                .whenSteps(whenSteps)
                .build();

            // When & Then
            assertThat(scenario.isValid()).isFalse();
        }
    }

    @Nested
    @DisplayName("場景類型測試")
    class ScenarioTypeTests {

        @Test
        @DisplayName("正向場景應該包含成功路徑")
        void positiveScenario_ShouldRepresentHappyPath() {
            // Given
            Scenario scenario = new Scenario.Builder()
                .title("成功場景")
                .type(Scenario.ScenarioType.POSITIVE)
                .givenSteps(givenSteps)
                .whenSteps(whenSteps)
                .thenSteps(List.of(Step.then("操作成功")))
                .build();

            // Then
            assertThat(scenario.getType()).isEqualTo(Scenario.ScenarioType.POSITIVE);
            assertThat(scenario.getTitle()).contains("成功");
        }

        @Test
        @DisplayName("反向場景應該包含失敗路徑")
        void negativeScenario_ShouldRepresentFailurePath() {
            // Given
            Scenario scenario = new Scenario.Builder()
                .title("失敗場景")
                .type(Scenario.ScenarioType.NEGATIVE)
                .givenSteps(List.of(Step.given("無效條件")))
                .whenSteps(whenSteps)
                .thenSteps(List.of(Step.then("顯示錯誤")))
                .build();

            // Then
            assertThat(scenario.getType()).isEqualTo(Scenario.ScenarioType.NEGATIVE);
            assertThat(scenario.getTitle()).contains("失敗");
        }
    }

    @Nested
    @DisplayName("邊界條件測試")
    class BoundaryTests {

        @Test
        @DisplayName("應該處理非常長的標題")
        void shouldHandleVeryLongTitle() {
            // Given
            String longTitle = "測試".repeat(500);

            // When
            Scenario scenario = new Scenario.Builder()
                .title(longTitle)
                .type(Scenario.ScenarioType.POSITIVE)
                .givenSteps(givenSteps)
                .whenSteps(whenSteps)
                .thenSteps(thenSteps)
                .build();

            // Then
            assertThat(scenario.getTitle()).hasSize(1000);
        }

        @Test
        @DisplayName("應該處理大量步驟")
        void shouldHandleManySteps() {
            // Given
            List<Step> manyGivenSteps = new ArrayList<>();
            for (int i = 0; i < 50; i++) {
                manyGivenSteps.add(Step.given("條件 " + i));
            }

            // When
            Scenario scenario = new Scenario.Builder()
                .title("大量步驟")
                .type(Scenario.ScenarioType.POSITIVE)
                .givenSteps(manyGivenSteps)
                .whenSteps(whenSteps)
                .thenSteps(thenSteps)
                .build();

            // Then
            assertThat(scenario.getGivenSteps()).hasSize(50);
        }

        @Test
        @DisplayName("應該處理特殊字元在標題中")
        void shouldHandleSpecialCharactersInTitle() {
            // Given
            String specialTitle = "測試!@#$%^&*()_+-=[]{}|;':\",./<>?";

            // When
            Scenario scenario = new Scenario.Builder()
                .title(specialTitle)
                .type(Scenario.ScenarioType.POSITIVE)
                .givenSteps(givenSteps)
                .whenSteps(whenSteps)
                .thenSteps(thenSteps)
                .build();

            // Then
            assertThat(scenario.getTitle()).isEqualTo(specialTitle);
        }
    }
}
