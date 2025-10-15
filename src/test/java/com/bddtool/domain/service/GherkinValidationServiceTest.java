package com.bddtool.domain.service;

import com.bddtool.domain.model.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * GherkinValidationService 領域服務測試
 * 
 * 測試範圍：
 * - ValidationLevel 枚舉
 * - ValidationIssue 值物件
 * - ValidationResult 值物件
 * - 介面方法簽名
 */
@DisplayName("GherkinValidationService 領域服務測試")
class GherkinValidationServiceTest {

    @Nested
    @DisplayName("ValidationLevel 測試")
    class ValidationLevelTests {

        @Test
        @DisplayName("應該有所有預期的級別")
        void shouldHaveAllExpectedLevels() {
            // When & Then
            assertThat(GherkinValidationService.ValidationLevel.values())
                .hasSize(3)
                .contains(
                    GherkinValidationService.ValidationLevel.ERROR,
                    GherkinValidationService.ValidationLevel.WARNING,
                    GherkinValidationService.ValidationLevel.INFO
                );
        }

        @Test
        @DisplayName("應該能夠通過名稱取得級別")
        void shouldGetLevelByName() {
            // When
            var level = GherkinValidationService.ValidationLevel.valueOf("ERROR");

            // Then
            assertThat(level).isEqualTo(GherkinValidationService.ValidationLevel.ERROR);
        }
    }

    @Nested
    @DisplayName("ValidationIssue 測試")
    class ValidationIssueTests {

        @Test
        @DisplayName("應該成功建立 ValidationIssue")
        void shouldCreateValidationIssue() {
            // When
            var issue = new GherkinValidationService.ValidationIssue(
                GherkinValidationService.ValidationLevel.ERROR,
                "E001",
                "標題不可為空",
                "Feature: line 1",
                "請提供有效的標題"
            );

            // Then
            assertThat(issue.level()).isEqualTo(GherkinValidationService.ValidationLevel.ERROR);
            assertThat(issue.code()).isEqualTo("E001");
            assertThat(issue.message()).isEqualTo("標題不可為空");
            assertThat(issue.location()).isEqualTo("Feature: line 1");
            assertThat(issue.suggestion()).isEqualTo("請提供有效的標題");
        }

        @Test
        @DisplayName("應該使用 error() 工廠方法建立錯誤")
        void shouldCreateError_UsingFactoryMethod() {
            // When
            var issue = GherkinValidationService.ValidationIssue.error(
                "E001", "錯誤訊息", "位置"
            );

            // Then
            assertThat(issue.level()).isEqualTo(GherkinValidationService.ValidationLevel.ERROR);
            assertThat(issue.code()).isEqualTo("E001");
            assertThat(issue.message()).isEqualTo("錯誤訊息");
            assertThat(issue.location()).isEqualTo("位置");
            assertThat(issue.suggestion()).isEmpty();
        }

        @Test
        @DisplayName("應該使用 warning() 工廠方法建立警告")
        void shouldCreateWarning_UsingFactoryMethod() {
            // When
            var issue = GherkinValidationService.ValidationIssue.warning(
                "W001", "警告訊息", "位置", "建議"
            );

            // Then
            assertThat(issue.level()).isEqualTo(GherkinValidationService.ValidationLevel.WARNING);
            assertThat(issue.isWarning()).isTrue();
            assertThat(issue.isError()).isFalse();
        }

        @Test
        @DisplayName("應該使用 info() 工廠方法建立資訊")
        void shouldCreateInfo_UsingFactoryMethod() {
            // When
            var issue = GherkinValidationService.ValidationIssue.info("資訊訊息");

            // Then
            assertThat(issue.level()).isEqualTo(GherkinValidationService.ValidationLevel.INFO);
            assertThat(issue.message()).isEqualTo("資訊訊息");
        }

