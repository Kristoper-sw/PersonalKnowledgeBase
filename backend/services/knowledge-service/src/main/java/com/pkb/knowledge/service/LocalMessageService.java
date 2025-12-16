package com.pkb.knowledge.service;

import com.pkb.knowledge.entity.LocalMessage;

import java.util.List;

/**
 * 本地消息服务接口
 * 用于管理本地消息表，实现分布式事务最终一致性
 */
public interface LocalMessageService {

    /**
     * 创建本地消息（在本地事务中保存）
     * @param message 消息对象
     * @return 是否创建成功
     */
    boolean createMessage(LocalMessage message);

    /**
     * 发送消息到RocketMQ
     * @param messageId 消息ID
     * @return 是否发送成功
     */
    boolean sendMessage(String messageId);

    /**
     * 批量发送消息
     * @param messages 消息列表
     */
    void sendMessageBatch(List<LocalMessage> messages);

    /**
     * 更新消息状态为已发送
     * @param messageId 消息ID
     */
    void markAsSent(String messageId);

    /**
     * 更新消息状态为发送失败
     * @param messageId 消息ID
     * @param errorMessage 错误信息
     */
    void markAsFailed(String messageId, String errorMessage);

    /**
     * 查询需要重试的消息
     * @param limit 查询数量限制
     * @return 待重试的消息列表
     */
    List<LocalMessage> getRetryMessages(int limit);

    /**
     * 查询超过最大重试次数的失败消息
     * @param limit 查询数量限制
     * @return 失败消息列表
     */
    List<LocalMessage> getMaxRetryFailedMessages(int limit);

    /**
     * 重试发送失败的消息
     */
    void retryFailedMessages();
}

