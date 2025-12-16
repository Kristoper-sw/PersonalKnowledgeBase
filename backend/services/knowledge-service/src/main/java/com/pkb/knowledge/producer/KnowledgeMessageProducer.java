package com.pkb.knowledge.producer;

import com.pkb.knowledge.message.KnowledgeProcessingMessage;
import com.pkb.knowledge.message.KnowledgeStatusMessage;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

/**
 * 知识处理消息生产者
 * 负责发送异步处理消息和状态更新消息
 */
@Slf4j
@Component
public class KnowledgeMessageProducer {

    @Autowired
    private RocketMQTemplate rocketMQTemplate;

    /**
     * 发送知识处理消息
     * @param message 处理消息
     */
    public void sendProcessingMessage(KnowledgeProcessingMessage message) {
        try {
            rocketMQTemplate.convertAndSend("knowledge-processing", message);
            log.info("发送知识处理消息成功: knowledgeId={}, userId={}", 
                    message.getKnowledgeId(), message.getUserId());
        } catch (Exception e) {
            log.error("发送知识处理消息失败: knowledgeId={}", message.getKnowledgeId(), e);
            throw new RuntimeException("发送知识处理消息失败", e);
        }
    }

    /**
     * 发送状态更新消息
     * @param message 状态消息
     */
    public void sendStatusMessage(KnowledgeStatusMessage message) {
        try {
            rocketMQTemplate.convertAndSend("knowledge-status", message);
            log.info("发送状态更新消息成功: knowledgeId={}, status={}", 
                    message.getKnowledgeId(), message.getStatus());
        } catch (Exception e) {
            log.error("发送状态更新消息失败: knowledgeId={}", message.getKnowledgeId(), e);
            throw new RuntimeException("发送状态更新消息失败", e);
        }
    }

    /**
     * 发送延迟消息（用于重试）
     * @param message 处理消息
     * @param delayLevel 延迟级别
     */
    public void sendDelayedMessage(KnowledgeProcessingMessage message, int delayLevel) {
        try {
            rocketMQTemplate.syncSend("knowledge-processing", 
                    MessageBuilder.withPayload(message)
                            .setHeader("delayLevel", delayLevel)
                            .build());
            log.info("发送延迟处理消息成功: knowledgeId={}, delayLevel={}", 
                    message.getKnowledgeId(), delayLevel);
        } catch (Exception e) {
            log.error("发送延迟处理消息失败: knowledgeId={}", message.getKnowledgeId(), e);
            throw new RuntimeException("发送延迟处理消息失败", e);
        }
    }
}
