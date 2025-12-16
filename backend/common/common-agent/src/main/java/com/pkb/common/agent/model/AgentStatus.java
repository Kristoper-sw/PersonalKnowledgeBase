package com.pkb.common.agent.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Agent状态枚举
 */
@Getter
@AllArgsConstructor
public enum AgentStatus {

    /**
     * 在线
     */
    ONLINE("online", "在线"),

    /**
     * 离线
     */
    OFFLINE("offline", "离线"),

    /**
     * 忙碌
     */
    BUSY("busy", "忙碌"),

    /**
     * 空闲
     */
    IDLE("idle", "空闲"),

    /**
     * 错误
     */
    ERROR("error", "错误"),

    /**
     * 维护中
     */
    MAINTENANCE("maintenance", "维护中");

    private final String code;
    private final String description;
}
