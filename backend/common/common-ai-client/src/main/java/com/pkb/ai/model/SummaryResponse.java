package com.pkb.ai.model;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 摘要响应
 */
@Data
@AllArgsConstructor
public class SummaryResponse {
    
    /**
     * 摘要内容
     */
    private String summary;
    
    /**
     * 错误信息
     */
    private String error;
}