package com.pkb.common.agent.model;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 任务执行结果
 */
@Data
public class TaskResult implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 任务ID
     */
    private String taskId;

    /**
     * 任务状态
     */
    private TaskStatus status;

    /**
     * 执行结果
     */
    private Object result;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 执行时间（毫秒）
     */
    private Long executionTime;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * 执行Agent ID
     */
    private String agentId;

    /**
     * 重试次数
     */
    private Integer retryCount;

    /**
     * 任务元数据
     */
    private Object metadata;

    public TaskResult() {
    }

    public TaskResult(String taskId, TaskStatus status) {
        this.taskId = taskId;
        this.status = status;
    }

    public TaskResult(String taskId, TaskStatus status, Object result) {
        this.taskId = taskId;
        this.status = status;
        this.result = result;
    }

    public TaskResult(String taskId, TaskStatus status, String errorMessage) {
        this.taskId = taskId;
        this.status = status;
        this.errorMessage = errorMessage;
    }
}
