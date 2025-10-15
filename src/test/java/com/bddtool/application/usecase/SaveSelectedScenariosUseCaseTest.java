package com.bddtool.application.usecase;

import com.bddtool.application.dto.*;
import com.bddtool.domain.model.*;
import com.bddtool.domain.port.GherkinRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * SaveSelectedScenariosUseCase 單元測試
 * 
 * 測試範圍：
 * - CREATE 模式（創建新 Feature）
 * - UPDATE 模式（更新現有 Feature）
 * - 驗證邏輯
 * - 錯誤處理
 * - Mock Repository 互動
 */
@DisplayName("SaveSelectedScenariosUseCase 測試")
class SaveSelectedScenariosUseCaseTest {

    @Mock
    private GherkinRepositoryPort repositoryPort;

    private SaveSelectedScenariosUseCase useCase;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        useCase = new SaveSelectedScenariosUseCase(repositoryPort);
    }

    @Nested
    @DisplayName("建構子測試")
    class ConstructorTests {

        @Test
        @DisplayName("應該成功建立 UseCase")
        void shouldCreateUseCase() {
            // Given & When
            var uc = new SaveSelectedScenariosUseCase(repositoryPort);

            // Then
            assertThat(uc).isNotNull();
        }

        @Test
        @DisplayName("應該拋出異常 - repositoryPort 為 null")
        void shouldThrowException_WhenRepositoryPortIsNull() {
            // When & Then
            assertThatThrownBy(() -> new SaveSelectedScenariosUseCase(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("GherkinRepositoryPort cannot be null");
        }
    }

    @Nested
    @DisplayName("CREATE 模式測試 - 創建新 Feature")
    class CreateNewFeatureTests {

        @Test
        @DisplayName("應該成功創建新 Feature")
        void shouldCreateNewFeature_Successfully() {
            // Given
            List<ScenarioDTO> scenarios = createScenarioDTOs();
            var request = SaveScenariosRequest.newFeature(
                "支付功能",
                "測試支付功能",
                scenarios,
                List.of(0, 1)  // 選擇前兩個場景
            );

            GherkinFeature savedFeature = createMockFeature(1L, "支付功能");
            when(repositoryPort.save(any(GherkinFeature.class))).thenReturn(savedFeature);

            // When
            SaveScenariosResponse response = useCase.execute(request);

            // Then
            assertThat(response.status()).isEqualTo("SUCCESS");
            assertThat(response.featureId()).isEqualTo(1L);
            assertThat(response.featureTitle()).isEqualTo("支付功能");
            assertThat(response.savedScenarioCount()).isGreaterThan(0);
            
            // 驗證 save 被調用
            verify(repositoryPort).save(any(GherkinFeature.class));
        }

        @Test
        @DisplayName("應該創建 Feature 並包含 Background")
        void shouldCreateFeature_WithBackground() {
            // Given
            List<ScenarioDTO> scenarios = createScenarioDTOs();
            List<StepDTO> backgroundSteps = List.of(
                StepDTO.given("系統已啟動"),
                StepDTO.given("資料庫已連線")
            );
            
            var request = SaveScenariosRequest.newFeatureWithBackground(
                "支付功能",
                "測試支付功能",
                scenarios,
                List.of(0),
                backgroundSteps
            );

            GherkinFeature savedFeature = createMockFeature(1L, "支付功能");
            when(repositoryPort.save(any(GherkinFeature.class))).thenReturn(savedFeature);

            // When
            SaveScenariosResponse response = useCase.execute(request);

            // Then
            assertThat(response.status()).isEqualTo("SUCCESS");
            verify(repositoryPort).save(argThat(feature ->
                feature.getBackground() != null
            ));
        }

        @Test
        @DisplayName("應該只儲存選中的場景")
        void shouldSaveOnlySelectedScenarios() {
            // Given
            List<ScenarioDTO> scenarios = createScenarioDTOs();  // 3 個場景
            var request = SaveScenariosRequest.newFeature(
                "測試功能",
                null,
                scenarios,
                List.of(0, 2)  // 只選擇第 0 和第 2 個
            );

            GherkinFeature savedFeature = createMockFeature(1L, "測試功能");
            when(repositoryPort.save(any(GherkinFeature.class))).thenReturn(savedFeature);

            // When
            useCase.execute(request);

            // Then
            verify(repositoryPort).save(argThat(feature -> {
                long selectedCount = feature.getScenarios().stream()
                    .filter(Scenario::isSelected)
                    .count();
                return selectedCount == 2;  // 應該有 2 個被選中
            }));
        }

        @Test
        @DisplayName("應該驗證場景索引範圍")
        void shouldValidateScenarioIndices() {
            // Given
            List<ScenarioDTO> scenarios = createScenarioDTOs();
            
            // When & Then - 索引超出範圍
            assertThatThrownBy(() -> SaveScenariosRequest.newFeature(
                "測試功能",
                null,
                scenarios,
                List.of(99)  // 無效索引
            )).isInstanceOf(IllegalArgumentException.class)
              .hasMessageContaining("超出範圍");
        }
    }

    @Nested
    @DisplayName("UPDATE 模式測試 - 更新現有 Feature")
    class UpdateExistingFeatureTests {

        @Test
        @DisplayName("應該成功更新現有 Feature")
        void shouldUpdateExistingFeature_Successfully() {
            // Given
            Long featureId = 1L;
            GherkinFeature existingFeature = createMockFeatureWithScenarios(featureId);
            
            var request = SaveScenariosRequest.updateFeature(
                featureId,
                List.of(1L, 2L)  // 選擇 ID 為 1 和 2 的場景
            );

            when(repositoryPort.findById(featureId)).thenReturn(Optional.of(existingFeature));
            when(repositoryPort.save(any(GherkinFeature.class))).thenReturn(existingFeature);

            // When
            SaveScenariosResponse response = useCase.execute(request);

            // Then
            assertThat(response.status()).isEqualTo("SUCCESS");
            assertThat(response.featureId()).isEqualTo(featureId);
            
            verify(repositoryPort).findById(featureId);
            verify(repositoryPort).save(any(GherkinFeature.class));
        }

        @Test
        @DisplayName("應該返回失敗 - Feature 不存在")
        void shouldReturnFailure_WhenFeatureNotFound() {
            // Given
            Long featureId = 999L;
            var request = SaveScenariosRequest.updateFeature(
                featureId,
                List.of(1L, 2L)
            );

            when(repositoryPort.findById(featureId)).thenReturn(Optional.empty());

            // When
            SaveScenariosResponse response = useCase.execute(request);

            // Then
            assertThat(response.status()).isEqualTo("FAILED");
            assertThat(response.message()).contains("找不到");
            
            verify(repositoryPort).findById(featureId);
            verify(repositoryPort, never()).save(any());
        }

        @Test
        @DisplayName("應該更新選中狀態")
        void shouldUpdateSelectedStatus() {
            // Given
            Long featureId = 1L;
            GherkinFeature existingFeature = createMockFeatureWithScenarios(featureId);
            
            var request = SaveScenariosRequest.updateFeature(
                featureId,
                List.of(1L)  // 只選擇 ID 為 1 的場景
            );

            when(repositoryPort.findById(featureId)).thenReturn(Optional.of(existingFeature));
            when(repositoryPort.save(any(GherkinFeature.class))).thenReturn(existingFeature);

            // When
            useCase.execute(request);

            // Then
            verify(repositoryPort).save(argThat(feature -> {
                long selectedCount = feature.getScenarios().stream()
                    .filter(Scenario::isSelected)
                    .count();
                return selectedCount == 1;
            }));
        }

        @Test
        @DisplayName("應該返回失敗 - 沒有找到匹配的場景")
        void shouldReturnFailure_WhenNoMatchingScenarios() {
            // Given
            Long featureId = 1L;
            GherkinFeature existingFeature = createMockFeatureWithScenarios(featureId);
            
            var request = SaveScenariosRequest.updateFeature(
                featureId,
                List.of(999L)  // 無效的場景 ID
            );

            when(repositoryPort.findById(featureId)).thenReturn(Optional.of(existingFeature));

            // When
            SaveScenariosResponse response = useCase.execute(request);

            // Then
            assertThat(response.status()).isEqualTo("FAILED");
            assertThat(response.message()).contains("沒有找到");
        }
    }

    @Nested
    @DisplayName("驗證邏輯測試")
    class ValidationTests {

        @Test
        @DisplayName("應該返回失敗 - request 為 null")
        void shouldReturnFailure_WhenRequestIsNull() {
            // When
            SaveScenariosResponse response = useCase.execute(null);

            // Then
            assertThat(response.status()).isEqualTo("FAILED");
        }

        @Test
        @DisplayName("應該驗證失敗 - CREATE 模式缺少 featureTitle")
        void shouldValidateFail_WhenMissingFeatureTitle() {
            // Given
            List<ScenarioDTO> scenarios = createScenarioDTOs();
            
            // When & Then
            assertThatThrownBy(() -> SaveScenariosRequest.newFeature(
                null,  // 缺少標題
                null,
                scenarios,
                List.of(0)
            )).isInstanceOf(IllegalArgumentException.class)
              .hasMessageContaining("featureTitle");
        }

        @Test
        @DisplayName("應該驗證失敗 - CREATE 模式缺少 scenarios")
        void shouldValidateFail_WhenMissingScenarios() {
            // When & Then
            assertThatThrownBy(() -> SaveScenariosRequest.newFeature(
                "測試功能",
                null,
                null,  // 缺少場景
                List.of(0)
            )).isInstanceOf(IllegalArgumentException.class)
              .hasMessageContaining("scenarios");
        }

        @Test
        @DisplayName("應該驗證失敗 - CREATE 模式缺少 selectedIndices")
        void shouldValidateFail_WhenMissingSelectedIndices() {
            // Given
            List<ScenarioDTO> scenarios = createScenarioDTOs();
            
            // When & Then
            assertThatThrownBy(() -> SaveScenariosRequest.newFeature(
                "測試功能",
                null,
                scenarios,
                null  // 缺少選中索引
            )).isInstanceOf(IllegalArgumentException.class)
              .hasMessageContaining("selectedScenarioIndices");
        }

        @Test
        @DisplayName("應該驗證失敗 - UPDATE 模式缺少 selectedScenarioIds")
        void shouldValidateFail_WhenMissingSelectedScenarioIds() {
            // When & Then
            assertThatThrownBy(() -> SaveScenariosRequest.updateFeature(
                1L,
                null  // 缺少選中的場景 IDs
            )).isInstanceOf(IllegalArgumentException.class)
              .hasMessageContaining("selectedScenarioIds");
        }

        @Test
        @DisplayName("應該驗證失敗 - 啟用 Background 但未提供步驟")
        void shouldValidateFail_WhenBackgroundEnabledButNoSteps() {
            // Given
            List<ScenarioDTO> scenarios = createScenarioDTOs();
            
            // When & Then
            assertThatThrownBy(() -> new SaveScenariosRequest(
                null,
                "測試功能",
                null,
                scenarios,
                List.of(0),
                null,
                true,  // 啟用 Background
                null   // 但沒有步驟
            )).isInstanceOf(IllegalArgumentException.class)
              .hasMessageContaining("Background");
        }
    }

    @Nested
    @DisplayName("錯誤處理測試")
    class ErrorHandlingTests {

        @Test
        @DisplayName("應該處理 Repository 拋出的異常")
        void shouldHandleRepositoryException() {
            // Given
            List<ScenarioDTO> scenarios = createScenarioDTOs();
            var request = SaveScenariosRequest.newFeature(
                "測試功能",
                null,
                scenarios,
                List.of(0)
            );

            when(repositoryPort.save(any())).thenThrow(new RuntimeException("資料庫錯誤"));

            // When
            SaveScenariosResponse response = useCase.execute(request);

            // Then
            assertThat(response.status()).isEqualTo("FAILED");
            assertThat(response.message()).contains("儲存失敗");
        }

        @Test
        @DisplayName("應該處理 IllegalArgumentException")
        void shouldHandleIllegalArgumentException() {
            // Given
            Long featureId = 1L;
            var request = SaveScenariosRequest.updateFeature(featureId, List.of(999L));

            when(repositoryPort.findById(featureId)).thenReturn(Optional.empty());

            // When
            SaveScenariosResponse response = useCase.execute(request);

            // Then
            assertThat(response.status()).isEqualTo("FAILED");
            assertThat(response.message()).contains("驗證失敗");
        }
    }

    @Nested
    @DisplayName("模式判斷測試")
    class ModeDetectionTests {

        @Test
        @DisplayName("isNewFeatureMode 應該正確判斷 CREATE 模式")
        void isNewFeatureMode_ShouldReturnTrue_ForCreateMode() {
            // Given
            var request = SaveScenariosRequest.newFeature(
                "測試功能",
                null,
                createScenarioDTOs(),
                List.of(0)
            );

            // When & Then
            assertThat(request.isNewFeatureMode()).isTrue();
            assertThat(request.isUpdateFeatureMode()).isFalse();
        }

        @Test
        @DisplayName("isUpdateFeatureMode 應該正確判斷 UPDATE 模式")
        void isUpdateFeatureMode_ShouldReturnTrue_ForUpdateMode() {
            // Given
            var request = SaveScenariosRequest.updateFeature(1L, List.of(1L));

            // When & Then
            assertThat(request.isNewFeatureMode()).isFalse();
            assertThat(request.isUpdateFeatureMode()).isTrue();
        }
    }

    // Helper Methods

    /**
     * 創建測試用的 ScenarioDTO 列表
     */
    private List<ScenarioDTO> createScenarioDTOs() {
        return List.of(
            new ScenarioDTO(
                1L,
                "成功支付",
                "POSITIVE",
                List.of(StepDTO.given("使用者已登入")),
                List.of(StepDTO.when("使用者進行支付")),
                List.of(StepDTO.then("支付成功")),
                false
            ),
            new ScenarioDTO(
                2L,
                "餘額不足",
                "NEGATIVE",
                List.of(StepDTO.given("使用者餘額不足")),
                List.of(StepDTO.when("使用者進行支付")),
                List.of(StepDTO.then("支付失敗")),
                false
            ),
            new ScenarioDTO(
                3L,
                "未登入",
                "NEGATIVE",
                List.of(StepDTO.given("使用者未登入")),
                List.of(StepDTO.when("使用者進行支付")),
                List.of(StepDTO.then("顯示錯誤訊息")),
                false
            )
        );
    }

    /**
     * 創建 Mock GherkinFeature
     */
    private GherkinFeature createMockFeature(Long id, String title) {
        Scenario scenario = Scenario.builder()
            .id(1L)
            .title("測試場景")
            .type(Scenario.ScenarioType.POSITIVE)
            .givenSteps(List.of(Step.given("前提")))
            .whenSteps(List.of(Step.when("操作")))
            .thenSteps(List.of(Step.then("結果")))
            .selected(true)
            .build();

        return GherkinFeature.builder()
            .id(id)
            .title(title)
            .scenarios(List.of(scenario))
            .build();
    }

    /**
     * 創建包含多個場景的 Mock Feature
     */
    private GherkinFeature createMockFeatureWithScenarios(Long featureId) {
        Scenario scenario1 = Scenario.builder()
            .id(1L)
            .title("場景 1")
            .type(Scenario.ScenarioType.POSITIVE)
            .givenSteps(List.of(Step.given("前提 1")))
            .whenSteps(List.of(Step.when("操作 1")))
            .thenSteps(List.of(Step.then("結果 1")))
            .build();

        Scenario scenario2 = Scenario.builder()
            .id(2L)
            .title("場景 2")
            .type(Scenario.ScenarioType.NEGATIVE)
            .givenSteps(List.of(Step.given("前提 2")))
            .whenSteps(List.of(Step.when("操作 2")))
            .thenSteps(List.of(Step.then("結果 2")))
            .build();

        return GherkinFeature.builder()
            .id(featureId)
            .title("測試 Feature")
            .scenarios(List.of(scenario1, scenario2))
            .build();
    }
}
