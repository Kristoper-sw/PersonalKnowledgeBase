package com.pkb.knowledge.consumer;

import com.pkb.knowledge.message.KnowledgeProcessingMessage;
import com.pkb.knowledge.message.KnowledgeStatusMessage;
import com.pkb.knowledge.producer.KnowledgeMessageProducer;
import com.pkb.knowledge.service.DocumentProcessingService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 知识处理消息消费者
 * 负责处理异步文档分析任务
 * 使用本地消息表+RocketMQ实现分布式事务
 */
@Slf4j
@Component
@RocketMQMessageListener(
        topic = "knowledge-processing",
        consumerGroup = "knowledge-processing-consumer",
        maxReconsumeTimes = 3
)
public class KnowledgeProcessingConsumer implements RocketMQListener<KnowledgeProcessingMessage> {

    @Autowired
    private DocumentProcessingService documentProcessingService;

    @Autowired
    private KnowledgeMessageProducer messageProducer;

    @Override
    public void onMessage(KnowledgeProcessingMessage message) {
        log.info("收到知识处理消息: knowledgeId={}, userId={}", 
                message.getKnowledgeId(), message.getUserId());

        try {
            // 发送开始处理状态
            sendStatusUpdate(message, "PROCESSING", "开始处理", 0, null);

            // 启动文档处理流程（基于本地消息表+RocketMQ）
            String processId = documentProcessingService.startDocumentProcessing(
                    message.getKnowledgeId(),
                    message.getUserId(),
                    message.getTitle(),
                    message.getFilePath() != null ? message.getFilePath() : "",
                    message.getFileType() != null ? message.getFileType() : "text"
            );
            
            log.info("文档处理流程启动成功（本地消息表方案）: knowledgeId={}, processId={}", 
                    message.getKnowledgeId(), processId);

            // 发送处理中状态
            sendStatusUpdate(message, "PROCESSING", "处理流程已启动", 20, null);

        } catch (Exception e) {
            log.error("处理知识消息失败: knowledgeId={}", message.getKnowledgeId(), e);
            
            // 发送失败状态
            sendStatusUpdate(message, "FAILED", "处理失败", 0, e.getMessage());
            
            // 如果重试次数未达到上限，发送延迟重试消息
            if (message.getRetryCount() == null || message.getRetryCount() < 3) {
                int retryCount = message.getRetryCount() == null ? 1 : message.getRetryCount() + 1;
                message.setRetryCount(retryCount);
                
                // 延迟重试（延迟级别：1=1s, 2=5s, 3=10s, 4=30s, 5=1m, 6=2m, 7=3m, 8=4m, 9=5m, 10=6m, 11=7m, 12=8m, 13=9m, 14=10m, 15=20m, 16=30m, 17=1h, 18=2h）
                int delayLevel = Math.min(retryCount + 1, 18);
                messageProducer.sendDelayedMessage(message, delayLevel);
                
                log.info("发送延迟重试消息: knowledgeId={}, retryCount={}, delayLevel={}", 
                        message.getKnowledgeId(), retryCount, delayLevel);
            }
        }
    }

    /**
     * 发送状态更新消息
     */
    private void sendStatusUpdate(KnowledgeProcessingMessage message, String status, 
                                 String currentStep, Integer progress, String errorMessage) {
        try {
            KnowledgeStatusMessage statusMessage = KnowledgeStatusMessage.builder()
                    .knowledgeId(message.getKnowledgeId())
                    .userId(message.getUserId())
                    .status(status)
                    .currentStep(currentStep)
                    .progress(progress)
                    .errorMessage(errorMessage)
                    .updateTime(LocalDateTime.now())
                    .build();

            messageProducer.sendStatusMessage(statusMessage);
        } catch (Exception e) {
            log.error("发送状态更新消息失败: knowledgeId={}", message.getKnowledgeId(), e);
        }
    }
}
