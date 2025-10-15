package com.bddtool.application.usecase;

import com.bddtool.application.dto.*;
import com.bddtool.domain.model.*;
import com.bddtool.domain.port.*;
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
 * ExportFeatureFileUseCase & ListFeaturesUseCase & GetFeatureDetailUseCase 單元測試
 * 
 * 測試範圍：
 * - 匯出功能測試
 * - 查詢列表測試
 * - 查詢詳情測試
 * - Mock Port 互動
 */
@DisplayName("Export & List & Get UseCases 測試")
class ExportAndQueryUseCasesTest {

    @Mock
    private GherkinRepositoryPort repositoryPort;

    @Mock
    private FileStoragePort fileStoragePort;

    private ExportFeatureFileUseCase exportUseCase;
    private ListFeaturesUseCase listUseCase;
    private GetFeatureDetailUseCase getDetailUseCase;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        exportUseCase = new ExportFeatureFileUseCase(repositoryPort, fileStoragePort);
        listUseCase = new ListFeaturesUseCase(repositoryPort);
        getDetailUseCase = new GetFeatureDetailUseCase(repositoryPort);
    }

    @Nested
    @DisplayName("ExportFeatureFileUseCase 測試")
    class ExportFeatureTests {

        @Test
        @DisplayName("應該成功匯出 Feature 檔案")
        void shouldExportFeatureFile_Successfully() {
            // Given
            Long featureId = 1L;
            String exportPath = "/tmp/test.feature";
            GherkinFeature mockFeature = createMockFeature(featureId);

            when(repositoryPort.findById(featureId)).thenReturn(Optional.of(mockFeature));
            when(fileStoragePort.writeFeatureFile(any(), anyString()))
                .thenReturn(new FileStoragePort.StorageResult(java.nio.file.Paths.get(exportPath), 1024L, true, false));

            // When
            ExportFeatureResponse response = exportUseCase.execute(featureId, exportPath);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.status()).isEqualTo("SUCCESS");
            assertThat(response.featureId()).isEqualTo(featureId);
            
            verify(repositoryPort).findById(featureId);
            verify(fileStoragePort).writeFeatureFile(mockFeature, exportPath);
        }

        @Test
        @DisplayName("應該返回失敗 - Feature 不存在")
        void shouldReturnFailure_WhenFeatureNotFound() {
            // Given
            Long featureId = 999L;
            
            when(repositoryPort.findById(featureId)).thenReturn(Optional.empty());

            // When
            ExportFeatureResponse response = exportUseCase.execute(featureId, null);

            // Then
            assertThat(response.status()).isEqualTo("FAILED");
            assertThat(response.message()).contains("找不到");
            
            verify(fileStoragePort, never()).writeFeatureFile(any(), anyString());
        }

        @Test
        @DisplayName("應該拋出異常 - featureId 為 null")
        void shouldThrowException_WhenFeatureIdIsNull() {
            // When & Then
            assertThatThrownBy(() -> exportUseCase.execute(null, "/path"))
                .isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("應該使用預設路徑 - exportPath 為 null")
        void shouldUseDefaultPath_WhenExportPathIsNull() {
            // Given
            Long featureId = 1L;
            GherkinFeature mockFeature = createMockFeature(featureId);

            when(repositoryPort.findById(featureId)).thenReturn(Optional.of(mockFeature));
            when(fileStoragePort.writeFeatureFile(any(), anyString()))
                .thenReturn(new FileStoragePort.StorageResult(java.nio.file.Paths.get("/default/path.feature"), 1024L, true, false));

            // When
            ExportFeatureResponse response = exportUseCase.execute(featureId, null);

            // Then
            assertThat(response.status()).isEqualTo("SUCCESS");
            verify(fileStoragePort).writeFeatureFile(eq(mockFeature), anyString());
        }
    }

    @Nested
    @DisplayName("ListFeaturesUseCase 測試")
    class ListFeaturesTests {

        @Test
        @DisplayName("應該成功列出所有 Features")
        void shouldListAllFeatures_Successfully() {
            // Given
            List<GherkinFeature> mockFeatures = List.of(
                createMockFeature(1L),
                createMockFeature(2L)
            );
            
            when(repositoryPort.findAll()).thenReturn(mockFeatures);

            // When
            FeatureListResponse response = listUseCase.execute();

            // Then
            assertThat(response).isNotNull();
            assertThat(response.features()).hasSize(2);
            assertThat(response.totalCount()).isEqualTo(2);
            
            verify(repositoryPort).findAll();
        }

        @Test
        @DisplayName("應該返回空列表 - 沒有 Features")
        void shouldReturnEmptyList_WhenNoFeatures() {
            // Given
            when(repositoryPort.findAll()).thenReturn(List.of());

            // When
            FeatureListResponse response = listUseCase.execute();

            // Then
            assertThat(response.features()).isEmpty();
            assertThat(response.totalCount()).isEqualTo(0);
        }

        @Test
        @DisplayName("建構子應該驗證 repositoryPort 不為 null")
        void constructor_ShouldValidateRepositoryPort() {
            // When & Then
            assertThatThrownBy(() -> new ListFeaturesUseCase(null))
                .isInstanceOf(NullPointerException.class);
        }
    }

    @Nested
    @DisplayName("GetFeatureDetailUseCase 測試")
    class GetFeatureDetailTests {

        @Test
        @DisplayName("應該成功取得 Feature 詳情")
        void shouldGetFeatureDetail_Successfully() {
            // Given
            Long featureId = 1L;
            GherkinFeature mockFeature = createMockFeature(featureId);
            
            when(repositoryPort.findById(featureId)).thenReturn(Optional.of(mockFeature));

            // When
            FeatureDetailResponse response = getDetailUseCase.execute(featureId);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.id()).isEqualTo(featureId);
            assertThat(response.title()).isEqualTo(mockFeature.getTitle());
            
            verify(repositoryPort).findById(featureId);
        }

        @Test
        @DisplayName("應該返回失敗 - Feature 不存在")
        void shouldReturnFailure_WhenFeatureNotFound() {
            // Given
            Long featureId = 999L;
            
            when(repositoryPort.findById(featureId)).thenReturn(Optional.empty());

            // When
            FeatureDetailResponse response = getDetailUseCase.execute(featureId);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.status()).isEqualTo("NOT_FOUND");
        }

        @Test
        @DisplayName("應該拋出異常 - featureId 為 null")
        void shouldThrowException_WhenFeatureIdIsNull() {
            // When & Then
            assertThatThrownBy(() -> getDetailUseCase.execute(null))
                .isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("建構子應該驗證 repositoryPort 不為 null")
        void constructor_ShouldValidateRepositoryPort() {
            // When & Then
            assertThatThrownBy(() -> new GetFeatureDetailUseCase(null))
                .isInstanceOf(NullPointerException.class);
        }
    }

    // Helper Methods

    /**
     * 創建 Mock GherkinFeature
     */
    private GherkinFeature createMockFeature(Long id) {
        Scenario scenario = Scenario.builder()
            .id(1L)
            .title("測試場景")
            .type(Scenario.ScenarioType.POSITIVE)
            .givenSteps(List.of(Step.given("前提條件")))
            .whenSteps(List.of(Step.when("執行操作")))
            .thenSteps(List.of(Step.then("預期結果")))
            .selected(true)
            .build();

        return GherkinFeature.builder()
            .id(id)
            .title("測試功能 " + id)
            .description("測試描述")
            .scenarios(List.of(scenario))
            .build();
    }
}
