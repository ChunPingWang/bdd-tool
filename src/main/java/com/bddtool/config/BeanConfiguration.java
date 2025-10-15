package com.bddtool.config;

import com.bddtool.application.usecase.*;
import com.bddtool.domain.port.FileStoragePort;
import com.bddtool.domain.port.GherkinRepositoryPort;
import com.bddtool.domain.port.LLMPort;
import com.bddtool.domain.service.GherkinGenerationService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * BeanConfiguration
 * 
 * Spring Boot 配置類別，負責註冊 Use Case beans。
 * 這是連接 Application Layer 和 Adapter Layer 的橋樑。
 * 
 * 職責：
 * 1. 註冊所有 Use Case beans
 * 2. 配置依賴注入
 * 3. 確保六角形架構的依賴方向正確
 * 
 * 注意：
 * - Use Case 本身沒有 @Service 註解（遵循六角形架構）
 * - 在此處手動註冊為 Spring beans
 * - Adapter 的實作會自動被 Spring 掃描（有 @Component 等註解）
 */
@Configuration
public class BeanConfiguration {

    /**
     * 註冊 GenerateGherkinUseCase bean
     * 
     * 此 Use Case 負責生成 Gherkin 場景預覽。
     * 
     * @param llmPort LLM Port 介面（由 Adapter 提供）
     * @param generationService Gherkin 生成服務（由 Domain 提供）
     * @return GenerateGherkinUseCase 實例
     */
    @Bean
    public GenerateGherkinUseCase generateGherkinUseCase(
        LLMPort llmPort,
        GherkinGenerationService generationService
    ) {
        return new GenerateGherkinUseCase(llmPort, generationService);
    }

    /**
     * 註冊 SaveSelectedScenariosUseCase bean
     * 
     * 此 Use Case 負責儲存使用者選定的場景。
     * 
     * @param repositoryPort Repository Port 介面（由 Adapter 提供）
     * @return SaveSelectedScenariosUseCase 實例
     */
    @Bean
    public SaveSelectedScenariosUseCase saveSelectedScenariosUseCase(
        GherkinRepositoryPort repositoryPort
    ) {
        return new SaveSelectedScenariosUseCase(repositoryPort);
    }

    /**
     * 註冊 ExportFeatureFileUseCase bean
     * 
     * 此 Use Case 負責匯出 Feature 為 .feature 檔案。
     * 
     * @param repositoryPort Repository Port 介面（由 Adapter 提供）
     * @param fileStoragePort File Storage Port 介面（由 Adapter 提供）
     * @return ExportFeatureFileUseCase 實例
     */
    @Bean
    public ExportFeatureFileUseCase exportFeatureFileUseCase(
        GherkinRepositoryPort repositoryPort,
        FileStoragePort fileStoragePort
    ) {
        return new ExportFeatureFileUseCase(repositoryPort, fileStoragePort);
    }

    /**
     * 註冊 ListFeaturesUseCase bean
     * 
     * 此 Use Case 負責列出所有已儲存的 Features。
     * 
     * @param repositoryPort Repository Port 介面（由 Adapter 提供）
     * @return ListFeaturesUseCase 實例
     */
    @Bean
    public ListFeaturesUseCase listFeaturesUseCase(
        GherkinRepositoryPort repositoryPort
    ) {
        return new ListFeaturesUseCase(repositoryPort);
    }

    /**
     * 註冊 GetFeatureDetailUseCase bean
     * 
     * 此 Use Case 負責獲取特定 Feature 的詳細資訊。
     * 
     * @param repositoryPort Repository Port 介面（由 Adapter 提供）
     * @return GetFeatureDetailUseCase 實例
     */
    @Bean
    public GetFeatureDetailUseCase getFeatureDetailUseCase(
        GherkinRepositoryPort repositoryPort
    ) {
        return new GetFeatureDetailUseCase(repositoryPort);
    }

    /**
     * 配置訊息
     * 
     * 在應用程式啟動時輸出配置資訊（可選）
     */
    // @PostConstruct
    // public void logConfiguration() {
    //     log.info("BDD Tool Use Cases 配置完成");
    //     log.info("- GenerateGherkinUseCase");
    //     log.info("- SaveSelectedScenariosUseCase");
    //     log.info("- ExportFeatureFileUseCase");
    //     log.info("- ListFeaturesUseCase");
    //     log.info("- GetFeatureDetailUseCase");
    // }
}
