package com.bddtool.adapter.in.web;

import com.bddtool.application.dto.*;
import com.bddtool.application.usecase.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * GherkinController
 * 
 * REST API 控制器，提供 Gherkin 場景生成和管理的 HTTP 端點。
 * 這是 Adapter Layer 的輸入適配器（Primary/Driving Adapter）。
 * 
 * 遵循六角形架構原則：
 * - 使用 Spring Web 註解（@RestController）
 * - 依賴 Application Layer 的 Use Cases
 * - 負責 HTTP 請求/回應的處理
 * - 不包含業務邏輯
 * 
 * API 端點：
 * - POST   /gherkin/generate - 生成 Gherkin 預覽
 * - POST   /gherkin/save     - 儲存選定的 Scenarios
 * - GET    /gherkin/features - 列出所有 Features
 * - GET    /gherkin/features/{id} - 查詢特定 Feature
 * - POST   /gherkin/export/{id}   - 匯出 .feature 檔案
 */
@RestController
@RequestMapping("/gherkin")
@Tag(name = "Gherkin API", description = "Gherkin 場景生成和管理 API")
public class GherkinController {

    private final GenerateGherkinUseCase generateUseCase;
    private final SaveSelectedScenariosUseCase saveUseCase;
    private final ExportFeatureFileUseCase exportUseCase;
    private final ListFeaturesUseCase listUseCase;
    private final GetFeatureDetailUseCase detailUseCase;

    /**
     * 建構子注入（使用 Spring 的依賴注入）
     * 
     * @param generateUseCase 生成場景 Use Case
     * @param saveUseCase 儲存場景 Use Case
     * @param exportUseCase 匯出檔案 Use Case
     * @param listUseCase 列出 Features Use Case
     * @param detailUseCase 獲取詳情 Use Case
     */
    public GherkinController(
        GenerateGherkinUseCase generateUseCase,
        SaveSelectedScenariosUseCase saveUseCase,
        ExportFeatureFileUseCase exportUseCase,
        ListFeaturesUseCase listUseCase,
        GetFeatureDetailUseCase detailUseCase
    ) {
        this.generateUseCase = generateUseCase;
        this.saveUseCase = saveUseCase;
        this.exportUseCase = exportUseCase;
        this.listUseCase = listUseCase;
        this.detailUseCase = detailUseCase;
    }

    /**
     * 生成 Gherkin 場景預覽
     * 
     * POST /gherkin/generate
     * 
     * @param request 生成請求
     * @return 生成的場景預覽
     */
    @PostMapping("/generate")
    @Operation(
        summary = "生成 Gherkin 場景預覽",
        description = "根據使用者輸入生成 Gherkin 格式的測試場景預覽，包含正向和反向場景"
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "成功生成場景",
            content = @Content(schema = @Schema(implementation = GherkinPreviewResponse.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "請求參數無效"
        ),
        @ApiResponse(
            responseCode = "500",
            description = "生成場景時發生錯誤"
        )
    })
    public ResponseEntity<GherkinPreviewResponse> generateGherkin(
        @Valid @RequestBody 
        @Parameter(description = "Gherkin 生成請求", required = true)
        GenerateGherkinRequest request
    ) {
        GherkinPreviewResponse response = generateUseCase.execute(request);
        
        // 根據狀態決定 HTTP 狀態碼
        if ("FAILED".equals(response.status())) {
            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(response);
        }
        
        return ResponseEntity.ok(response);
    }

