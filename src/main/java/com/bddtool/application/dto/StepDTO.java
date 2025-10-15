package com.bddtool.application.dto;

/**
 * StepDTO
 * 
 * 用於傳輸 Step 資料的 DTO。
 */
public record StepDTO(
    /**
     * 步驟類型（GIVEN, WHEN, THEN, AND, BUT）
     */
    String type,
    
    /**
     * 步驟描述
     */
    String description
) {
    /**
     * 建立 Given 步驟
     * 
     * @param description 步驟描述
     * @return StepDTO 實例
     */
    public static StepDTO given(String description) {
        return new StepDTO("GIVEN", description);
    }
    
    /**
     * 建立 When 步驟
     * 
     * @param description 步驟描述
     * @return StepDTO 實例
     */
    public static StepDTO when(String description) {
        return new StepDTO("WHEN", description);
    }
    
    /**
     * 建立 Then 步驟
     * 
     * @param description 步驟描述
     * @return StepDTO 實例
     */
    public static StepDTO then(String description) {
        return new StepDTO("THEN", description);
    }
}
