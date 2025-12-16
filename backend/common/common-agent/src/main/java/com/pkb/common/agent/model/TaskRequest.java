package com.pkb.common.agent.model;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 任务请求
 */
@Data
public class TaskRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 任务ID
     */
    private String taskId;

    /**
     * 任务类型
     */
    private TaskType taskType;

    /**
     * 任务优先级
     */
    private TaskPriority priority;

    /**
     * 输入数据
     */
    private Object inputData;

    /**
     * 任务参数
     */
    private Map<String, Object> parameters;

    /**
     * 超时时间（毫秒）
     */
    private Long timeout;

    /**
     * 依赖任务ID列表
     */
    private List<String> dependencies;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 创建者
     */
    private String creator;

    /**
     * 任务描述
     */
    private String description;

    /**
     * 回调URL
     */
    private String callbackUrl;

    /**
     * 重试次数
     */
    private Integer retryCount;

    /**
     * 最大重试次数
     */
    private Integer maxRetryCount;
}
