package com.pkb.ai.model;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 翻译响应
 */
@Data
@AllArgsConstructor
public class TranslationResponse {
    
    /**
     * 翻译结果
     */
    private String translation;
    
    /**
     * 错误信息
     */
    private String error;
}