package com.bddtool.application.dto;

/**
 * ExportFeatureResponse DTO
 * 
 * 用於返回匯出 Feature 檔案的結果。
 * 遵循六角形架構原則，此 DTO 用於 Application Layer。
 */
public record ExportFeatureResponse(
    /**
     * Feature ID
     */
    Long featureId,
    
    /**
     * Feature 標題
     */
    String featureTitle,
    
    /**
     * 匯出的檔案路徑
     */
    String filePath,
    
    /**
     * 檔案內容（可選）
     * 如果需要直接返回內容而非檔案路徑
     */
    String fileContent,
    
    /**
     * 匯出狀態
     */
    String status,
    
    /**
     * 訊息
     */
    String message,
    
    /**
     * 時間戳
     */
    String timestamp
) {
    /**
     * 建立成功匯出檔案的回應
     * 
     * @param featureId Feature ID
     * @param featureTitle Feature 標題
     * @param filePath 檔案路徑
     * @param timestamp 時間戳
     * @return ExportFeatureResponse 實例
     */
    public static ExportFeatureResponse successWithFile(
        Long featureId,
        String featureTitle,
        String filePath,
        String timestamp
    ) {
        return new ExportFeatureResponse(
            featureId,
            featureTitle,
            filePath,
            null,
            "SUCCESS",
            "成功匯出 Feature 檔案: " + filePath,
            timestamp
        );
    }
    
    /**
     * 建立成功返回檔案內容的回應
     * 
     * @param featureId Feature ID
     * @param featureTitle Feature 標題
     * @param fileContent 檔案內容
     * @param timestamp 時間戳
     * @return ExportFeatureResponse 實例
     */
    public static ExportFeatureResponse successWithContent(
        Long featureId,
        String featureTitle,
        String fileContent,
        String timestamp
    ) {
        return new ExportFeatureResponse(
            featureId,
            featureTitle,
            null,
            fileContent,
            "SUCCESS",
            "成功生成 Feature 內容",
            timestamp
        );
    }
    
    /**
     * 建立失敗的回應
     * 
     * @param featureId Feature ID
     * @param message 錯誤訊息
     * @param timestamp 時間戳
     * @return ExportFeatureResponse 實例
     */
    public static ExportFeatureResponse failure(
        Long featureId,
        String message,
        String timestamp
    ) {
        return new ExportFeatureResponse(
            featureId,
            null,
            null,
            null,
            "FAILED",
            message,
            timestamp
        );
    }
}
