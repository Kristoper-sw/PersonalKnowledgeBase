package com.pkb.knowledge.service;

import com.pkb.knowledge.entity.DocumentProcessingRecord;

/**
 * 文档处理记录服务接口
 */
public interface DocumentProcessingRecordService {

    /**
     * 创建文档处理记录
     * @param record 处理记录
     * @return 是否创建成功
     */
    boolean createRecord(DocumentProcessingRecord record);

    /**
     * 更新处理步骤
     * @param processId 处理流程ID
     * @param step 当前步骤
     * @param progress 进度
     */
    void updateStep(String processId, String step, int progress);

    /**
     * 保存解析结果
     * @param processId 处理流程ID
     * @param parseResult 解析结果（JSON）
     */
    void saveParseResult(String processId, String parseResult);

    /**
     * 保存分析结果
     * @param processId 处理流程ID
     * @param analyzeResult 分析结果（JSON）
     */
    void saveAnalyzeResult(String processId, String analyzeResult);

    /**
     * 保存向量化结果
     * @param processId 处理流程ID
     * @param embeddingResult 向量化结果（JSON）
     */
    void saveEmbeddingResult(String processId, String embeddingResult);

    /**
     * 标记处理完成
     * @param processId 处理流程ID
     */
    void markAsCompleted(String processId);

    /**
     * 标记处理失败
     * @param processId 处理流程ID
     * @param errorMessage 错误信息
     */
    void markAsFailed(String processId, String errorMessage);

    /**
     * 根据文档ID查询处理记录
     * @param documentId 文档ID
     * @return 处理记录
     */
    DocumentProcessingRecord getByDocumentId(Long documentId);

    /**
     * 根据处理流程ID查询记录
     * @param processId 处理流程ID
     * @return 处理记录
     */
    DocumentProcessingRecord getByProcessId(String processId);
}

