package com.pkb.common.agent.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Agent类型枚举
 */
@Getter
@AllArgsConstructor
public enum AgentType {

    /**
     * 分类Agent
     */
    CLASSIFICATION("classification", "分类Agent"),

    /**
     * 标签Agent
     */
    TAGGING("tagging", "标签Agent"),

    /**
     * 总结Agent
     */
    SUMMARY("summary", "总结Agent"),

    /**
     * 关联Agent
     */
    RELATION("relation", "关联Agent"),

    /**
     * 问答Agent
     */
    QA("qa", "问答Agent"),

    /**
     * 格式Agent
     */
    FORMAT("format", "格式Agent"),

    /**
     * 翻译Agent
     */
    TRANSLATION("translation", "翻译Agent"),

    /**
     * 内容处理Agent
     */
    CONTENT_PROCESSING("content_processing", "内容处理Agent"),

    /**
     * 搜索Agent
     */
    SEARCH("search", "搜索Agent"),

    /**
     * 通知Agent
     */
    NOTIFICATION("notification", "通知Agent");

    private final String code;
    private final String description;
}