    /**
     * 儲存選定的場景
     * 
     * POST /gherkin/save
     * 
     * @param request 儲存請求
     * @return 儲存結果
     */
    @PostMapping("/save")
    @Operation(
        summary = "儲存選定的場景",
        description = "將使用者選定的 Scenarios 儲存到資料庫"
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "成功儲存場景",
            content = @Content(schema = @Schema(implementation = SaveScenariosResponse.class))
        ),
        @ApiResponse(
            responseCode = "201",
            description = "成功創建新 Feature"
        ),
        @ApiResponse(
            responseCode = "400",
            description = "請求參數無效"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Feature 不存在"
        )
    })
    public ResponseEntity<SaveScenariosResponse> saveScenarios(
        @Valid @RequestBody
        @Parameter(description = "儲存場景請求", required = true)
        SaveScenariosRequest request
    ) {
        SaveScenariosResponse response = saveUseCase.execute(request);
        
        // 如果是新創建的 Feature，返回 201 Created
        boolean isNewFeature = request.featureId() == null;
        
        if ("FAILED".equals(response.status())) {
            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
        }
        
        if (isNewFeature) {
            return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
        }
        
        return ResponseEntity.ok(response);
    }

    /**
     * 列出所有 Features
     * 
     * GET /gherkin/features
     * 
     * @return Feature 列表
     */
    @GetMapping("/features")
    @Operation(
        summary = "列出所有 Features",
        description = "獲取所有已儲存的 Features 摘要列表"
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "成功獲取 Feature 列表",
            content = @Content(schema = @Schema(implementation = FeatureListResponse.class))
        )
    })
    public ResponseEntity<FeatureListResponse> listFeatures() {
        FeatureListResponse response = listUseCase.execute();
        return ResponseEntity.ok(response);
    }

    /**
     * 查詢特定 Feature 詳情
     * 
     * GET /gherkin/features/{id}
     * 
     * @param id Feature ID
     * @return Feature 詳細資訊
     */
    @GetMapping("/features/{id}")
    @Operation(
        summary = "查詢特定 Feature 詳情",
        description = "獲取指定 ID 的 Feature 完整資訊，包含所有 Scenarios 和 Steps"
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "成功獲取 Feature 詳情",
            content = @Content(schema = @Schema(implementation = FeatureDetailResponse.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Feature 不存在"
        )
    })
    public ResponseEntity<FeatureDetailResponse> getFeatureDetail(
        @PathVariable 
        @Parameter(description = "Feature ID", required = true)
        Long id
    ) {
        FeatureDetailResponse response = detailUseCase.execute(id);
        
        if ("NOT_FOUND".equals(response.status())) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(response);
        }
        
        return ResponseEntity.ok(response);
    }

    /**
     * 匯出 Feature 為 .feature 檔案
     * 
     * POST /gherkin/export/{id}
     * 
     * @param id Feature ID
     * @param exportPath 匯出路徑（可選）
     * @return 匯出結果
     */
    @PostMapping("/export/{id}")
    @Operation(
        summary = "匯出 Feature 檔案",
        description = "將指定的 Feature 匯出為 .feature 檔案"
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "成功匯出檔案",
            content = @Content(schema = @Schema(implementation = ExportFeatureResponse.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Feature 不存在"
        ),
        @ApiResponse(
            responseCode = "500",
            description = "匯出檔案時發生錯誤"
        )
    })
    public ResponseEntity<ExportFeatureResponse> exportFeature(
        @PathVariable 
        @Parameter(description = "Feature ID", required = true)
        Long id,
        
        @RequestParam(required = false) 
        @Parameter(description = "匯出路徑（可選）")
        String exportPath
    ) {
        ExportFeatureResponse response = exportUseCase.execute(id, exportPath);
        
        if ("FAILED".equals(response.status())) {
            // 根據錯誤訊息決定狀態碼
            if (response.message() != null && response.message().contains("找不到")) {
                return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(response);
            }
            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(response);
        }
        
        return ResponseEntity.ok(response);
    }

    /**
     * 健康檢查端點
     * 
     * GET /gherkin/health
     * 
     * @return 健康狀態
     */
    @GetMapping("/health")
    @Operation(
        summary = "健康檢查",
        description = "檢查 API 服務是否正常運行"
    )
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("BDD Tool API is running");
    }
}
