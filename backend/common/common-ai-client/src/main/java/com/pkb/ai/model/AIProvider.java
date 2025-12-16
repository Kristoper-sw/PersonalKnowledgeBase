package com.pkb.ai.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * AI提供商枚举
 */
@Getter
@AllArgsConstructor
public enum AIProvider {

    /**
     * OpenAI
     */
    OPENAI("openai", "OpenAI", "https://api.openai.com"),

    /**
     * Azure OpenAI
     */
    AZURE_AI("azure", "Azure OpenAI", "https://your-resource.openai.azure.com"),

    /**
     * 百度文心一言
     */
    BAIDU_AI("baidu", "百度文心一言", "https://aip.baidubce.com"),

    /**
     * 阿里通义千问
     */
    ALIBABA_AI("alibaba", "阿里通义千问", "https://dashscope.aliyuncs.com"),

    /**
     * 讯飞星火
     */
    XUNFEI_AI("xunfei", "讯飞星火", "https://spark-api.xf-yun.com");

    private final String code;
    private final String name;
    private final String baseUrl;
}
