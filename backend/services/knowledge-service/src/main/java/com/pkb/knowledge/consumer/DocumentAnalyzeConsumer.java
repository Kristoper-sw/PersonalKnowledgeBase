package com.pkb.knowledge.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pkb.common.rocketmq.constant.TopicConstant;
import com.pkb.knowledge.message.DocumentProcessMessage;
import com.pkb.knowledge.service.DocumentProcessingService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 文档分析消费者
 * 监听文档分析Topic，调用AI分析服务处理文档
 */
@Slf4j
@Component
@RocketMQMessageListener(
    topic = TopicConstant.DOCUMENT_ANALYZE,
    consumerGroup = "document-analyze-consumer-group"
)
public class DocumentAnalyzeConsumer implements RocketMQListener<String> {

    @Autowired
    private DocumentProcessingService documentProcessingService;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public void onMessage(String message) {
        try {
            log.info("收到文档分析消息: {}", message);

            // 解析消息
            DocumentProcessMessage processMessage = objectMapper.readValue(message, DocumentProcessMessage.class);

            // 模拟文档智能分析
            // 实际应该调用document-analyzer-service进行分析
            AnalyzeResult analyzeResult = simulateDocumentAnalyze(processMessage);
            
            // 构建分析结果
            String analyzeResultJson = objectMapper.writeValueAsString(analyzeResult);

            // 处理分析结果，发送到下一步
            documentProcessingService.handleAnalyzeResult(
                processMessage.getProcessId(), 
                analyzeResultJson
            );

            log.info("文档分析完成: processId={}", processMessage.getProcessId());

        } catch (Exception e) {
            log.error("文档分析失败: message={}", message, e);
            // 分析失败，标记失败
            try {
                DocumentProcessMessage processMessage = objectMapper.readValue(message, DocumentProcessMessage.class);
                documentProcessingService.handleProcessingFailed(
                    processMessage.getProcessId(), 
                    "ANALYZE", 
                    e.getMessage()
                );
            } catch (Exception ex) {
                log.error("标记分析失败异常", ex);
            }
            throw new RuntimeException("文档分析失败", e);
        }
    }

    /**
     * 模拟文档智能分析
     * 实际应该调用document-analyzer-service
     */
    private AnalyzeResult simulateDocumentAnalyze(DocumentProcessMessage message) {
        log.info("模拟分析文档: documentId={}, contentLength={}", 
                message.getDocumentId(), 
                message.getContent() != null ? message.getContent().length() : 0);
        
        // 模拟分析结果
        AnalyzeResult result = new AnalyzeResult();
        result.success = true;
        result.category = "技术文档";
        result.tags = "Java,Spring Boot,微服务,分布式事务";
        result.summary = "这是一篇关于分布式事务的技术文档，介绍了本地消息表的实现方式。";
        result.confidence = 0.95;
        result.keywords = "分布式事务,本地消息表,RocketMQ,最终一致性";
        
        return result;
    }

    /**
     * 分析结果类
     */
    static class AnalyzeResult {
        public boolean success;
        public String category;
        public String tags;
        public String summary;
        public double confidence;
        public String keywords;
    }
}

