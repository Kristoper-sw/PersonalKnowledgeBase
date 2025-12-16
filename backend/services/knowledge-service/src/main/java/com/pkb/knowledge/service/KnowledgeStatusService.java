package com.pkb.knowledge.service;

import com.pkb.knowledge.message.KnowledgeStatusMessage;

/**
 * 知识处理状态服务
 * 负责管理文档处理状态
 */
public interface KnowledgeStatusService {

    /**
     * 更新处理状态
     * @param statusMessage 状态消息
     */
    void updateProcessingStatus(KnowledgeStatusMessage statusMessage);

    /**
     * 获取处理状态
     * @param knowledgeId 知识ID
     * @return 状态消息
     */
    KnowledgeStatusMessage getProcessingStatus(Long knowledgeId);

    /**
     * 清理过期状态
     * @param hours 过期时间（小时）
     */
    void cleanExpiredStatus(int hours);
}
