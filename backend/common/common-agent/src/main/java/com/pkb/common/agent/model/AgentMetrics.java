package com.pkb.common.agent.model;

import lombok.Data;

import java.io.Serializable;

/**
 * Agent性能指标
 */
@Data
public class AgentMetrics implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 任务总数
     */
    private Long totalTasks;

    /**
     * 成功任务数
     */
    private Long successTasks;

    /**
     * 失败任务数
     */
    private Long failedTasks;

    /**
     * 成功率
     */
    private Double successRate;

    /**
     * 平均响应时间（毫秒）
     */
    private Double avgResponseTime;

    /**
     * 最大响应时间（毫秒）
     */
    private Long maxResponseTime;

    /**
     * 最小响应时间（毫秒）
     */
    private Long minResponseTime;

    /**
     * CPU使用率
     */
    private Double cpuUsage;

    /**
     * 内存使用率
     */
    private Double memoryUsage;

    /**
     * 当前任务数
     */
    private Integer currentTasks;

    /**
     * 最大并发任务数
     */
    private Integer maxConcurrentTasks;

    /**
     * 计算成功率
     */
    public void calculateSuccessRate() {
        if (totalTasks != null && totalTasks > 0) {
            this.successRate = (double) successTasks / totalTasks * 100;
        } else {
            this.successRate = 0.0;
        }
    }
}
