package com.pkb.ai.model;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 文本生成响应
 */
@Data
@AllArgsConstructor
public class TextGenerationResponse {
    
    /**
     * 生成的文本
     */
    private String text;
    
    /**
     * 错误信息
     */
    private String error;
    
    /**
     * 使用情况
     */
    private Usage usage;
    
    @Data
    @AllArgsConstructor
    public static class Usage {
        private Integer promptTokens;
        private Integer completionTokens;
        private Integer totalTokens;
    }
}