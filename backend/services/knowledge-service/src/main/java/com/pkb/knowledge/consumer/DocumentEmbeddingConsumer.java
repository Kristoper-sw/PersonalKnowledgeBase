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
 * 文档向量化消费者
 * 监听文档向量化Topic，调用向量化服务处理文档
 */
@Slf4j
@Component
@RocketMQMessageListener(
    topic = TopicConstant.DOCUMENT_EMBEDDING,
    consumerGroup = "document-embedding-consumer-group"
)
public class DocumentEmbeddingConsumer implements RocketMQListener<String> {

    @Autowired
    private DocumentProcessingService documentProcessingService;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public void onMessage(String message) {
        try {
            log.info("收到文档向量化消息: {}", message);

            // 解析消息
            DocumentProcessMessage processMessage = objectMapper.readValue(message, DocumentProcessMessage.class);

            // 模拟文档向量化
            // 实际应该调用embedding-agent-service进行向量化
            EmbeddingResult embeddingResult = simulateDocumentEmbedding(processMessage);
            
            // 构建向量化结果
            String embeddingResultJson = objectMapper.writeValueAsString(embeddingResult);

            // 处理向量化结果，完成整个流程
            documentProcessingService.handleEmbeddingResult(
                processMessage.getProcessId(), 
                embeddingResultJson
            );

            log.info("文档向量化完成: processId={}", processMessage.getProcessId());

        } catch (Exception e) {
            log.error("文档向量化失败: message={}", message, e);
            // 向量化失败，标记失败
            try {
                DocumentProcessMessage processMessage = objectMapper.readValue(message, DocumentProcessMessage.class);
                documentProcessingService.handleProcessingFailed(
                    processMessage.getProcessId(), 
                    "EMBEDDING", 
                    e.getMessage()
                );
            } catch (Exception ex) {
                log.error("标记向量化失败异常", ex);
            }
            throw new RuntimeException("文档向量化失败", e);
        }
    }

    /**
     * 模拟文档向量化
     * 实际应该调用embedding-agent-service
     */
    private EmbeddingResult simulateDocumentEmbedding(DocumentProcessMessage message) {
        log.info("模拟向量化文档: documentId={}", message.getDocumentId());
        
        // 模拟向量化结果
        EmbeddingResult result = new EmbeddingResult();
        result.success = true;
        result.chunkCount = 5;
        result.dimension = 1536;
        result.vectorDbId = "qdrant-vector-" + message.getDocumentId();
        result.indexedAt = System.currentTimeMillis();
        
        return result;
    }

    /**
     * 向量化结果类
     */
    static class EmbeddingResult {
        public boolean success;
        public int chunkCount;
        public int dimension;
        public String vectorDbId;
        public long indexedAt;
    }
}

