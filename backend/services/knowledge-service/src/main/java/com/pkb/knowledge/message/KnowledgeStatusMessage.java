package com.pkb.knowledge.message;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 知识处理状态消息
 * 用于通知前端处理状态更新
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KnowledgeStatusMessage {

    /**
     * 知识ID
     */
    private Long knowledgeId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 处理状态
     */
    private String status;

    /**
     * 当前步骤
     */
    private String currentStep;

    /**
     * 进度百分比 (0-100)
     */
    private Integer progress;

    /**
     * 处理结果
     */
    private String result;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 预计完成时间
     */
    private LocalDateTime estimatedCompletionTime;
}
