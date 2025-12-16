package com.pkb.common.rocketmq.constant;

/**
 * RocketMQ Topic常量
 */
public class TopicConstant {

    /**
     * Agent相关Topic
     */
    public static final String AGENT_REGISTRY = "agent-registry";
    public static final String AGENT_TASK = "agent-task";
    public static final String AGENT_RESULT = "agent-result";
    public static final String AGENT_STATUS = "agent-status";
    public static final String AGENT_COORDINATION = "agent-coordination";

    /**
     * 业务相关Topic
     */
    public static final String KNOWLEDGE_PROCESSING = "knowledge-processing";
    public static final String CONTENT_ANALYSIS = "content-analysis";
    public static final String SEARCH_INDEXING = "search-indexing";
    public static final String SYNC_PROCESSING = "sync-processing";
    public static final String NOTIFICATION = "notification";

    /**
     * 文档处理相关Topic
     */
    public static final String DOCUMENT_PARSE = "document-parse";           // 文档解析
    public static final String DOCUMENT_ANALYZE = "document-analyze";       // 文档分析
    public static final String DOCUMENT_EMBEDDING = "document-embedding";   // 文档向量化
    public static final String DOCUMENT_STATUS = "document-status";         // 文档状态更新

    /**
     * 系统相关Topic
     */
    public static final String SYSTEM_LOG = "system-log";
    public static final String SYSTEM_MONITOR = "system-monitor";
    public static final String SYSTEM_ALERT = "system-alert";
}
