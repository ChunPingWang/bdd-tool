package com.bddtool.application.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * SaveScenariosRequest DTO
 * 
 * 用於接收儲存選定場景的請求參數。
 * 遵循六角形架構原則，此 DTO 用於 Application Layer。
 * 
 * 支援兩種使用模式：
 * 1. 更新現有 Feature：提供 featureId + selectedScenarioIds（使用場景 ID 選擇）
 * 2. 創建新 Feature：提供 featureTitle + scenarios + selectedScenarioIndices（使用索引選擇）
 */
public record SaveScenariosRequest(
    /**
     * Feature ID
     * 如果是更新現有 Feature，此欄位必須提供
     * 如果是創建新 Feature，此欄位為 null
     */
    Long featureId,
    
    /**
     * Feature 標題
     * 如果 featureId 為 null（創建新 Feature），此欄位必須提供
     */
    String featureTitle,
    
    /**
     * Feature 描述
     */
    String featureDescription,
    
    /**
     * 完整的場景資料列表
     * 用於創建新 Feature 時傳入所有場景
     * 如果 featureId 不為 null，此欄位會被忽略
     */
    List<ScenarioDTO> scenarios,
    
    /**
     * 選中的場景索引列表（基於 scenarios 列表）
     * 用於創建新 Feature 時指定要儲存哪些場景
     * 例如：[0, 2, 4] 表示選擇第 0、2、4 個場景
     */
    List<Integer> selectedScenarioIndices,
    
    /**
     * 選中的 Scenario IDs（基於資料庫中的 ID）
     * 用於更新現有 Feature 時指定要選中哪些場景
     * 例如：[1, 3, 5] 表示選擇 ID 為 1、3、5 的場景
     */
    List<Long> selectedScenarioIds,
    
    /**
     * 是否包含 Background
     */
    Boolean includeBackground,
    
    /**
     * Background 步驟
     * 如果 includeBackground 為 true，此欄位應提供
     */
    List<StepDTO> backgroundSteps
) {
    /**
     * 緊湊構造函數，提供驗證
     */
    public SaveScenariosRequest {
        // 模式 1：更新現有 Feature（使用 featureId + selectedScenarioIds）
        // 模式 2：創建新 Feature（使用 featureTitle + scenarios + selectedScenarioIndices）
        
        if (featureId != null) {
            // 模式 1：更新現有 Feature
            if (selectedScenarioIds == null || selectedScenarioIds.isEmpty()) {
                throw new IllegalArgumentException("更新現有 Feature 時必須提供 selectedScenarioIds");
            }
        } else {
            // 模式 2：創建新 Feature
            if (featureTitle == null || featureTitle.isBlank()) {
                throw new IllegalArgumentException("創建新 Feature 時必須提供 featureTitle");
            }
            
            if (scenarios == null || scenarios.isEmpty()) {
                throw new IllegalArgumentException("創建新 Feature 時必須提供 scenarios");
            }
            
            if (selectedScenarioIndices == null || selectedScenarioIndices.isEmpty()) {
                throw new IllegalArgumentException("創建新 Feature 時必須提供 selectedScenarioIndices");
            }
            
            // 驗證索引範圍
            for (Integer index : selectedScenarioIndices) {
                if (index < 0 || index >= scenarios.size()) {
                    throw new IllegalArgumentException(
                        "場景索引 " + index + " 超出範圍，有效範圍: 0 到 " + (scenarios.size() - 1)
                    );
                }
            }
        }
        
        if (includeBackground == null) {
            includeBackground = false;
        }
        
        if (includeBackground && (backgroundSteps == null || backgroundSteps.isEmpty())) {
            throw new IllegalArgumentException("啟用 Background 時必須提供步驟");
        }
    }
    
    /**
     * 建立新 Feature 的儲存請求（使用索引選擇場景）
     * 
     * @param featureTitle Feature 標題
     * @param featureDescription Feature 描述
     * @param scenarios 所有場景資料
     * @param selectedIndices 選中的場景索引
     * @return SaveScenariosRequest 實例
     */
    public static SaveScenariosRequest newFeature(
        String featureTitle,
        String featureDescription,
        List<ScenarioDTO> scenarios,
        List<Integer> selectedIndices
    ) {
        return new SaveScenariosRequest(
            null,
            featureTitle,
            featureDescription,
            scenarios,
            selectedIndices,
            null,
            false,
            null
        );
    }
    
    /**
     * 建立新 Feature 的儲存請求（包含 Background）
     * 
     * @param featureTitle Feature 標題
     * @param featureDescription Feature 描述
     * @param scenarios 所有場景資料
     * @param selectedIndices 選中的場景索引
     * @param backgroundSteps Background 步驟
     * @return SaveScenariosRequest 實例
     */
    public static SaveScenariosRequest newFeatureWithBackground(
        String featureTitle,
        String featureDescription,
        List<ScenarioDTO> scenarios,
        List<Integer> selectedIndices,
        List<StepDTO> backgroundSteps
    ) {
        return new SaveScenariosRequest(
            null,
            featureTitle,
            featureDescription,
            scenarios,
            selectedIndices,
            null,
            true,
            backgroundSteps
        );
    }
    
    /**
     * 建立更新現有 Feature 的請求（使用 ID 選擇場景）
     * 
     * @param featureId Feature ID
     * @param selectedScenarioIds 選中的 Scenario IDs
     * @return SaveScenariosRequest 實例
     */
    public static SaveScenariosRequest updateFeature(
        Long featureId,
        List<Long> selectedScenarioIds
    ) {
        return new SaveScenariosRequest(
            featureId,
            null,
            null,
            null,
            null,
            selectedScenarioIds,
            false,
            null
        );
    }
    
    /**
     * 判斷是否為創建新 Feature 模式
     * 
     * @return true 如果是創建新 Feature
     */
    public boolean isNewFeatureMode() {
        return featureId == null;
    }
    
    /**
     * 判斷是否為更新現有 Feature 模式
     * 
     * @return true 如果是更新現有 Feature
     */
    public boolean isUpdateFeatureMode() {
        return featureId != null;
    }
}
