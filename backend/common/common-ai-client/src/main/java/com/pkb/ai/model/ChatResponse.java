package com.pkb.ai.model;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 聊天响应
 */
@Data
@AllArgsConstructor
public class ChatResponse {
    
    /**
     * 回复内容
     */
    private String content;
    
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