package com.pkb.common.agent.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 任务类型枚举
 */
@Getter
@AllArgsConstructor
public enum TaskType {

    /**
     * 分类任务
     */
    CLASSIFICATION("classification", "分类任务"),

    /**
     * 标签任务
     */
    TAGGING("tagging", "标签任务"),

    /**
     * 总结任务
     */
    SUMMARY("summary", "总结任务"),

    /**
     * 关联任务
     */
    RELATION("relation", "关联任务"),

    /**
     * 问答任务
     */
    QA("qa", "问答任务"),

    /**
     * 格式转换任务
     */
    FORMAT_CONVERSION("format_conversion", "格式转换任务"),

    /**
     * 翻译任务
     */
    TRANSLATION("translation", "翻译任务"),

    /**
     * 内容分析任务
     */
    CONTENT_ANALYSIS("content_analysis", "内容分析任务"),

    /**
     * 搜索任务
     */
    SEARCH("search", "搜索任务"),

    /**
     * 通知任务
     */
    NOTIFICATION("notification", "通知任务"),

    /**
     * 数据同步任务
     */
    SYNC("sync", "数据同步任务"),

    /**
     * 索引任务
     */
    INDEXING("indexing", "索引任务");

    private final String code;
    private final String description;
}
