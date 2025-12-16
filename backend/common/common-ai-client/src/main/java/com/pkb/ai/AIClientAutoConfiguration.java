package com.pkb.ai;

import com.pkb.ai.client.AIClient;
import com.pkb.ai.client.impl.OpenAIClient;
import com.pkb.ai.client.impl.QwenClient;
import com.pkb.ai.factory.AIServiceFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * AI客户端自动配置
 * 提供统一的AI服务配置
 */
@Configuration
public class AIClientAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public OpenAIClient openAIClient() {
        return new OpenAIClient();
    }

    @Bean
    @ConditionalOnMissingBean
    public QwenClient qwenClient() {
        return new QwenClient();
    }

    @Bean
    @ConditionalOnMissingBean
    public AIServiceFactory aiServiceFactory(OpenAIClient openAIClient, QwenClient qwenClient) {
        return new AIServiceFactory(openAIClient, qwenClient);
    }
}