        @Test
        @DisplayName("應該拋出異常 - level 為 null")
        void shouldThrowException_WhenLevelIsNull() {
            // When & Then
            assertThatThrownBy(() -> new GherkinValidationService.ValidationIssue(
                null, "code", "message", "location", "suggestion"
            )).isInstanceOf(IllegalArgumentException.class)
              .hasMessageContaining("Level cannot be null");
        }

        @Test
        @DisplayName("應該處理 null 字串參數")
        void shouldHandleNullStringParameters() {
            // When
            var issue = new GherkinValidationService.ValidationIssue(
                GherkinValidationService.ValidationLevel.ERROR,
                null, null, null, null
            );

            // Then
            assertThat(issue.code()).isEmpty();
            assertThat(issue.message()).isEmpty();
            assertThat(issue.location()).isEmpty();
            assertThat(issue.suggestion()).isEmpty();
        }

        @Test
        @DisplayName("isError() 應該正確判斷錯誤級別")
        void isError_ShouldCorrectlyIdentifyErrorLevel() {
            // Given
            var error = GherkinValidationService.ValidationIssue.error("E001", "錯誤", "位置");
            var warning = GherkinValidationService.ValidationIssue.warning("W001", "警告", "位置", "建議");

            // When & Then
            assertThat(error.isError()).isTrue();
            assertThat(warning.isError()).isFalse();
        }

        @Test
        @DisplayName("isWarning() 應該正確判斷警告級別")
        void isWarning_ShouldCorrectlyIdentifyWarningLevel() {
            // Given
            var error = GherkinValidationService.ValidationIssue.error("E001", "錯誤", "位置");
            var warning = GherkinValidationService.ValidationIssue.warning("W001", "警告", "位置", "建議");

            // When & Then
            assertThat(error.isWarning()).isFalse();
            assertThat(warning.isWarning()).isTrue();
        }
    }

    @Nested
    @DisplayName("ValidationResult 測試")
    class ValidationResultTests {

        @Test
        @DisplayName("應該成功建立 ValidationResult")
        void shouldCreateValidationResult() {
            // Given
            List<GherkinValidationService.ValidationIssue> issues = List.of(
                GherkinValidationService.ValidationIssue.error("E001", "錯誤", "位置")
            );

            // When
            var result = new GherkinValidationService.ValidationResult(false, issues);

            // Then
            assertThat(result.valid()).isFalse();
            assertThat(result.issues()).hasSize(1);
        }

        @Test
        @DisplayName("應該使用 success() 建立成功結果")
        void shouldCreateSuccessResult() {
            // When
            var result = GherkinValidationService.ValidationResult.success();

            // Then
            assertThat(result.valid()).isTrue();
            assertThat(result.issues()).isEmpty();
        }

        @Test
        @DisplayName("應該使用 failure() 建立失敗結果")
        void shouldCreateFailureResult() {
            // Given
            List<GherkinValidationService.ValidationIssue> issues = List.of(
                GherkinValidationService.ValidationIssue.error("E001", "錯誤 1", "位置"),
                GherkinValidationService.ValidationIssue.error("E002", "錯誤 2", "位置")
            );

            // When
            var result = GherkinValidationService.ValidationResult.failure(issues);

            // Then
            assertThat(result.valid()).isFalse();
            assertThat(result.issues()).hasSize(2);
        }

        @Test
        @DisplayName("Issues 列表應該是不可變的")
        void issues_ShouldBeImmutable() {
            // Given
            List<GherkinValidationService.ValidationIssue> issues = List.of(
                GherkinValidationService.ValidationIssue.error("E001", "錯誤", "位置")
            );
            var result = new GherkinValidationService.ValidationResult(false, issues);

            // When & Then
            assertThatThrownBy(() -> result.issues().add(
                GherkinValidationService.ValidationIssue.error("E002", "錯誤", "位置")
            )).isInstanceOf(UnsupportedOperationException.class);
        }

