package com.pkb.ai.factory;

import com.pkb.ai.client.AIClient;
import com.pkb.ai.client.impl.OpenAIClient;
import com.pkb.ai.client.impl.QwenClient;
import com.pkb.ai.model.AIModel;
import com.pkb.ai.model.AIProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

/**
 * AI服务工厂
 */
@Slf4j
@Component
public class AIServiceFactory {

    private final Map<AIProvider, AIClient> clientMap = new HashMap<>();
    
    public Map<AIProvider, AIClient> getClientMap() {
        return clientMap;
    }
    
    private final OpenAIClient openAIClient;
    private final QwenClient qwenClient;
    
    public AIServiceFactory(OpenAIClient openAIClient, QwenClient qwenClient) {
        this.openAIClient = openAIClient;
        this.qwenClient = qwenClient;
    }

    @PostConstruct
    public void init() {
        // 注册OpenAI客户端
        clientMap.put(AIProvider.OPENAI, openAIClient);
        
        // 注册通义千问客户端
        clientMap.put(AIProvider.ALIBABA_AI, qwenClient);
        
        log.info("AI服务工厂初始化完成，支持的提供商: {}", clientMap.keySet());
    }

    /**
     * 获取AI客户端
     *
     * @param provider AI提供商
     * @return AI客户端
     */
    public AIClient getClient(AIProvider provider) {
        AIClient client = clientMap.get(provider);
        if (client == null) {
            throw new IllegalArgumentException("不支持的AI提供商: " + provider);
        }
        return client;
    }

    /**
     * 根据模型获取AI客户端
     *
     * @param model AI模型
     * @return AI客户端
     */
    public AIClient getClientByModel(AIModel model) {
        return getClient(model.getProvider());
    }

    /**
     * 获取默认AI客户端
     *
     * @return 默认AI客户端
     */
    public AIClient getDefaultClient() {
        // 优先使用国内的通义千问，如果不可用则使用OpenAI
        if (isProviderSupported(AIProvider.ALIBABA_AI) && getClient(AIProvider.ALIBABA_AI).isAvailable()) {
            return getClient(AIProvider.ALIBABA_AI);
        } else if (isProviderSupported(AIProvider.OPENAI) && getClient(AIProvider.OPENAI).isAvailable()) {
            return getClient(AIProvider.OPENAI);
        } else {
            throw new IllegalStateException("没有可用的AI提供商");
        }
    }

    /**
     * 检查提供商是否支持
     *
     * @param provider AI提供商
     * @return 是否支持
     */
    public boolean isProviderSupported(AIProvider provider) {
        return clientMap.containsKey(provider);
    }

    /**
     * 获取所有支持的提供商
     *
     * @return 提供商列表
     */
    public AIProvider[] getSupportedProviders() {
        return clientMap.keySet().toArray(new AIProvider[0]);
    }
}
