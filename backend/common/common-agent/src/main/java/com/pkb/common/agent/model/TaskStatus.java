package com.pkb.common.agent.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 任务状态枚举
 */
@Getter
@AllArgsConstructor
public enum TaskStatus {

    /**
     * 待分配
     */
    PENDING("pending", "待分配"),

    /**
     * 已分配
     */
    ASSIGNED("assigned", "已分配"),

    /**
     * 执行中
     */
    RUNNING("running", "执行中"),

    /**
     * 执行成功
     */
    SUCCESS("success", "执行成功"),

    /**
     * 执行失败
     */
    FAILED("failed", "执行失败"),

    /**
     * 已取消
     */
    CANCELLED("cancelled", "已取消"),

    /**
     * 超时
     */
    TIMEOUT("timeout", "超时"),

    /**
     * 重试中
     */
    RETRYING("retrying", "重试中");

    private final String code;
    private final String description;
}