        @Test
        @DisplayName("應該處理 null issues")
        void shouldHandleNullIssues() {
            // When
            var result = new GherkinValidationService.ValidationResult(true, null);

            // Then
            assertThat(result.issues()).isEmpty();
        }

        @Test
        @DisplayName("getErrors() 應該只返回錯誤級別的問題")
        void getErrors_ShouldReturnOnlyErrors() {
            // Given
            List<GherkinValidationService.ValidationIssue> issues = List.of(
                GherkinValidationService.ValidationIssue.error("E001", "錯誤 1", "位置"),
                GherkinValidationService.ValidationIssue.warning("W001", "警告", "位置", "建議"),
                GherkinValidationService.ValidationIssue.error("E002", "錯誤 2", "位置")
            );
            var result = new GherkinValidationService.ValidationResult(false, issues);

            // When
            var errors = result.getErrors();

            // Then
            assertThat(errors).hasSize(2);
            assertThat(errors).allMatch(GherkinValidationService.ValidationIssue::isError);
        }

        @Test
        @DisplayName("getWarnings() 應該只返回警告級別的問題")
        void getWarnings_ShouldReturnOnlyWarnings() {
            // Given
            List<GherkinValidationService.ValidationIssue> issues = List.of(
                GherkinValidationService.ValidationIssue.error("E001", "錯誤", "位置"),
                GherkinValidationService.ValidationIssue.warning("W001", "警告 1", "位置", "建議"),
                GherkinValidationService.ValidationIssue.warning("W002", "警告 2", "位置", "建議")
            );
            var result = new GherkinValidationService.ValidationResult(false, issues);

            // When
            var warnings = result.getWarnings();

            // Then
            assertThat(warnings).hasSize(2);
            assertThat(warnings).allMatch(GherkinValidationService.ValidationIssue::isWarning);
        }

        @Test
        @DisplayName("hasErrors() 應該正確判斷是否有錯誤")
        void hasErrors_ShouldCorrectlyIdentifyErrors() {
            // Given
            var resultWithErrors = GherkinValidationService.ValidationResult.failure(
                List.of(GherkinValidationService.ValidationIssue.error("E001", "錯誤", "位置"))
            );
            var resultWithoutErrors = GherkinValidationService.ValidationResult.success();

            // When & Then
            assertThat(resultWithErrors.hasErrors()).isTrue();
            assertThat(resultWithoutErrors.hasErrors()).isFalse();
        }

        @Test
        @DisplayName("hasWarnings() 應該正確判斷是否有警告")
        void hasWarnings_ShouldCorrectlyIdentifyWarnings() {
            // Given
            var resultWithWarnings = new GherkinValidationService.ValidationResult(
                true,
                List.of(GherkinValidationService.ValidationIssue.warning("W001", "警告", "位置", "建議"))
            );
            var resultWithoutWarnings = GherkinValidationService.ValidationResult.success();

            // When & Then
            assertThat(resultWithWarnings.hasWarnings()).isTrue();
            assertThat(resultWithoutWarnings.hasWarnings()).isFalse();
        }
    }

    @Nested
    @DisplayName("介面方法簽名測試")
    class InterfaceMethodTests {

        @Test
        @DisplayName("應該定義所有必要的驗證方法")
        void shouldDefineAllNecessaryMethods() {
            // When
            var methods = GherkinValidationService.class.getDeclaredMethods();

            // Then
            assertThat(methods).isNotEmpty();
            
            // 驗證關鍵方法存在
            assertThat(methods)
                .extracting(java.lang.reflect.Method::getName)
                .contains(
                    "validateFeature",
                    "validateScenario",
                    "validateBackground",
                    "validateStepSequence",
                    "validateStepSemantics",
                    "checkBestPractices",
                    "validateScenarioTitleUniqueness",
                    "checkStepBusinessLanguage",
                    "checkScenarioComplexity",
                    "checkForbiddenPatterns",
                    "checkDuplicateSteps",
                    "checkStepReadability",
                    "getSupportedValidationCodes",
                    "getValidationRuleDescription",
                    "performFullValidation"
                );
        }

