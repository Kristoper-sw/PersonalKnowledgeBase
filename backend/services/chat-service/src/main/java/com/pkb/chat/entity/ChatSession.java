package com.pkb.chat.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 聊天会话实体
 */
@Data
public class ChatSession {

    /**
     * 会话ID
     */
    private String id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 会话标题
     */
    private String title;

    /**
     * 模型名称
     */
    private String model;

    /**
     * 消息数量
     */
    private Integer messageCount;

    /**
     * 最后消息
     */
    private String lastMessage;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
