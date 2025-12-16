package com.pkb.knowledge.message;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 知识处理消息
 * 用于RocketMQ异步处理文档分析任务
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KnowledgeProcessingMessage {

    /**
     * 知识ID
     */
    private Long knowledgeId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 文档标题
     */
    private String title;

    /**
     * 文档内容
     */
    private String content;

    /**
     * 文件类型
     */
    private String fileType;

    /**
     * 文件路径
     */
    private String filePath;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 消息创建时间
     */
    private LocalDateTime createTime;

    /**
     * 重试次数
     */
    private Integer retryCount;

    /**
     * 消息优先级
     */
    private Integer priority;

    /**
     * 处理超时时间（分钟）
     */
    private Integer timeoutMinutes;
}
