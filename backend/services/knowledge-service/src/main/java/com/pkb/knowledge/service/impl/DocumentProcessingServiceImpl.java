package com.pkb.knowledge.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pkb.common.rocketmq.constant.TopicConstant;
import com.pkb.knowledge.entity.DocumentProcessingRecord;
import com.pkb.knowledge.entity.LocalMessage;
import com.pkb.knowledge.message.DocumentProcessMessage;
import com.pkb.knowledge.service.DocumentProcessingRecordService;
import com.pkb.knowledge.service.DocumentProcessingService;
import com.pkb.knowledge.service.LocalMessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * 文档处理服务实现类
 * 基于本地消息表+RocketMQ实现最终一致性
 */
@Slf4j
@Service
public class DocumentProcessingServiceImpl implements DocumentProcessingService {

    @Autowired
    private LocalMessageService localMessageService;

    @Autowired
    private DocumentProcessingRecordService recordService;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String startDocumentProcessing(Long documentId, Long userId, String title, String filePath, String fileType) {
        try {
            // 生成处理流程ID
            String processId = "doc-process-" + documentId + "-" + System.currentTimeMillis();
            
            log.info("开始文档处理流程: processId={}, documentId={}, title={}", processId, documentId, title);

            // 1. 创建处理记录
            DocumentProcessingRecord record = new DocumentProcessingRecord();
            record.setDocumentId(documentId);
            record.setUserId(userId);
            record.setProcessId(processId);
            record.setCurrentStep(DocumentProcessingRecord.Step.PARSING);
            record.setProgress(10);
            recordService.createRecord(record);

            // 2. 创建解析消息
            DocumentProcessMessage message = new DocumentProcessMessage();
            message.setProcessId(processId);
            message.setDocumentId(documentId);
            message.setUserId(userId);
            message.setTitle(title);
            message.setFilePath(filePath);
            message.setFileType(fileType);
            message.setCurrentStep("PARSE");
            message.setTimestamp(System.currentTimeMillis());

            // 3. 保存到本地消息表
            LocalMessage localMessage = new LocalMessage();
            localMessage.setMessageId(UUID.randomUUID().toString());
            localMessage.setBusinessId(String.valueOf(documentId));
            localMessage.setBusinessType("DOCUMENT_PARSE");
            localMessage.setTopic(TopicConstant.DOCUMENT_PARSE);
            localMessage.setMessageBody(objectMapper.writeValueAsString(message));
            localMessageService.createMessage(localMessage);

            // 4. 事务提交后，异步发送消息
            // 注意：这里消息还在本地表中，定时任务会扫描并发送
            localMessageService.sendMessage(localMessage.getMessageId());

            log.info("文档处理流程已启动: processId={}", processId);
            return processId;

        } catch (Exception e) {
            log.error("启动文档处理流程失败: documentId={}", documentId, e);
            throw new RuntimeException("启动文档处理流程失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleParseResult(String processId, String parseResult, String content) {
        try {
            log.info("处理解析结果: processId={}", processId);

            // 1. 保存解析结果
            recordService.saveParseResult(processId, parseResult);
            recordService.updateStep(processId, DocumentProcessingRecord.Step.ANALYZING, 40);

            // 2. 获取处理记录
            DocumentProcessingRecord record = recordService.getByProcessId(processId);

            // 3. 创建分析消息
            DocumentProcessMessage message = new DocumentProcessMessage();
            message.setProcessId(processId);
            message.setDocumentId(record.getDocumentId());
            message.setUserId(record.getUserId());
            message.setContent(content);
            message.setCurrentStep("ANALYZE");
            message.setPreviousResult(parseResult);
            message.setTimestamp(System.currentTimeMillis());

            // 4. 保存到本地消息表
            LocalMessage localMessage = new LocalMessage();
            localMessage.setMessageId(UUID.randomUUID().toString());
            localMessage.setBusinessId(String.valueOf(record.getDocumentId()));
            localMessage.setBusinessType("DOCUMENT_ANALYZE");
            localMessage.setTopic(TopicConstant.DOCUMENT_ANALYZE);
            localMessage.setMessageBody(objectMapper.writeValueAsString(message));
            localMessageService.createMessage(localMessage);

            // 5. 发送消息
            localMessageService.sendMessage(localMessage.getMessageId());

            log.info("解析结果处理完成，已发送分析消息: processId={}", processId);

        } catch (Exception e) {
            log.error("处理解析结果失败: processId={}", processId, e);
            handleProcessingFailed(processId, "PARSE", e.getMessage());
            throw new RuntimeException("处理解析结果失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleAnalyzeResult(String processId, String analyzeResult) {
        try {
            log.info("处理分析结果: processId={}", processId);

            // 1. 保存分析结果
            recordService.saveAnalyzeResult(processId, analyzeResult);
            recordService.updateStep(processId, DocumentProcessingRecord.Step.EMBEDDING, 70);

            // 2. 获取处理记录
            DocumentProcessingRecord record = recordService.getByProcessId(processId);

            // 3. 创建向量化消息
            DocumentProcessMessage message = new DocumentProcessMessage();
            message.setProcessId(processId);
            message.setDocumentId(record.getDocumentId());
            message.setUserId(record.getUserId());
            message.setCurrentStep("EMBEDDING");
            message.setPreviousResult(analyzeResult);
            message.setTimestamp(System.currentTimeMillis());

            // 4. 保存到本地消息表
            LocalMessage localMessage = new LocalMessage();
            localMessage.setMessageId(UUID.randomUUID().toString());
            localMessage.setBusinessId(String.valueOf(record.getDocumentId()));
            localMessage.setBusinessType("DOCUMENT_EMBEDDING");
            localMessage.setTopic(TopicConstant.DOCUMENT_EMBEDDING);
            localMessage.setMessageBody(objectMapper.writeValueAsString(message));
            localMessageService.createMessage(localMessage);

            // 5. 发送消息
            localMessageService.sendMessage(localMessage.getMessageId());

            log.info("分析结果处理完成，已发送向量化消息: processId={}", processId);

        } catch (Exception e) {
            log.error("处理分析结果失败: processId={}", processId, e);
            handleProcessingFailed(processId, "ANALYZE", e.getMessage());
            throw new RuntimeException("处理分析结果失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleEmbeddingResult(String processId, String embeddingResult) {
        try {
            log.info("处理向量化结果: processId={}", processId);

            // 1. 保存向量化结果
            recordService.saveEmbeddingResult(processId, embeddingResult);

            // 2. 标记为完成
            recordService.markAsCompleted(processId);

            log.info("文档处理流程完成: processId={}", processId);

        } catch (Exception e) {
            log.error("处理向量化结果失败: processId={}", processId, e);
            handleProcessingFailed(processId, "EMBEDDING", e.getMessage());
            throw new RuntimeException("处理向量化结果失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleProcessingFailed(String processId, String step, String errorMessage) {
        try {
            log.error("文档处理失败: processId={}, step={}, error={}", processId, step, errorMessage);
            recordService.markAsFailed(processId, errorMessage);
        } catch (Exception e) {
            log.error("标记处理失败异常: processId={}", processId, e);
        }
    }
}

