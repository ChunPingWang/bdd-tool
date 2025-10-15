package com.bddtool.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

/**
 * ScenarioOutline 領域實體測試
 */
@DisplayName("ScenarioOutline 測試")
class ScenarioOutlineTest {

    @Nested
    @DisplayName("ScenarioOutline 創建測試")
    class CreationTests {

        @Test
        @DisplayName("應該能夠創建包含 Examples 的 ScenarioOutline")
        void shouldCreateScenarioOutlineWithExamples() {
            // Given
            var examples = ScenarioOutline.Examples.builder()
                    .addHeader("username")
                    .addHeader("password")
                    .addRow("alice", "pass123")
                    .addRow("bob", "pass456")
                    .build();

            // When
            ScenarioOutline outline = ScenarioOutline.builder()
                    .title("登入測試")
                    .type(Scenario.ScenarioType.POSITIVE)
                    .addGivenStep(Step.given("使用者在登入頁面"))
                    .addWhenStep(Step.when("輸入用戶名 <username> 和密碼 <password>"))
                    .addThenStep(Step.then("登入成功"))
                    .examples(examples)
                    .build();

            // Then
            assertThat(outline).isNotNull();
            assertThat(outline.getTitle()).isEqualTo("登入測試");
            assertThat(outline.getExamples()).isNotNull();
            assertThat(outline.getExamples().size()).isEqualTo(2);
            assertThat(outline.isValid()).isTrue();
        }

        @Test
        @DisplayName("沒有 Examples 的 ScenarioOutline 應該無效")
        void scenarioOutline_WithoutExamples_ShouldBeInvalid() {
            // When & Then
            assertThatThrownBy(() ->
                    ScenarioOutline.builder()
                            .title("登入測試")
                            .addWhenStep(Step.when("輸入用戶名"))
                            .addThenStep(Step.then("登入成功"))
                            .build()
            ).isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("Examples is required");
        }
    }

    @Nested
    @DisplayName("Examples 創建測試")
    class ExamplesCreationTests {

        @Test
        @DisplayName("應該能夠使用 Builder 創建 Examples")
        void shouldCreateExamplesWithBuilder() {
            // Given & When
            var examples = ScenarioOutline.Examples.builder()
                    .addHeader("name")
                    .addHeader("age")
                    .addRow("Alice", "30")
                    .addRow("Bob", "25")
                    .build();

            // Then
            assertThat(examples).isNotNull();
            assertThat(examples.getHeaders()).containsExactly("name", "age");
            assertThat(examples.size()).isEqualTo(2);
            assertThat(examples.isEmpty()).isFalse();
        }

        @Test
        @DisplayName("應該能夠使用 of() 方法創建 Examples")
        void shouldCreateExamplesWithOfMethod() {
            // Given
            List<String> headers = List.of("name", "value");
            List<Map<String, String>> rows = List.of(
                    Map.of("name", "Alice", "value", "100"),
                    Map.of("name", "Bob", "value", "200")
            );

            // When
            var examples = ScenarioOutline.Examples.of(headers, rows);

            // Then
            assertThat(examples).isNotNull();
            assertThat(examples.getHeaders()).containsExactly("name", "value");
            assertThat(examples.size()).isEqualTo(2);
        }

        @Test
        @DisplayName("應該能夠創建空的 Examples")
        void shouldCreateEmptyExamples() {
            // When
            var examples = ScenarioOutline.Examples.empty();

            // Then
            assertThat(examples).isNotNull();
            assertThat(examples.isEmpty()).isTrue();
            assertThat(examples.size()).isEqualTo(0);
        }

        @Test
        @DisplayName("空的 Examples 應該無效")
        void emptyExamples_ShouldBeInvalid() {
            // Given
            var examples = ScenarioOutline.Examples.empty();

            // When & Then
            assertThat(examples.isValid()).isFalse();
        }

