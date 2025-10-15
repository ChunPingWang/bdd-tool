package com.bddtool.application.usecase;

import com.bddtool.application.dto.ExportFeatureResponse;
import com.bddtool.domain.model.GherkinFeature;
import com.bddtool.domain.port.FileStoragePort;
import com.bddtool.domain.port.GherkinRepositoryPort;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.Optional;

/**
 * ExportFeatureFileUseCase
 * 
 * 匯出 Feature 為 .feature 檔案的應用層 Use Case。
 * 
 * 遵循六角形架構原則：
 * - 透過 Port 介面與外部世界互動
 * - 不包含業務邏輯（委派給 Domain Layer）
 * - 使用 DTO 作為輸入輸出
 * - 無框架註解
 * 
 * 工作流程：
 * 1. 從 Repository 查詢 Feature
 * 2. 驗證 Feature 是否存在
 * 3. 調用 FileStoragePort 寫入檔案
 * 4. 返回匯出結果（檔案路徑或內容）
 */
public class ExportFeatureFileUseCase {

    private final GherkinRepositoryPort repositoryPort;
    private final FileStoragePort fileStoragePort;
    
    private static final DateTimeFormatter ISO_FORMATTER = 
        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    /**
     * 建構子注入依賴（無 @Autowired）
     * 
     * @param repositoryPort Repository Port 介面
     * @param fileStoragePort File Storage Port 介面
     */
    public ExportFeatureFileUseCase(
        GherkinRepositoryPort repositoryPort,
        FileStoragePort fileStoragePort
    ) {
        this.repositoryPort = Objects.requireNonNull(
            repositoryPort, 
            "GherkinRepositoryPort cannot be null"
        );
        this.fileStoragePort = Objects.requireNonNull(
            fileStoragePort,
            "FileStoragePort cannot be null"
        );
    }

    /**
     * 執行匯出 Feature 檔案的用例
     * 
     * @param featureId Feature ID
     * @param exportPath 匯出路徑（可選，如為 null 則使用預設路徑）
     * @return 匯出結果回應
     */
    public ExportFeatureResponse execute(Long featureId, String exportPath) {
        Objects.requireNonNull(featureId, "Feature ID cannot be null");
        
        try {
            // 1. 查詢 Feature
            Optional<GherkinFeature> featureOpt = repositoryPort.findById(featureId);
            
            if (featureOpt.isEmpty()) {
                return ExportFeatureResponse.failure(
                    featureId,
                    "找不到 ID 為 " + featureId + " 的 Feature",
                    getCurrentTimestamp()
                );
            }
            
            GherkinFeature feature = featureOpt.get();
            
            // 2. 驗證 Feature 是否完整
            if (!feature.isValid()) {
                return ExportFeatureResponse.failure(
                    featureId,
                    "Feature 資料不完整，無法匯出",
                    getCurrentTimestamp()
                );
            }
            
            // 3. 決定匯出路徑
            String actualPath = exportPath != null && !exportPath.isBlank()
                ? exportPath
                : generateDefaultPath(feature);
            
            // 4. 寫入檔案
            var storageResult = fileStoragePort.writeFeatureFile(feature, actualPath);
            
            // 5. 返回成功回應（使用絕對路徑）
            return ExportFeatureResponse.successWithFile(
                feature.getId(),
                feature.getTitle(),
                storageResult.getAbsolutePath(),
                getCurrentTimestamp()
            );
            
        } catch (Exception e) {
            return ExportFeatureResponse.failure(
                featureId,
                "匯出失敗: " + e.getMessage(),
                getCurrentTimestamp()
            );
        }
    }

    /**
     * 執行匯出並返回檔案內容（而非寫入檔案）
     * 
     * @param featureId Feature ID
     * @return 匯出結果回應（包含檔案內容）
     */
    public ExportFeatureResponse executeWithContent(Long featureId) {
        Objects.requireNonNull(featureId, "Feature ID cannot be null");
        
        try {
            // 1. 查詢 Feature
            Optional<GherkinFeature> featureOpt = repositoryPort.findById(featureId);
            
            if (featureOpt.isEmpty()) {
                return ExportFeatureResponse.failure(
                    featureId,
                    "找不到 ID 為 " + featureId + " 的 Feature",
                    getCurrentTimestamp()
                );
            }
            
            GherkinFeature feature = featureOpt.get();
            
            // 2. 驗證 Feature 是否完整
            if (!feature.isValid()) {
                return ExportFeatureResponse.failure(
                    featureId,
                    "Feature 資料不完整，無法匯出",
                    getCurrentTimestamp()
                );
            }
            
            // 3. 生成檔案內容
            String content = fileStoragePort.formatFeature(feature);
            
            // 4. 返回成功回應
            return ExportFeatureResponse.successWithContent(
                feature.getId(),
                feature.getTitle(),
                content,
                getCurrentTimestamp()
            );
            
        } catch (Exception e) {
            return ExportFeatureResponse.failure(
                featureId,
                "生成內容失敗: " + e.getMessage(),
                getCurrentTimestamp()
            );
        }
    }

    /**
     * 生成預設的匯出路徑
     * 
     * @param feature GherkinFeature
     * @return 檔案路徑
     */
    private String generateDefaultPath(GherkinFeature feature) {
        // 使用 FileStoragePort 的 generateFileName 方法生成安全的檔案名稱
        // 如果 FileStoragePort 實作了 generateFileName，使用它
        // 否則使用簡化版本
        String fileName = feature.getTitle()
            .replaceAll("\\s+", "-")  // 空格轉為連字號
            .replaceAll("[^\\p{L}\\p{N}-_]", "");  // 保留字母、數字、連字號、底線（包含中文）
        
        // 如果檔名為空（全是特殊字元），使用 feature ID
        if (fileName.isEmpty()) {
            fileName = "feature-" + feature.getId();
        }
        
        // 如果檔名過長，截斷
        if (fileName.length() > 100) {
            fileName = fileName.substring(0, 100);
        }
        
        return "./features/" + fileName + ".feature";
    }

    /**
     * 獲取當前時間戳（ISO 8601 格式）
     * 
     * @return 時間戳字串
     */
    private String getCurrentTimestamp() {
        return LocalDateTime.now().format(ISO_FORMATTER);
    }
}
