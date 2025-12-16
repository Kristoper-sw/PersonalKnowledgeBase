package com.pkb.chat.entity;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 聊天消息实体
 */
@Data
public class ChatMessage {

    /**
     * 消息ID
     */
    private String id;

    /**
     * 会话ID
     */
    private String sessionId;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 消息类型
     */
    private String type; // user, assistant

    /**
     * 模型名称
     */
    private String model;

    /**
     * 来源信息
     */
    private List<Source> sources;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 来源信息
     */
    @Data
    public static class Source {
        private String id;
        private String title;
        private String snippet;
        private String url;
        private Double score;
    }
}
