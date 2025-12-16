package com.pkb.ai.model;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/**
 * 文本嵌入响应
 */
@Data
@AllArgsConstructor
public class TextEmbeddingResponse {
    
    /**
     * 嵌入向量
     */
    private List<Double> embedding;
    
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
        private Integer totalTokens;
    }
}