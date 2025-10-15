package com.bddtool.application.usecase;

import com.bddtool.application.dto.*;
import com.bddtool.domain.model.*;
import com.bddtool.domain.port.LLMPort;
import com.bddtool.domain.service.GherkinGenerationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * GenerateGherkinUseCase 單元測試
 * 
 * 測試範圍：
 * - 成功生成場景（不同的 GenerationOptions）
 * - 輸入驗證
 * - 錯誤處理
 * - DTO 轉換
 * - Mock Port 互動
 */
@DisplayName("GenerateGherkinUseCase 測試")
class GenerateGherkinUseCaseTest {

    @Mock
    private LLMPort llmPort;

    @Mock
    private GherkinGenerationService generationService;

    private GenerateGherkinUseCase useCase;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        useCase = new GenerateGherkinUseCase(llmPort, generationService);
    }

    @Nested
    @DisplayName("建構子測試")
    class ConstructorTests {

        @Test
        @DisplayName("應該成功建立 UseCase")
        void shouldCreateUseCase() {
            // Given & When
            var uc = new GenerateGherkinUseCase(llmPort, generationService);

            // Then
            assertThat(uc).isNotNull();
        }

        @Test
        @DisplayName("應該拋出異常 - llmPort 為 null")
        void shouldThrowException_WhenLLMPortIsNull() {
            // When & Then
            assertThatThrownBy(() -> new GenerateGherkinUseCase(null, generationService))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("LLMPort cannot be null");
        }

        @Test
        @DisplayName("應該拋出異常 - generationService 為 null")
        void shouldThrowException_WhenGenerationServiceIsNull() {
            // When & Then
            assertThatThrownBy(() -> new GenerateGherkinUseCase(llmPort, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("GherkinGenerationService cannot be null");
        }
    }

    @Nested
    @DisplayName("成功生成場景測試")
    class SuccessfulGenerationTests {

        @Test
        @DisplayName("應該成功生成場景 - 使用預設選項")
        void shouldGenerateScenarios_WithDefaultOptions() {
            // Given
            String userInput = "使用者登入功能：使用者可以使用帳號密碼登入系統";
            var request = GenerateGherkinRequest.simple(userInput);

            GherkinFeature mockFeature = createMockFeature();
            when(generationService.generateFeature(
                anyString(), anyString(), any(), any()
            )).thenReturn(mockFeature);

            // When
            GherkinPreviewResponse response = useCase.execute(request);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.status()).isEqualTo("SUCCESS");
            assertThat(response.scenarios()).isNotEmpty();
            assertThat(response.featureTitle()).isNotBlank();
            
            // 驗證調用
            verify(generationService).generateFeature(
                eq(userInput),
                anyString(),
                isNull(),
                any(GherkinGenerationService.GenerationOptions.class)
            );
        }

        @Test
        @DisplayName("應該成功生成場景 - 指定 Feature 標題")
        void shouldGenerateScenarios_WithCustomTitle() {
            // Given
            String userInput = "測試支付功能，包含多種支付方式如信用卡、行動支付等";
            String featureTitle = "支付功能";
            var request = GenerateGherkinRequest.withTitle(userInput, featureTitle);

            GherkinFeature mockFeature = createMockFeature();
            when(generationService.generateFeature(
                anyString(), anyString(), any(), any()
            )).thenReturn(mockFeature);

            // When
            GherkinPreviewResponse response = useCase.execute(request);

            // Then
            assertThat(response.status()).isEqualTo("SUCCESS");
            verify(generationService).generateFeature(
                eq(userInput),
                eq(featureTitle),
                isNull(),
                any()
            );
        }

        @Test
        @DisplayName("應該成功生成場景 - POSITIVE_ONLY 策略")
        void shouldGenerateScenarios_WithPositiveOnlyStrategy() {
            // Given
            var request = new GenerateGherkinRequest(
                "使用者查詢訂單功能，可以根據訂單編號或日期範圍查詢訂單",
                "訂單查詢",
                null,
                "POSITIVE_ONLY",
                true,
                false,
                10
            );

            GherkinFeature mockFeature = createMockFeature();
            when(generationService.generateFeature(
                anyString(), anyString(), any(), any()
            )).thenReturn(mockFeature);

            // When
            GherkinPreviewResponse response = useCase.execute(request);

            // Then
            assertThat(response.status()).isEqualTo("SUCCESS");
            
            // 驗證生成選項
            verify(generationService).generateFeature(
                anyString(),
                anyString(),
                isNull(),
                argThat(options -> 
                    options.strategy() == GherkinGenerationService.GenerationStrategy.POSITIVE_ONLY
                )
            );
        }

        @Test
        @DisplayName("應該成功生成場景 - 包含 Background")
        void shouldGenerateScenarios_WithBackground() {
            // Given
            var request = new GenerateGherkinRequest(
                "測試登入後的操作，包含查看個人資料、修改密碼等功能",
                "使用者操作",
                null,
                "BOTH",
                true,
                false,
                10
            );

            GherkinFeature mockFeature = createMockFeatureWithBackground();
            when(generationService.generateFeature(
                anyString(), anyString(), any(), any()
            )).thenReturn(mockFeature);

            // When
            GherkinPreviewResponse response = useCase.execute(request);

            // Then
            assertThat(response.status()).isEqualTo("SUCCESS");
            assertThat(response.backgroundSteps()).isNotEmpty();
            assertThat(response.backgroundSteps()).hasSize(2);
        }

        @Test
        @DisplayName("應該成功生成場景 - 自動推斷標題")
        void shouldGenerateScenarios_WithInferredTitle() {
            // Given
            var request = GenerateGherkinRequest.simple(
                "這是一個很長的使用者輸入內容，會被截斷成為標題..." + "x".repeat(100)
            );

            GherkinFeature mockFeature = createMockFeature();
            when(generationService.generateFeature(
                anyString(), anyString(), any(), any()
            )).thenReturn(mockFeature);

            // When
            GherkinPreviewResponse response = useCase.execute(request);

            // Then
            assertThat(response.status()).isEqualTo("SUCCESS");
            verify(generationService).generateFeature(
                anyString(),
                argThat(title -> title.length() <= 50),
                isNull(),
                any()
            );
        }
    }

    @Nested
    @DisplayName("輸入驗證測試")
    class InputValidationTests {

        @Test
        @DisplayName("應該拋出異常 - request 為 null")
        void shouldReturnFailure_WhenRequestIsNull() {
            // When
            GherkinPreviewResponse response = useCase.execute(null);

            // Then
            assertThat(response.status()).isEqualTo("FAILED");
            assertThat(response.message()).contains("請求不能為空");
        }

        @Test
        @DisplayName("應該返回失敗 - userInput 為 null")
        void shouldReturnFailure_WhenUserInputIsNull() {
            // Given
            var request = new GenerateGherkinRequest(
                null, "標題", null, "BOTH", true, false, 10
            );

            // When
            GherkinPreviewResponse response = useCase.execute(request);

            // Then
            assertThat(response.status()).isEqualTo("FAILED");
            assertThat(response.message()).contains("驗證失敗");
        }

        @Test
        @DisplayName("應該返回失敗 - userInput 為空字串")
        void shouldReturnFailure_WhenUserInputIsEmpty() {
            // Given
            var request = new GenerateGherkinRequest(
                "", "標題", null, "BOTH", true, false, 10
            );

            // When
            GherkinPreviewResponse response = useCase.execute(request);

            // Then
            assertThat(response.status()).isEqualTo("FAILED");
            assertThat(response.message()).contains("不能為空");
        }

        @Test
        @DisplayName("應該返回失敗 - userInput 只有空白")
        void shouldReturnFailure_WhenUserInputIsBlank() {
            // Given
            var request = new GenerateGherkinRequest(
                "   ", "標題", null, "BOTH", true, false, 10
            );

            // When
            GherkinPreviewResponse response = useCase.execute(request);

            // Then
            assertThat(response.status()).isEqualTo("FAILED");
            assertThat(response.message()).contains("不能為空");
        }

        @Test
        @DisplayName("應該返回失敗 - userInput 太短")
        void shouldReturnFailure_WhenUserInputTooShort() {
            // Given
            var request = GenerateGherkinRequest.simple("太短");

            // When
            GherkinPreviewResponse response = useCase.execute(request);

            // Then
            assertThat(response.status()).isEqualTo("FAILED");
            assertThat(response.message()).contains("至少需要 10 個字元");
        }

        @Test
        @DisplayName("應該返回失敗 - userInput 太長")
        void shouldReturnFailure_WhenUserInputTooLong() {
            // Given
            String tooLongInput = "x".repeat(10001);
            var request = GenerateGherkinRequest.simple(tooLongInput);

            // When
            GherkinPreviewResponse response = useCase.execute(request);

            // Then
            assertThat(response.status()).isEqualTo("FAILED");
            assertThat(response.message()).contains("不能超過 10000 個字元");
        }

        @Test
        @DisplayName("應該返回失敗 - 無效的生成策略")
        void shouldReturnFailure_WhenInvalidStrategy() {
            // Given & When & Then
            assertThatThrownBy(() -> new GenerateGherkinRequest(
                "有效的輸入內容測試",
                "標題",
                null,
                "INVALID_STRATEGY",
                true,
                false,
                10
            )).isInstanceOf(IllegalArgumentException.class)
              .hasMessageContaining("無效的生成策略");
        }
    }

    @Nested
    @DisplayName("GenerationOptions 測試")
    class GenerationOptionsTests {

        @Test
        @DisplayName("應該正確解析 POSITIVE_ONLY 策略")
        void shouldParsePositiveOnlyStrategy() {
            // Given
            var request = new GenerateGherkinRequest(
                "測試功能描述內容，包含足夠字元以通過驗證",
                null,
                null,
                "POSITIVE_ONLY",
                true,
                false,
                10
            );

            GherkinFeature mockFeature = createMockFeature();
            when(generationService.generateFeature(
                anyString(), anyString(), any(), any()
            )).thenReturn(mockFeature);

            // When
            useCase.execute(request);

            // Then
            verify(generationService).generateFeature(
                anyString(),
                anyString(),
                isNull(),
                argThat(options -> 
                    options.strategy() == GherkinGenerationService.GenerationStrategy.POSITIVE_ONLY
                )
            );
        }

        @Test
        @DisplayName("應該正確解析 NEGATIVE_ONLY 策略")
        void shouldParseNegativeOnlyStrategy() {
            // Given
            var request = new GenerateGherkinRequest(
                "測試功能描述內容，包含足夠字元以通過驗證",
                null,
                null,
                "NEGATIVE_ONLY",
                true,
                false,
                10
            );

            GherkinFeature mockFeature = createMockFeature();
            when(generationService.generateFeature(
                anyString(), anyString(), any(), any()
            )).thenReturn(mockFeature);

            // When
            useCase.execute(request);

            // Then
            verify(generationService).generateFeature(
                anyString(),
                anyString(),
                isNull(),
                argThat(options -> 
                    options.strategy() == GherkinGenerationService.GenerationStrategy.NEGATIVE_ONLY
                )
            );
        }

        @Test
        @DisplayName("應該正確解析 AUTO 策略")
        void shouldParseAutoStrategy() {
            // Given
            var request = new GenerateGherkinRequest(
                "測試功能描述內容，包含足夠字元以通過驗證",
                null,
                null,
                "AUTO",
                true,
                false,
                10
            );

            GherkinFeature mockFeature = createMockFeature();
            when(generationService.generateFeature(
                anyString(), anyString(), any(), any()
            )).thenReturn(mockFeature);

            // When
            useCase.execute(request);

            // Then
            verify(generationService).generateFeature(
                anyString(),
                anyString(),
                isNull(),
                argThat(options -> 
                    options.strategy() == GherkinGenerationService.GenerationStrategy.AUTO
                )
            );
        }

        @Test
        @DisplayName("應該正確處理 includeBackground 選項")
        void shouldHandleIncludeBackgroundOption() {
            // Given
            var request = new GenerateGherkinRequest(
                "測試功能描述內容，包含足夠字元以通過驗證",
                null,
                null,
                "BOTH",
                false,  // 不包含 Background
                false,
                10
            );

            GherkinFeature mockFeature = createMockFeature();
            when(generationService.generateFeature(
                anyString(), anyString(), any(), any()
            )).thenReturn(mockFeature);

            // When
            useCase.execute(request);

            // Then
            verify(generationService).generateFeature(
                anyString(),
                anyString(),
                isNull(),
                argThat(options -> !options.includeBackground())
            );
        }

        @Test
        @DisplayName("應該正確處理 generateOutlines 選項")
        void shouldHandleGenerateOutlinesOption() {
            // Given
            var request = new GenerateGherkinRequest(
                "測試功能描述內容，包含足夠字元以通過驗證",
                null,
                null,
                "BOTH",
                true,
                true,  // 生成 Scenario Outline
                10
            );

            GherkinFeature mockFeature = createMockFeature();
            when(generationService.generateFeature(
                anyString(), anyString(), any(), any()
            )).thenReturn(mockFeature);

            // When
            useCase.execute(request);

            // Then
            verify(generationService).generateFeature(
                anyString(),
                anyString(),
                isNull(),
                argThat(options -> options.generateOutlines())
            );
        }

        @Test
        @DisplayName("應該正確處理 maxScenariosPerContext 選項")
        void shouldHandleMaxScenariosOption() {
            // Given
            var request = new GenerateGherkinRequest(
                "測試功能描述內容，包含足夠字元以通過驗證",
                null,
                null,
                "BOTH",
                true,
                false,
                20  // 自定義最大場景數
            );

            GherkinFeature mockFeature = createMockFeature();
            when(generationService.generateFeature(
                anyString(), anyString(), any(), any()
            )).thenReturn(mockFeature);

            // When
            useCase.execute(request);

            // Then
            verify(generationService).generateFeature(
                anyString(),
                anyString(),
                isNull(),
                argThat(options -> options.maxScenariosPerContext() == 20)
            );
        }
    }

    @Nested
    @DisplayName("錯誤處理測試")
    class ErrorHandlingTests {

        @Test
        @DisplayName("應該處理 GenerationService 拋出的異常")
        void shouldHandleGenerationServiceException() {
            // Given
            var request = GenerateGherkinRequest.simple("測試功能描述內容，包含足夠字元以通過驗證");
            
            when(generationService.generateFeature(
                anyString(), anyString(), any(), any()
            )).thenThrow(new RuntimeException("生成失敗"));

            // When
            GherkinPreviewResponse response = useCase.execute(request);

            // Then
            assertThat(response.status()).isEqualTo("FAILED");
            assertThat(response.message()).contains("生成場景時發生錯誤");
            assertThat(response.scenarios()).isEmpty();
        }

        @Test
        @DisplayName("應該處理 IllegalArgumentException")
        void shouldHandleIllegalArgumentException() {
            // Given
            var request = GenerateGherkinRequest.simple("測試功能描述內容，包含足夠字元以通過驗證");
            
            when(generationService.generateFeature(
                anyString(), anyString(), any(), any()
            )).thenThrow(new IllegalArgumentException("無效的參數"));

            // When
            GherkinPreviewResponse response = useCase.execute(request);

            // Then
            assertThat(response.status()).isEqualTo("FAILED");
            assertThat(response.message()).contains("輸入驗證失敗");
            assertThat(response.message()).contains("無效的參數");
        }
    }

    @Nested
    @DisplayName("DTO 轉換測試")
    class DTOConversionTests {

        @Test
        @DisplayName("應該正確轉換 GherkinFeature 為 Response")
        void shouldConvertFeatureToResponse() {
            // Given
            var request = GenerateGherkinRequest.simple("測試功能描述內容，包含足夠字元以通過驗證");
            GherkinFeature mockFeature = createMockFeature();
            
            // 修復：anyString() 不匹配 null，需要使用 nullable() 或 any()
            when(generationService.generateFeature(
                anyString(),  // userInput
                anyString(),  // featureTitle
                any(),        // featureDescription (可能為 null)
                any(GherkinGenerationService.GenerationOptions.class)  // options
            )).thenReturn(mockFeature);

            // When
            GherkinPreviewResponse response = useCase.execute(request);

            // Then
            assertThat(response.featureTitle()).isEqualTo("測試功能");
            assertThat(response.scenarios()).hasSize(2);
            assertThat(response.status()).isEqualTo("SUCCESS");
            assertThat(response.timestamp()).isNotBlank();
        }

        @Test
        @DisplayName("應該正確轉換 Background")
        void shouldConvertBackground() {
            // Given
            var request = GenerateGherkinRequest.simple("測試功能描述內容，包含足夠字元以通過驗證");
            GherkinFeature mockFeature = createMockFeatureWithBackground();
            
            // 修復：anyString() 不匹配 null，需要使用 any()
            when(generationService.generateFeature(
                anyString(),  // userInput
                anyString(),  // featureTitle
                any(),        // featureDescription (可能為 null)
                any(GherkinGenerationService.GenerationOptions.class)
            )).thenReturn(mockFeature);

            // When
            GherkinPreviewResponse response = useCase.execute(request);

            // Then
            assertThat(response.backgroundSteps()).isNotNull();
            assertThat(response.backgroundSteps()).hasSize(2);
            assertThat(response.backgroundSteps().get(0).type()).isEqualTo("GIVEN");
        }

        @Test
        @DisplayName("應該正確轉換 Scenario 的所有步驟")
        void shouldConvertAllScenarioSteps() {
            // Given
            var request = GenerateGherkinRequest.simple("測試功能描述內容，包含足夠字元以通過驗證");
            GherkinFeature mockFeature = createMockFeature();
            
            // 修復：anyString() 不匹配 null，需要使用 any()
            when(generationService.generateFeature(
                anyString(),  // userInput
                anyString(),  // featureTitle
                any(),        // featureDescription (可能為 null)
                any(GherkinGenerationService.GenerationOptions.class)
            )).thenReturn(mockFeature);

            // When
            GherkinPreviewResponse response = useCase.execute(request);

            // Then
            ScenarioDTO firstScenario = response.scenarios().get(0);
            assertThat(firstScenario.givenSteps()).isNotEmpty();
            assertThat(firstScenario.whenSteps()).isNotEmpty();
            assertThat(firstScenario.thenSteps()).isNotEmpty();
        }
    }

    // Helper Methods

    /**
     * 創建 Mock GherkinFeature（無 Background）
     */
    private GherkinFeature createMockFeature() {
        Scenario scenario1 = Scenario.builder()
            .title("成功場景")
            .type(Scenario.ScenarioType.POSITIVE)
            .givenSteps(List.of(Step.given("使用者已登入")))
            .whenSteps(List.of(Step.when("使用者執行操作")))
            .thenSteps(List.of(Step.then("操作成功")))
            .build();

        Scenario scenario2 = Scenario.builder()
            .title("失敗場景")
            .type(Scenario.ScenarioType.NEGATIVE)
            .givenSteps(List.of(Step.given("使用者未登入")))
            .whenSteps(List.of(Step.when("使用者執行操作")))
            .thenSteps(List.of(Step.then("操作失敗")))
            .build();

        return GherkinFeature.builder()
            .title("測試功能")
            .description("功能描述")
            .scenarios(List.of(scenario1, scenario2))
            .build();
    }

    /**
     * 創建 Mock GherkinFeature（含 Background）
     */
    private GherkinFeature createMockFeatureWithBackground() {
        Background background = Background.of(List.of(
            Step.given("系統已啟動"),
            Step.given("資料庫已連線")
        ));

        Scenario scenario = Scenario.builder()
            .title("測試場景")
            .type(Scenario.ScenarioType.POSITIVE)
            .givenSteps(List.of(Step.given("使用者已登入")))
            .whenSteps(List.of(Step.when("執行操作")))
            .thenSteps(List.of(Step.then("操作成功")))
            .build();

        return GherkinFeature.builder()
            .title("測試功能")
            .background(background)
            .scenarios(List.of(scenario))
            .build();
    }
}
