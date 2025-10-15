package com.bddtool.adapter.out.filestorage;

import com.bddtool.domain.model.*;

import java.util.List;

/**
 * GherkinFormatter
 * 
 * 將 Domain Model 轉換成標準 Gherkin 語法的格式化器。
 * 負責處理縮排、關鍵字、換行等格式化細節。
 * 
 * Gherkin 語法規則：
 * - Feature: 標題
 * - Background: 共同前置條件
 * - Scenario: 測試場景
 * - Given/When/Then/And/But: 測試步驟
 * - Examples: 資料表（Scenario Outline）
 * 
 * 職責：
 * 1. 格式化 GherkinFeature 為標準 .feature 檔案內容
 * 2. 處理縮排（2 空格）
 * 3. 正確排列 Gherkin 關鍵字
 * 4. 格式化 Examples 資料表
 */
public class GherkinFormatter {

    private static final String INDENT = "  ";
    private static final String DOUBLE_INDENT = "    ";

    /**
     * 格式化 GherkinFeature 為 Gherkin 語法字串
     * 
     * @param feature GherkinFeature
     * @return Gherkin 格式的字串
     */
    public String format(GherkinFeature feature) {
        if (feature == null) {
            throw new IllegalArgumentException("Feature cannot be null");
        }

        StringBuilder sb = new StringBuilder();

        // Feature 標題和描述
        sb.append("Feature: ").append(feature.getTitle()).append("\n");
        
        if (feature.getDescription() != null && !feature.getDescription().isBlank()) {
            sb.append(INDENT).append(feature.getDescription()).append("\n");
        }
        
        sb.append("\n");

        // Background（如果有）
        if (feature.getBackground() != null && !feature.getBackground().getGivenSteps().isEmpty()) {
            sb.append(INDENT).append("Background:").append("\n");
            formatSteps(sb, feature.getBackground().getGivenSteps(), DOUBLE_INDENT);
            sb.append("\n");
        }

        // Scenarios
        if (feature.getScenarios() != null) {
            for (Scenario scenario : feature.getScenarios()) {
                formatScenario(sb, scenario);
                sb.append("\n");
            }
        }

        return sb.toString();
    }

    /**
     * 格式化 Scenario
     * 
     * @param sb StringBuilder
     * @param scenario Scenario
     */
    private void formatScenario(StringBuilder sb, Scenario scenario) {
        if (scenario instanceof ScenarioOutline) {
            sb.append(INDENT).append("Scenario Outline: ");
        } else {
            sb.append(INDENT).append("Scenario: ");
        }
        
        sb.append(scenario.getTitle()).append("\n");

        // Given 步驟
        if (scenario.getGivenSteps() != null && !scenario.getGivenSteps().isEmpty()) {
            formatSteps(sb, scenario.getGivenSteps(), DOUBLE_INDENT);
        }

        // When 步驟
        if (scenario.getWhenSteps() != null && !scenario.getWhenSteps().isEmpty()) {
            formatSteps(sb, scenario.getWhenSteps(), DOUBLE_INDENT);
        }

        // Then 步驟
        if (scenario.getThenSteps() != null && !scenario.getThenSteps().isEmpty()) {
            formatSteps(sb, scenario.getThenSteps(), DOUBLE_INDENT);
        }

        // Examples（如果是 Scenario Outline）
        if (scenario instanceof ScenarioOutline outline) {
            if (outline.getExamples() != null && !outline.getExamples().isEmpty()) {
                sb.append("\n").append(DOUBLE_INDENT).append("Examples:").append("\n");
                formatExamples(sb, outline.getExamples());
            }
        }
    }

    /**
     * 格式化步驟列表
     * 
     * @param sb StringBuilder
     * @param steps 步驟列表
     * @param indent 縮排
     */
    private void formatSteps(StringBuilder sb, List<Step> steps, String indent) {
        for (Step step : steps) {
            sb.append(indent)
              .append(step.getType().getKeyword())
              .append(" ")
              .append(step.getDescription())
              .append("\n");
        }
    }

    /**
     * 格式化 Examples 資料表
     * 
     * @param sb StringBuilder
     * @param examples Examples 資料
     */
    private void formatExamples(StringBuilder sb, ScenarioOutline.Examples examples) {
        if (examples.isEmpty()) {
            return;
        }

        List<String> headers = examples.getHeaders();
        List<java.util.Map<String, String>> rows = examples.getRows();

        // 標題行
        sb.append(DOUBLE_INDENT).append(INDENT);
        sb.append("| ");
        for (String header : headers) {
            sb.append(header).append(" | ");
        }
        sb.append("\n");

        // 資料行
        for (java.util.Map<String, String> row : rows) {
            sb.append(DOUBLE_INDENT).append(INDENT);
            sb.append("| ");
            for (String header : headers) {
                String value = row.getOrDefault(header, "");
                sb.append(value).append(" | ");
            }
            sb.append("\n");
        }
    }
}
