package com.pkb.websocket.model;

/**
 * WebSocket消息类型
 */
public enum MessageType {
    // 聊天相关
    CHAT_START("chat.start"),
    CHAT_THINKING("chat.thinking"),
    CHAT_STREAM("chat.stream"),
    CHAT_COMPLETE("chat.complete"),
    CHAT_ERROR("chat.error"),
    
    // 知识库相关
    KNOWLEDGE_UPLOAD_START("knowledge.upload.start"),
    KNOWLEDGE_UPLOAD_PROGRESS("knowledge.upload.progress"),
    KNOWLEDGE_UPLOAD_COMPLETE("knowledge.upload.complete"),
    KNOWLEDGE_PROCESSING_START("knowledge.processing.start"),
    KNOWLEDGE_PROCESSING_PROGRESS("knowledge.processing.progress"),
    KNOWLEDGE_PROCESSING_COMPLETE("knowledge.processing.complete"),
    KNOWLEDGE_ERROR("knowledge.error"),
    
    // 文档处理相关
    DOCUMENT_PARSING("document.parsing"),
    DOCUMENT_VECTORIZING("document.vectorizing"),
    DOCUMENT_INDEXING("document.indexing"),
    DOCUMENT_COMPLETE("document.complete"),
    
    // 系统消息
    SYSTEM_NOTIFICATION("system.notification"),
    SYSTEM_ERROR("system.error");

    private final String value;

    MessageType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
