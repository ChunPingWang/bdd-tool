package com.bddtool.domain.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * GherkinFeature 領域實體單元測試
 * 
 * 測試範圍：
 * - 建構子和 Builder
 * - Scenario 管理（新增、移除、更新）
 * - 驗證邏輯（isValid）
 * - 不變性約束
 * - 邊界條件
 */
@DisplayName("GherkinFeature 領域實體測試")
class GherkinFeatureTest {

    private GherkinFeature.Builder featureBuilder;
    private Scenario validScenario;

    @BeforeEach
    void setUp() {
        // 準備測試資料
        List<Step> steps = List.of(
            Step.given("使用者已登入"),
            Step.when("使用者點擊支付按鈕"),
            Step.then("系統顯示支付頁面")
        );
        
        validScenario = new Scenario.Builder()
            .title("成功支付")
            .type(Scenario.ScenarioType.POSITIVE)
            .givenSteps(steps.subList(0, 1))
            .whenSteps(steps.subList(1, 2))
            .thenSteps(steps.subList(2, 3))
            .selected(true)
            .build();

        featureBuilder = new GherkinFeature.Builder()
            .title("支付功能")
            .description("完整的支付流程測試");
    }

    @Nested
    @DisplayName("建構子測試")
    class ConstructorTests {

        @Test
        @DisplayName("應該成功建立 Feature - 最少必填欄位")
        void shouldCreateFeature_WithMinimalFields() {
            // When
            GherkinFeature feature = featureBuilder.build();

            // Then
            assertThat(feature).isNotNull();
            assertThat(feature.getTitle()).isEqualTo("支付功能");
            assertThat(feature.getDescription()).isEqualTo("完整的支付流程測試");
            assertThat(feature.getScenarios()).isEmpty();
            assertThat(feature.getBackground()).isNull();
            assertThat(feature.getCreatedAt()).isNotNull();
            assertThat(feature.getUpdatedAt()).isNotNull();
        }

        @Test
        @DisplayName("應該成功建立 Feature - 完整欄位")
        void shouldCreateFeature_WithAllFields() {
            // Given
            Background background = Background.of(
                List.of(Step.given("系統已啟動"))
            );

            // When
            GherkinFeature feature = featureBuilder
                .background(background)
                .addScenario(validScenario)
                .build();

            // Then
            assertThat(feature.getBackground()).isEqualTo(background);
            assertThat(feature.getScenarios()).hasSize(1);
            assertThat(feature.getScenarios()).contains(validScenario);
        }

        @Test
        @DisplayName("應該拋出異常 - 缺少標題")
        void shouldThrowException_WhenTitleIsMissing() {
            // Given
            GherkinFeature.Builder invalidBuilder = new GherkinFeature.Builder()
                .description("描述");

            // When & Then
            assertThatThrownBy(invalidBuilder::build)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Title");
        }

        @Test
        @DisplayName("應該拋出異常 - 標題為空白")
        void shouldThrowException_WhenTitleIsBlank() {
            // Given
            GherkinFeature.Builder invalidBuilder = new GherkinFeature.Builder()
                .title("   ")
                .description("描述");

            // When & Then
            assertThatThrownBy(invalidBuilder::build)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Title");
        }

        @Test
        @DisplayName("應該自動設定時間戳")
        void shouldSetTimestamps_Automatically() {
            // Given
            LocalDateTime before = LocalDateTime.now().minusSeconds(1);

            // When
            GherkinFeature feature = featureBuilder.build();
            LocalDateTime after = LocalDateTime.now().plusSeconds(1);

            // Then
            assertThat(feature.getCreatedAt()).isBetween(before, after);
            assertThat(feature.getUpdatedAt()).isBetween(before, after);
            // 時間戳應該非常接近（容許毫秒級差異）
            assertThat(feature.getCreatedAt())
                .isCloseTo(feature.getUpdatedAt(), within(1, ChronoUnit.MILLIS));
        }
    }

    @Nested
    @DisplayName("Scenario 管理測試")
    class ScenarioManagementTests {

        private GherkinFeature feature;

        @BeforeEach
        void setUp() {
            feature = featureBuilder.build();
        }

        @Test
        @DisplayName("應該成功新增 Scenario")
        void shouldAddScenario() {
            // When
            feature.addScenario(validScenario);

            // Then
            assertThat(feature.getScenarios()).hasSize(1);
            assertThat(feature.getScenarios()).contains(validScenario);
        }

        @Test
        @DisplayName("應該成功新增多個 Scenarios")
        void shouldAddMultipleScenarios() {
            // Given
            Scenario scenario2 = new Scenario.Builder()
                .title("失敗支付")
                .type(Scenario.ScenarioType.NEGATIVE)
                .givenSteps(List.of(Step.given("餘額不足")))
                .whenSteps(List.of(Step.when("點擊支付")))
                .thenSteps(List.of(Step.then("顯示錯誤訊息")))
                .build();

            // When
            feature.addScenario(validScenario);
            feature.addScenario(scenario2);

            // Then
            assertThat(feature.getScenarios()).hasSize(2);
            assertThat(feature.getScenarios()).containsExactly(validScenario, scenario2);
        }

