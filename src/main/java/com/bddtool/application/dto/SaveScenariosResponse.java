package com.bddtool.application.dto;

/**
 * SaveScenariosResponse DTO
 * 
 * 用於返回儲存場景的結果。
 */
public record SaveScenariosResponse(
    /**
     * 儲存後的 Feature ID
     */
    Long featureId,
    
    /**
     * Feature 標題
     */
    String featureTitle,
    
    /**
     * 儲存的 Scenario 數量
     */
    int savedScenarioCount,
    
    /**
     * 儲存狀態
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
     * 建立成功的回應
     * 
     * @param featureId Feature ID
     * @param featureTitle Feature 標題
     * @param savedScenarioCount 儲存的場景數
     * @param timestamp 時間戳
     * @return SaveScenariosResponse 實例
     */
    public static SaveScenariosResponse success(
        Long featureId,
        String featureTitle,
        int savedScenarioCount,
        String timestamp
    ) {
        return new SaveScenariosResponse(
            featureId,
            featureTitle,
            savedScenarioCount,
            "SUCCESS",
            "成功儲存 " + savedScenarioCount + " 個場景",
            timestamp
        );
    }
    
    /**
     * 建立失敗的回應
     * 
     * @param message 錯誤訊息
     * @param timestamp 時間戳
     * @return SaveScenariosResponse 實例
     */
    public static SaveScenariosResponse failure(String message, String timestamp) {
        return new SaveScenariosResponse(
            null,
            null,
            0,
            "FAILED",
            message,
            timestamp
        );
    }
}
