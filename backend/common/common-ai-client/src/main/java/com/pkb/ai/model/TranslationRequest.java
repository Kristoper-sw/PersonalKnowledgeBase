package com.pkb.ai.model;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 翻译请求
 */
@Data
public class TranslationRequest {

    /**
     * 模型ID
     */
    @NotBlank(message = "模型ID不能为空")
    private String model;

    /**
     * 待翻译的文本
     */
    @NotBlank(message = "待翻译文本不能为空")
    private String text;

    /**
     * 源语言
     */
    private String sourceLanguage = "auto";

    /**
     * 目标语言
     */
    @NotBlank(message = "目标语言不能为空")
    private String targetLanguage;

    /**
     * 温度参数
     */
    private Double temperature = 0.3;

    /**
     * 用户标识
     */
    private String user;
}