        @Test
        @DisplayName("Examples 應該拒絕不在表頭中的鍵")
        void examples_ShouldRejectKeysNotInHeaders() {
            // Given
            List<String> headers = List.of("name");
            List<Map<String, String>> rows = List.of(
                    Map.of("name", "Alice", "invalid", "value")
            );

            // When & Then
            assertThatThrownBy(() -> ScenarioOutline.Examples.of(headers, rows))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("not in headers");
        }
    }

    @Nested
    @DisplayName("Examples 驗證測試")
    class ExamplesValidationTests {

        @Test
        @DisplayName("有效的 Examples 應該通過驗證")
        void validExamples_ShouldPassValidation() {
            // Given
            var examples = ScenarioOutline.Examples.builder()
                    .addHeader("name")
                    .addRow("Alice")
                    .build();

            // When & Then
            assertThat(examples.isValid()).isTrue();
        }

        @Test
        @DisplayName("Examples 應該要求至少一個表頭")
        void examples_ShouldRequireAtLeastOneHeader() {
            // When & Then
            assertThatThrownBy(() ->
                    ScenarioOutline.Examples.of(List.of(), List.of())
            ).isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Headers cannot be empty");
        }
    }

    @Nested
    @DisplayName("ScenarioOutline 驗證測試")
    class ScenarioOutlineValidationTests {

        @Test
        @DisplayName("完整的 ScenarioOutline 應該有效")
        void completeScenarioOutline_ShouldBeValid() {
            // Given
            var examples = ScenarioOutline.Examples.builder()
                    .addHeader("value")
                    .addRow("100")
                    .build();

            ScenarioOutline outline = ScenarioOutline.builder()
                    .title("金額測試")
                    .addWhenStep(Step.when("輸入金額 <value>"))
                    .addThenStep(Step.then("金額有效"))
                    .examples(examples)
                    .build();

            // When & Then
            assertThat(outline.isValid()).isTrue();
        }

        @Test
        @DisplayName("沒有 When 步驟的 ScenarioOutline 應該無效")
        void scenarioOutlineWithoutWhenSteps_ShouldBeInvalid() {
            // Given
            var examples = ScenarioOutline.Examples.builder()
                    .addHeader("value")
                    .addRow("100")
                    .build();

            ScenarioOutline outline = ScenarioOutline.builder()
                    .title("測試")
                    .addThenStep(Step.then("結果"))
                    .examples(examples)
                    .build();

            // When & Then
            assertThat(outline.isValid()).isFalse();
        }

        @Test
        @DisplayName("沒有 Then 步驟的 ScenarioOutline 應該無效")
        void scenarioOutlineWithoutThenSteps_ShouldBeInvalid() {
            // Given
            var examples = ScenarioOutline.Examples.builder()
                    .addHeader("value")
                    .addRow("100")
                    .build();

            ScenarioOutline outline = ScenarioOutline.builder()
                    .title("測試")
                    .addWhenStep(Step.when("操作"))
                    .examples(examples)
                    .build();

            // When & Then
            assertThat(outline.isValid()).isFalse();
        }
    }

    @Nested
    @DisplayName("Examples Builder 測試")
    class ExamplesBuilderTests {

        @Test
        @DisplayName("Builder 應該能夠添加多行資料")
        void builder_ShouldAddMultipleRows() {
            // Given & When
            var examples = ScenarioOutline.Examples.builder()
                    .addHeader("name")
                    .addHeader("age")
                    .addRow("Alice", "30")
                    .addRow("Bob", "25")
                    .addRow("Charlie", "35")
                    .build();

            // Then
            assertThat(examples.size()).isEqualTo(3);
            assertThat(examples.getRows()).hasSize(3);
        }

        @Test
        @DisplayName("Builder 應該拒絕值數量與表頭不匹配的資料行")
        void builder_ShouldRejectRowWithMismatchedValueCount() {
            // Given
            var builder = ScenarioOutline.Examples.builder()
                    .addHeader("name")
                    .addHeader("age");

            // When & Then
            assertThatThrownBy(() -> builder.addRow("Alice"))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("does not match number of headers");
        }

