package com.pkb.knowledge.service;

/**
 * 文档处理服务接口
 * 基于本地消息表+RocketMQ实现分布式事务
 */
public interface DocumentProcessingService {

    /**
     * 启动文档处理流程
     * 在本地事务中保存处理记录和消息，确保事务一致性
     * 
     * @param documentId 文档ID
     * @param userId 用户ID
     * @param title 文档标题
     * @param filePath 文件路径
     * @param fileType 文件类型
     * @return 处理流程ID
     */
    String startDocumentProcessing(Long documentId, Long userId, String title, String filePath, String fileType);

    /**
     * 处理解析结果，发送分析消息
     * 
     * @param processId 处理流程ID
     * @param parseResult 解析结果
     * @param content 文档内容
     */
    void handleParseResult(String processId, String parseResult, String content);

    /**
     * 处理分析结果，发送向量化消息
     * 
     * @param processId 处理流程ID
     * @param analyzeResult 分析结果
     */
    void handleAnalyzeResult(String processId, String analyzeResult);

    /**
     * 处理向量化结果，完成整个流程
     * 
     * @param processId 处理流程ID
     * @param embeddingResult 向量化结果
     */
    void handleEmbeddingResult(String processId, String embeddingResult);

    /**
     * 处理失败情况
     * 
     * @param processId 处理流程ID
     * @param step 失败的步骤
     * @param errorMessage 错误信息
     */
    void handleProcessingFailed(String processId, String step, String errorMessage);
}