        @Test
        @DisplayName("應該拋出異常 - 新增 null Scenario")
        void shouldThrowException_WhenAddingNullScenario() {
            // When & Then
            assertThatThrownBy(() -> feature.addScenario(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Scenario cannot be null");
        }

        @Test
        @DisplayName("應該成功移除 Scenario")
        void shouldRemoveScenario() {
            // Given
            feature.addScenario(validScenario);
            assertThat(feature.getScenarios()).hasSize(1);

            // When
            boolean removed = feature.removeScenario(validScenario);

            // Then
            assertThat(removed).isTrue();
            assertThat(feature.getScenarios()).isEmpty();
        }

        @Test
        @DisplayName("應該返回 false - 移除不存在的 Scenario")
        void shouldReturnFalse_WhenRemovingNonExistentScenario() {
            // When
            boolean removed = feature.removeScenario(validScenario);

            // Then
            assertThat(removed).isFalse();
        }

        @Test
        @DisplayName("應該更新時間戳 - 當新增 Scenario")
        void shouldUpdateTimestamp_WhenAddingScenario() {
            // Given
            LocalDateTime originalUpdatedAt = feature.getUpdatedAt();
            
            try {
                Thread.sleep(10); // 確保時間差異
            } catch (InterruptedException e) {
                // Ignore
            }

            // When
            feature.addScenario(validScenario);

            // Then
            assertThat(feature.getUpdatedAt()).isAfter(originalUpdatedAt);
        }
    }

    @Nested
    @DisplayName("驗證邏輯測試")
    class ValidationTests {

        @Test
        @DisplayName("應該驗證為有效 - 有標題和至少一個 Scenario")
        void shouldBeValid_WithTitleAndScenario() {
            // Given
            GherkinFeature feature = featureBuilder
                .addScenario(validScenario)
                .build();

            // When & Then
            assertThat(feature.isValid()).isTrue();
        }

        @Test
        @DisplayName("應該驗證為無效 - 沒有 Scenarios")
        void shouldBeInvalid_WithoutScenarios() {
            // Given
            GherkinFeature feature = featureBuilder.build();

            // When & Then
            assertThat(feature.isValid()).isFalse();
        }

        @Test
        @DisplayName("應該驗證為無效 - Scenarios 為空列表")
        void shouldBeInvalid_WithEmptyScenarioList() {
            // Given
            GherkinFeature feature = featureBuilder
                .scenarios(new ArrayList<>())
                .build();

            // When & Then
            assertThat(feature.isValid()).isFalse();
        }

        @Test
        @DisplayName("應該驗證為無效 - 包含無效的 Scenario")
        void shouldBeInvalid_WithInvalidScenario() {
            // Given
            Scenario invalidScenario = new Scenario.Builder()
                .title("無效場景")
                .type(Scenario.ScenarioType.POSITIVE)
                // 缺少步驟
                .build();

            GherkinFeature feature = featureBuilder
                .addScenario(invalidScenario)
                .build();

            // When & Then
            assertThat(feature.isValid()).isFalse();
        }
    }

    @Nested
    @DisplayName("不變性約束測試")
    class ImmutabilityTests {

        @Test
        @DisplayName("應該返回不可變的 Scenario 列表")
        void shouldReturnImmutableScenarioList() {
            // Given
            GherkinFeature feature = featureBuilder
                .addScenario(validScenario)
                .build();

            // When
            List<Scenario> scenarios = feature.getScenarios();

            // Then
            assertThatThrownBy(() -> scenarios.add(validScenario))
                .isInstanceOf(UnsupportedOperationException.class);
        }

        @Test
        @DisplayName("修改返回的列表不應影響 Feature")
        void modifyingReturnedList_ShouldNotAffectFeature() {
            // Given
            GherkinFeature feature = featureBuilder
                .addScenario(validScenario)
                .build();

            // When
            try {
                List<Scenario> scenarios = feature.getScenarios();
                // 嘗試修改（應該失敗）
                scenarios.clear();
            } catch (UnsupportedOperationException e) {
                // Expected
            }

            // Then
            assertThat(feature.getScenarios()).hasSize(1);
        }
    }

    @Nested
    @DisplayName("邊界條件測試")
    class BoundaryTests {

        @Test
        @DisplayName("應該處理 null 描述")
        void shouldHandleNullDescription() {
            // When
            GherkinFeature feature = new GherkinFeature.Builder()
                .title("測試 Feature")
                .description(null)
                .addScenario(validScenario)
                .build();

            // Then
            assertThat(feature.getDescription()).isNull();
            assertThat(feature.isValid()).isTrue();
        }

        @Test
        @DisplayName("應該處理空白描述")
        void shouldHandleBlankDescription() {
            // When
            GherkinFeature feature = new GherkinFeature.Builder()
                .title("測試 Feature")
                .description("   ")
                .addScenario(validScenario)
                .build();

            // Then
            assertThat(feature.getDescription()).isEqualTo("   ");
        }

        @Test
        @DisplayName("應該處理非常長的標題")
        void shouldHandleVeryLongTitle() {
            // Given
            String longTitle = "這".repeat(1000);

            // When
            GherkinFeature feature = new GherkinFeature.Builder()
                .title(longTitle)
                .addScenario(validScenario)
                .build();

            // Then
            assertThat(feature.getTitle()).hasSize(1000);
        }

        @Test
        @DisplayName("應該處理大量 Scenarios")
        void shouldHandleManyScenarios() {
            // Given
            GherkinFeature.Builder builder = new GherkinFeature.Builder()
                .title("測試 Feature");

            // When
            for (int i = 0; i < 100; i++) {
                Scenario scenario = new Scenario.Builder()
                    .title("場景 " + i)
                    .type(Scenario.ScenarioType.POSITIVE)
                    .givenSteps(List.of(Step.given("條件 " + i)))
                    .whenSteps(List.of(Step.when("操作 " + i)))
                    .thenSteps(List.of(Step.then("結果 " + i)))
                    .build();
                builder.addScenario(scenario);
            }

            GherkinFeature feature = builder.build();

            // Then
            assertThat(feature.getScenarios()).hasSize(100);
            assertThat(feature.isValid()).isTrue();
        }
    }
}
