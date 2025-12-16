package com.pkb.ai.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 文本嵌入请求
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TextEmbeddingRequest {
    
    /**
     * 模型ID
     */
    @NotBlank(message = "模型ID不能为空")
    private String model;
    
    /**
     * 输入文本
     */
    @NotBlank(message = "输入文本不能为空")
    private String text;
}