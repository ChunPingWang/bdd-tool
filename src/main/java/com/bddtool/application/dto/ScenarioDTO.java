package com.bddtool.application.dto;

import java.util.List;

/**
 * ScenarioDTO
 * 
 * 用於傳輸 Scenario 資料的 DTO。
 * 包含 Scenario 的基本資訊和步驟。
 */
public record ScenarioDTO(
    /**
     * Scenario ID
     */
    Long id,
    
    /**
     * Scenario 標題
     */
    String title,
    
    /**
     * Scenario 類型（POSITIVE 或 NEGATIVE）
     */
    String type,
    
    /**
     * Given 步驟列表
     */
    List<StepDTO> givenSteps,
    
    /**
     * When 步驟列表
     */
    List<StepDTO> whenSteps,
    
    /**
     * Then 步驟列表
     */
    List<StepDTO> thenSteps,
    
    /**
     * 是否被選中
     */
    boolean selected
) {
    /**
     * 建立未選中的 Scenario DTO
     * 
     * @param id Scenario ID
     * @param title 標題
     * @param type 類型
     * @param givenSteps Given 步驟
     * @param whenSteps When 步驟
     * @param thenSteps Then 步驟
     * @return ScenarioDTO 實例
     */
    public static ScenarioDTO unselected(
        Long id, 
        String title, 
        String type,
        List<StepDTO> givenSteps,
        List<StepDTO> whenSteps,
        List<StepDTO> thenSteps
    ) {
        return new ScenarioDTO(id, title, type, givenSteps, whenSteps, thenSteps, false);
    }
}
