package com.pkb.chat.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 聊天消息请求
 */
@Data
public class ChatMessageRequest {

    /**
     * 消息内容
     */
    @NotBlank(message = "消息内容不能为空")
    private String content;

    /**
     * 会话ID
     */
    private String sessionId;

    /**
     * 模型名称
     */
    @NotBlank(message = "模型名称不能为空")
    private String model;

    /**
     * 消息类型
     */
    @NotNull(message = "消息类型不能为空")
    private String type; // user, assistant

    /**
     * 知识库ID
     */
    private String knowledgeBaseId;
}
