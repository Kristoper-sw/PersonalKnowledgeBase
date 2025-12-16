package com.pkb.ai.model;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/**
 * 分类响应
 */
@Data
@AllArgsConstructor
public class ClassificationResponse {
    
    /**
     * 分类结果
     */
    private List<Classification> classifications;
    
    /**
     * 错误信息
     */
    private String error;
    
    @Data
    @AllArgsConstructor
    public static class Classification {
        private String label;
        private Double confidence;
    }
}