package com.bddtool.config;

import com.bddtool.adapter.out.llm.ChatGPTAdapter;
import com.bddtool.adapter.out.llm.MockLLMAdapter;
import com.bddtool.domain.port.LLMPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * LLMConfig
 * 
 * LLM (Large Language Model) 配置類別。
 * 根據 application.yml 中的配置決定使用哪個 LLM Adapter。
 * 
 * 支援的 LLM Provider：
 * - mock: MockLLMAdapter（開發/測試環境）
 * - openai: ChatGPTAdapter（生產環境）
 * 
 * 職責：
 * 1. 根據配置註冊正確的 LLM Adapter
 * 2. 提供 LLM 配置參數
 * 3. 確保只有一個 LLMPort bean 被註冊
 * 
 * 使用方式：
 * ```yaml
 * llm:
 *   provider: mock  # 或 openai
 *   mock:
 *     enabled: true
 *     delay-ms: 500
 *     scenario-count: 5
 *   openai:
 *     api-key: ${OPENAI_API_KEY}
 *     model: gpt-4
 * ```
 */
@Configuration
public class LLMConfig {

    @Value("${llm.provider:mock}")
    private String llmProvider;

    @Value("${llm.mock.delay-ms:500}")
    private int mockDelayMs;

    @Value("${llm.mock.scenario-count:5}")
    private int mockScenarioCount;

    /**
     * 註冊 Mock LLM Adapter
     * 
     * 當 llm.provider=mock 時啟用。
     * 用於開發和測試環境，不需要真實的 API Key。
     * 
     * @return MockLLMAdapter 實例
     */
    @Bean
    @Primary
    @ConditionalOnProperty(name = "llm.provider", havingValue = "mock", matchIfMissing = true)
    public LLMPort mockLLMAdapter() {
        return new MockLLMAdapter(mockDelayMs, mockScenarioCount);
    }

    /**
     * 註冊 ChatGPT Adapter
     * 
     * 當 llm.provider=openai 時啟用。
     * 需要配置 OpenAI API Key。
     * 
     * 注意：ChatGPTAdapter 已經有 @Component 註解，
     * 但透過 @ConditionalOnProperty 控制是否啟用。
     * 
     * 這裡不需要額外的 @Bean，ChatGPTAdapter 會被自動掃描。
     * 只要移除 @Component 或添加條件即可。
     */
    // ChatGPTAdapter 會在 llm.provider=openai 時自動啟用（需要修改 ChatGPTAdapter）
}
