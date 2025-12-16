package com.pkb.knowledge.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.pkb.knowledge.entity.DocumentProcessingRecord;
import com.pkb.knowledge.mapper.DocumentProcessingRecordMapper;
import com.pkb.knowledge.service.DocumentProcessingRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 文档处理记录服务实现类
 */
@Slf4j
@Service
public class DocumentProcessingRecordServiceImpl implements DocumentProcessingRecordService {

    @Autowired
    private DocumentProcessingRecordMapper recordMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createRecord(DocumentProcessingRecord record) {
        try {
            // 设置默认值
            if (record.getStatus() == null) {
                record.setStatus(DocumentProcessingRecord.Status.PROCESSING);
            }
            if (record.getProgress() == null) {
                record.setProgress(0);
            }
            if (record.getStartTime() == null) {
                record.setStartTime(LocalDateTime.now());
            }

            int result = recordMapper.insert(record);
            log.info("文档处理记录已创建: processId={}, documentId={}, userId={}", 
                    record.getProcessId(), record.getDocumentId(), record.getUserId());
            
            return result > 0;
        } catch (Exception e) {
            log.error("创建文档处理记录失败: processId={}", record.getProcessId(), e);
            throw new RuntimeException("创建文档处理记录失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStep(String processId, String step, int progress) {
        LambdaUpdateWrapper<DocumentProcessingRecord> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(DocumentProcessingRecord::getProcessId, processId)
                .set(DocumentProcessingRecord::getCurrentStep, step)
                .set(DocumentProcessingRecord::getProgress, progress);

        recordMapper.update(null, updateWrapper);
        log.info("文档处理步骤已更新: processId={}, step={}, progress={}%", processId, step, progress);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveParseResult(String processId, String parseResult) {
        LambdaUpdateWrapper<DocumentProcessingRecord> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(DocumentProcessingRecord::getProcessId, processId)
                .set(DocumentProcessingRecord::getParseResult, parseResult);

        recordMapper.update(null, updateWrapper);
        log.info("解析结果已保存: processId={}", processId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveAnalyzeResult(String processId, String analyzeResult) {
        LambdaUpdateWrapper<DocumentProcessingRecord> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(DocumentProcessingRecord::getProcessId, processId)
                .set(DocumentProcessingRecord::getAnalyzeResult, analyzeResult);

        recordMapper.update(null, updateWrapper);
        log.info("分析结果已保存: processId={}", processId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveEmbeddingResult(String processId, String embeddingResult) {
        LambdaUpdateWrapper<DocumentProcessingRecord> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(DocumentProcessingRecord::getProcessId, processId)
                .set(DocumentProcessingRecord::getEmbeddingResult, embeddingResult);

        recordMapper.update(null, updateWrapper);
        log.info("向量化结果已保存: processId={}", processId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAsCompleted(String processId) {
        LambdaUpdateWrapper<DocumentProcessingRecord> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(DocumentProcessingRecord::getProcessId, processId)
                .set(DocumentProcessingRecord::getCurrentStep, DocumentProcessingRecord.Step.COMPLETED)
                .set(DocumentProcessingRecord::getStatus, DocumentProcessingRecord.Status.SUCCESS)
                .set(DocumentProcessingRecord::getProgress, 100)
                .set(DocumentProcessingRecord::getEndTime, LocalDateTime.now());

        recordMapper.update(null, updateWrapper);
        log.info("文档处理已完成: processId={}", processId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAsFailed(String processId, String errorMessage) {
        LambdaUpdateWrapper<DocumentProcessingRecord> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(DocumentProcessingRecord::getProcessId, processId)
                .set(DocumentProcessingRecord::getCurrentStep, DocumentProcessingRecord.Step.FAILED)
                .set(DocumentProcessingRecord::getStatus, DocumentProcessingRecord.Status.FAILED)
                .set(DocumentProcessingRecord::getErrorMessage, errorMessage)
                .set(DocumentProcessingRecord::getEndTime, LocalDateTime.now());

        recordMapper.update(null, updateWrapper);
        log.error("文档处理已失败: processId={}, error={}", processId, errorMessage);
    }

    @Override
    public DocumentProcessingRecord getByDocumentId(Long documentId) {
        LambdaQueryWrapper<DocumentProcessingRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DocumentProcessingRecord::getDocumentId, documentId)
                .orderByDesc(DocumentProcessingRecord::getCreateTime)
                .last("LIMIT 1");
        
        return recordMapper.selectOne(queryWrapper);
    }

    @Override
    public DocumentProcessingRecord getByProcessId(String processId) {
        LambdaQueryWrapper<DocumentProcessingRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DocumentProcessingRecord::getProcessId, processId);
        
        return recordMapper.selectOne(queryWrapper);
    }
}

