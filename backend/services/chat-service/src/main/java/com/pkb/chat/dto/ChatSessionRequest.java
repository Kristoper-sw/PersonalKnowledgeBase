package com.pkb.chat.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 聊天会话请求
 */
@Data
public class ChatSessionRequest {

    /**
     * 会话标题
     */
    @NotBlank(message = "会话标题不能为空")
    private String title;

    /**
     * 模型名称
     */
    @NotBlank(message = "模型名称不能为空")
    private String model;
}
