package com.pkb.common.agent.model;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Agent信息
 */
@Data
public class AgentInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Agent ID
     */
    private String agentId;

    /**
     * Agent名称
     */
    private String name;

    /**
     * Agent类型
     */
    private AgentType type;

    /**
     * Agent状态
     */
    private AgentStatus status;

    /**
     * Agent描述
     */
    private String description;

    /**
     * 支持的任务类型
     */
    private List<TaskType> supportedTaskTypes;

    /**
     * Agent能力
     */
    private Map<String, Object> capabilities;

    /**
     * 性能指标
     */
    private AgentMetrics metrics;

    /**
     * 注册时间
     */
    private LocalDateTime registerTime;

    /**
     * 最后心跳时间
     */
    private LocalDateTime lastHeartbeat;

    /**
     * Agent配置
     */
    private Map<String, Object> config;

    /**
     * 转换为Map
     */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("agentId", agentId);
        map.put("name", name);
        map.put("type", type);
        map.put("status", status);
        map.put("description", description);
        map.put("supportedTaskTypes", supportedTaskTypes);
        map.put("capabilities", capabilities);
        map.put("metrics", metrics);
        map.put("registerTime", registerTime);
        map.put("lastHeartbeat", lastHeartbeat);
        map.put("config", config);
        return map;
    }
}