        @Test
        @DisplayName("validateFeature 方法應該接受 GherkinFeature 參數")
        void validateFeature_ShouldAcceptGherkinFeature() throws NoSuchMethodException {
            // When
            var method = GherkinValidationService.class.getMethod(
                "validateFeature",
                GherkinFeature.class
            );

            // Then
            assertThat(method.getReturnType())
                .isEqualTo(GherkinValidationService.ValidationResult.class);
        }

        @Test
        @DisplayName("validateScenario 方法應該接受 Scenario 參數")
        void validateScenario_ShouldAcceptScenario() throws NoSuchMethodException {
            // When
            var method = GherkinValidationService.class.getMethod(
                "validateScenario",
                Scenario.class
            );

            // Then
            assertThat(method.getReturnType())
                .isEqualTo(GherkinValidationService.ValidationResult.class);
        }

        @Test
        @DisplayName("performFullValidation 方法應該接受正確的參數")
        void performFullValidation_ShouldAcceptCorrectParameters() throws NoSuchMethodException {
            // When
            var method = GherkinValidationService.class.getMethod(
                "performFullValidation",
                GherkinFeature.class,
                boolean.class
            );

            // Then
            assertThat(method.getReturnType())
                .isEqualTo(GherkinValidationService.ValidationResult.class);
            assertThat(method.getParameterCount()).isEqualTo(2);
        }
    }

    @Nested
    @DisplayName("業務邏輯概念測試")
    class BusinessLogicConceptTests {

        @Test
        @DisplayName("ValidationResult 應該支援混合級別的問題")
        void validationResult_ShouldSupportMixedLevelIssues() {
            // Given
            List<GherkinValidationService.ValidationIssue> issues = List.of(
                GherkinValidationService.ValidationIssue.error("E001", "錯誤", "Feature"),
                GherkinValidationService.ValidationIssue.warning("W001", "警告", "Scenario", "建議"),
                GherkinValidationService.ValidationIssue.info("資訊")
            );

            // When
            var result = new GherkinValidationService.ValidationResult(false, issues);

            // Then
            assertThat(result.issues()).hasSize(3);
            assertThat(result.getErrors()).hasSize(1);
            assertThat(result.getWarnings()).hasSize(1);
        }

        @Test
        @DisplayName("ValidationIssue 應該能夠攜帶詳細的上下文資訊")
        void validationIssue_ShouldCarryDetailedContext() {
            // Given
            var issue = new GherkinValidationService.ValidationIssue(
                GherkinValidationService.ValidationLevel.ERROR,
                "E_MISSING_STEPS",
                "Scenario 缺少必要的步驟",
                "Feature: 支付功能 > Scenario: 成功支付",
                "請添加 Given、When 和 Then 步驟"
            );

            // When & Then
            assertThat(issue.code()).isEqualTo("E_MISSING_STEPS");
            assertThat(issue.location()).contains("支付功能");
            assertThat(issue.suggestion()).contains("添加");
        }

        @Test
        @DisplayName("應該能夠建立包含多個錯誤的驗證結果")
        void shouldCreateResultWithMultipleErrors() {
            // Given
            List<GherkinValidationService.ValidationIssue> issues = List.of(
                GherkinValidationService.ValidationIssue.error("E001", "標題為空", "Feature"),
                GherkinValidationService.ValidationIssue.error("E002", "缺少步驟", "Scenario 1"),
                GherkinValidationService.ValidationIssue.error("E003", "無效步驟順序", "Scenario 2")
            );

            // When
            var result = GherkinValidationService.ValidationResult.failure(issues);

            // Then
            assertThat(result.valid()).isFalse();
            assertThat(result.hasErrors()).isTrue();
            assertThat(result.getErrors()).hasSize(3);
        }
    }
}
