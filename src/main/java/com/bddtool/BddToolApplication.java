package com.bddtool;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * BddToolApplication
 * 
 * BDD Tool 的 Spring Boot 主程式入口。
 * 
 * 這是一個基於六角形架構的 Gherkin 場景生成工具，提供以下核心功能：
 * 1. 使用 LLM (ChatGPT) 生成 Gherkin 場景
 * 2. 儲存和管理 Features 和 Scenarios
 * 3. 匯出為標準 .feature 檔案
 * 
 * 架構層級：
 * - Domain Layer: 純業務邏輯，無框架依賴
 * - Application Layer: Use Cases，透過 Port 介面協調
 * - Adapter Layer: 外部整合（REST API, Database, LLM）
 * 
 * @author BDD Tool Team
 * @version 0.1.0-SNAPSHOT
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class BddToolApplication {

    /**
     * 應用程式主入口
     * 
     * @param args 命令列參數
     */
    public static void main(String[] args) {
        SpringApplication.run(BddToolApplication.class, args);
    }
}
