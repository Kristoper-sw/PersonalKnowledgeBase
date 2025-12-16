package com.pkb.knowledge.consumer;

import com.pkb.knowledge.message.KnowledgeStatusMessage;
import com.pkb.knowledge.service.KnowledgeService;
import com.pkb.knowledge.entity.KnowledgeBase;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 知识状态消息消费者
 * 负责处理状态更新消息，更新数据库和通知前端
 */
@Slf4j
@Component
@RocketMQMessageListener(
        topic = "knowledge-status",
        consumerGroup = "knowledge-status-consumer",
        maxReconsumeTimes = 3
)
public class KnowledgeStatusConsumer implements RocketMQListener<KnowledgeStatusMessage> {

    @Autowired
    private KnowledgeService knowledgeService;

    @Override
    public void onMessage(KnowledgeStatusMessage message) {
        log.info("收到状态更新消息: knowledgeId={}, status={}, step={}, progress={}%", 
                message.getKnowledgeId(), message.getStatus(), message.getCurrentStep(), message.getProgress());

        try {
            // 更新数据库状态
            updateKnowledgeStatus(message);
            
            // 这里可以添加其他状态处理逻辑，比如：
            // 1. 发送WebSocket通知给前端
            // 2. 发送邮件通知给用户
            // 3. 更新缓存
            // 4. 记录处理日志
            
            log.info("状态更新处理完成: knowledgeId={}, status={}", 
                    message.getKnowledgeId(), message.getStatus());

        } catch (Exception e) {
            log.error("处理状态更新消息失败: knowledgeId={}", message.getKnowledgeId(), e);
            // 这里可以考虑发送到死信队列或重试
        }
    }

    /**
     * 更新知识状态
     */
    private void updateKnowledgeStatus(KnowledgeStatusMessage message) {
        try {
            KnowledgeBase knowledge = knowledgeService.getById(message.getKnowledgeId());
            if (knowledge == null) {
                log.warn("知识记录不存在: knowledgeId={}", message.getKnowledgeId());
                return;
            }

            // 更新状态
            Integer statusCode = mapStatusToInteger(message.getStatus());
            knowledge.setStatus(statusCode);
            knowledge.setUpdateTime(LocalDateTime.now());
            
            // 如果有结果信息，更新内容
            if (message.getResult() != null && !message.getResult().isEmpty()) {
                // 这里可以根据需要更新知识内容
                log.info("更新知识内容: knowledgeId={}, result={}", 
                        message.getKnowledgeId(), message.getResult());
            }

            knowledgeService.updateById(knowledge);
            
            log.info("知识状态更新成功: knowledgeId={}, status={}", 
                    message.getKnowledgeId(), message.getStatus());

        } catch (Exception e) {
            log.error("更新知识状态失败: knowledgeId={}", message.getKnowledgeId(), e);
            throw new RuntimeException("更新知识状态失败", e);
        }
    }

    /**
     * 映射状态字符串到整数
     */
    private Integer mapStatusToInteger(String status) {
        switch (status.toUpperCase()) {
            case "PENDING": return 0;
            case "PROCESSING": return 1;
            case "COMPLETED": return 2;
            case "FAILED": return 3;
            default: return 0;
        }
    }
}
