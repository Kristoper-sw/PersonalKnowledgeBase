package com.pkb.common.agent.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 任务优先级枚举
 */
@Getter
@AllArgsConstructor
public enum TaskPriority {

    /**
     * 低优先级
     */
    LOW(1, "低优先级"),

    /**
     * 普通优先级
     */
    NORMAL(2, "普通优先级"),

    /**
     * 高优先级
     */
    HIGH(3, "高优先级"),

    /**
     * 紧急优先级
     */
    URGENT(4, "紧急优先级"),

    /**
     * 最高优先级
     */
    CRITICAL(5, "最高优先级");

    private final Integer level;
    private final String description;
}