        @Test
        @DisplayName("Builder 應該能夠添加 Map 形式的資料行")
        void builder_ShouldAddRowAsMap() {
            // Given & When
            var examples = ScenarioOutline.Examples.builder()
                    .addHeader("name")
                    .addHeader("age")
                    .addRow(Map.of("name", "Alice", "age", "30"))
                    .build();

            // Then
            assertThat(examples.size()).isEqualTo(1);
            assertThat(examples.getRows().get(0)).containsEntry("name", "Alice");
            assertThat(examples.getRows().get(0)).containsEntry("age", "30");
        }
    }

    @Nested
    @DisplayName("Examples 相等性測試")
    class ExamplesEqualityTests {

        @Test
        @DisplayName("相同表頭和資料的 Examples 應該相等")
        void examples_WithSameData_ShouldBeEqual() {
            // Given
            var examples1 = ScenarioOutline.Examples.builder()
                    .addHeader("name")
                    .addRow("Alice")
                    .build();

            var examples2 = ScenarioOutline.Examples.builder()
                    .addHeader("name")
                    .addRow("Alice")
                    .build();

            // When & Then
            assertThat(examples1).isEqualTo(examples2);
            assertThat(examples1.hashCode()).isEqualTo(examples2.hashCode());
        }

        @Test
        @DisplayName("不同資料的 Examples 不應該相等")
        void examples_WithDifferentData_ShouldNotBeEqual() {
            // Given
            var examples1 = ScenarioOutline.Examples.builder()
                    .addHeader("name")
                    .addRow("Alice")
                    .build();

            var examples2 = ScenarioOutline.Examples.builder()
                    .addHeader("name")
                    .addRow("Bob")
                    .build();

            // When & Then
            assertThat(examples1).isNotEqualTo(examples2);
        }
    }

    @Nested
    @DisplayName("ScenarioOutline 與 Scenario 的關係測試")
    class InheritanceTests {

        @Test
        @DisplayName("ScenarioOutline 應該繼承 Scenario 的所有功能")
        void scenarioOutline_ShouldInheritScenarioFunctionality() {
            // Given
            var examples = ScenarioOutline.Examples.builder()
                    .addHeader("value")
                    .addRow("100")
                    .build();

            ScenarioOutline outline = ScenarioOutline.builder()
                    .title("測試")
                    .type(Scenario.ScenarioType.POSITIVE)
                    .addGivenStep(Step.given("前提"))
                    .addWhenStep(Step.when("操作"))
                    .addThenStep(Step.then("結果"))
                    .examples(examples)
                    .build();

            // When & Then
            assertThat(outline.getTitle()).isEqualTo("測試");
            assertThat(outline.getType()).isEqualTo(Scenario.ScenarioType.POSITIVE);
            assertThat(outline.getGivenSteps()).hasSize(1);
            assertThat(outline.getWhenSteps()).hasSize(1);
            assertThat(outline.getThenSteps()).hasSize(1);
        }

        @Test
        @DisplayName("ScenarioOutline 應該能夠使用 select/deselect 方法")
        void scenarioOutline_ShouldSupportSelectionMethods() {
            // Given
            var examples = ScenarioOutline.Examples.builder()
                    .addHeader("value")
                    .addRow("100")
                    .build();

            ScenarioOutline outline = ScenarioOutline.builder()
                    .title("測試")
                    .addWhenStep(Step.when("操作"))
                    .addThenStep(Step.then("結果"))
                    .examples(examples)
                    .build();

            // When
            outline.select();

            // Then
            assertThat(outline.isSelected()).isTrue();

            // When
            outline.deselect();

            // Then
            assertThat(outline.isSelected()).isFalse();
        }
    }
}
