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
 * 文档解析消费者
 * 监听文档解析Topic，调用解析服务处理文档
 */
@Slf4j
@Component
@RocketMQMessageListener(
    topic = TopicConstant.DOCUMENT_PARSE,
    consumerGroup = "document-parse-consumer-group"
)
public class DocumentParseConsumer implements RocketMQListener<String> {

    @Autowired
    private DocumentProcessingService documentProcessingService;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public void onMessage(String message) {
        try {
            log.info("收到文档解析消息: {}", message);

            // 解析消息
            DocumentProcessMessage processMessage = objectMapper.readValue(message, DocumentProcessMessage.class);

            // 模拟文档解析处理
            // 实际应该调用document-parser-service进行解析
            String content = simulateDocumentParse(processMessage);
            
            // 构建解析结果
            String parseResult = objectMapper.writeValueAsString(new ParseResult(
                true, 
                content.length(), 
                "解析成功"
            ));

            // 处理解析结果，发送到下一步
            documentProcessingService.handleParseResult(
                processMessage.getProcessId(), 
                parseResult, 
                content
            );

            log.info("文档解析完成: processId={}", processMessage.getProcessId());

        } catch (Exception e) {
            log.error("文档解析失败: message={}", message, e);
            // 解析失败，需要根据消息中的processId标记失败
            try {
                DocumentProcessMessage processMessage = objectMapper.readValue(message, DocumentProcessMessage.class);
                documentProcessingService.handleProcessingFailed(
                    processMessage.getProcessId(), 
                    "PARSE", 
                    e.getMessage()
                );
            } catch (Exception ex) {
                log.error("标记解析失败异常", ex);
            }
            throw new RuntimeException("文档解析失败", e);
        }
    }

    /**
     * 模拟文档解析
     * 实际应该调用document-parser-service
     */
    private String simulateDocumentParse(DocumentProcessMessage message) {
        log.info("模拟解析文档: documentId={}, filePath={}", 
                message.getDocumentId(), message.getFilePath());
        
        // 模拟解析结果
        return "这是解析后的文档内容，包含文档的文本信息。\n" +
               "文档标题: " + message.getTitle() + "\n" +
               "文件类型: " + message.getFileType() + "\n" +
               "文件路径: " + message.getFilePath();
    }

    /**
     * 解析结果类
     */
    static class ParseResult {
        public boolean success;
        public int contentLength;
        public String message;

        public ParseResult(boolean success, int contentLength, String message) {
            this.success = success;
            this.contentLength = contentLength;
            this.message = message;
        }
    }
}

