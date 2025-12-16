package com.pkb.knowledge.service;

import com.pkb.knowledge.client.AIAgentClient;
import com.pkb.knowledge.entity.KnowledgeBase;
import com.pkb.knowledge.message.KnowledgeProcessingMessage;
import com.pkb.knowledge.producer.KnowledgeMessageProducer;
import com.pkb.knowledge.service.KnowledgeService;
import com.pkb.common.core.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

/**
 * 多Agent协同知识服务 - 使用分布式Agent微服务
 */
@Slf4j
@Service
public class MultiAgentKnowledgeService {

    @Autowired
    private AIAgentClient.DocumentParserClient documentParserClient;
    
    @Autowired
    private AIAgentClient.DocumentAnalyzerClient documentAnalyzerClient;
    
    @Autowired
    private AIAgentClient.EmbeddingClient embeddingClient;
    
    @Autowired
    private AIAgentClient.RAGClient ragClient;
    
    @Autowired
    private KnowledgeService knowledgeService;
    
    @Autowired
    private KnowledgeMessageProducer messageProducer;

    /**
     * 多Agent协同处理文档
     */
    public KnowledgeProcessResult processDocument(MultipartFile file, Long userId) {
        try {
            log.info("开始多Agent协同处理文档: {}, 用户: {}", file.getOriginalFilename(), userId);
            
            // 1. 调用文档解析服务
            Result<Map<String, Object>> parseResult = documentParserClient.parseDocument(file);
            if (parseResult.getCode() != 200) {
                return createErrorResult("文档解析失败: " + parseResult.getMessage());
            }
            
            Map<String, Object> parseData = parseResult.getData();
            String content = (String) parseData.get("content");
            
            // 2. 调用文档分析服务进行分类
            Map<String, Object> analysisRequest = new HashMap<>();
            analysisRequest.put("content", content);
            analysisRequest.put("fileName", file.getOriginalFilename());
            
            Result<Map<String, Object>> analysisResult = documentAnalyzerClient.analyzeDocument(analysisRequest);
            if (analysisResult.getCode() != 200) {
                return createErrorResult("文档分析失败: " + analysisResult.getMessage());
            }
            
            Map<String, Object> analysisData = analysisResult.getData();
            String category = (String) analysisData.get("category");
            @SuppressWarnings("unchecked")
            List<String> tags = (List<String>) analysisData.get("tags");
            
            // 3. 调用向量化服务
            Map<String, String> embeddingRequest = new HashMap<>();
            embeddingRequest.put("text", content);
            
            Result<Map<String, Object>> embeddingResult = embeddingClient.generateEmbedding(embeddingRequest);
            if (embeddingResult.getCode() != 200) {
                return createErrorResult("文本向量化失败: " + embeddingResult.getMessage());
            }
            
            // 4. 构建知识库实体
            KnowledgeBase knowledge = buildKnowledgeEntity(parseData, analysisData, userId);
            
            // 5. 构建处理结果
            KnowledgeProcessResult result = new KnowledgeProcessResult();
            result.setKnowledge(knowledge);
            result.setParseResult(parseData);
            result.setClassificationResult(analysisData);
            result.setEmbeddingResult(embeddingResult.getData());
            result.setSuccess(true);
            result.setMessage("多Agent协同处理完成");
            
            log.info("多Agent协同处理完成: {}, 分类: {}, 标签: {}", 
                file.getOriginalFilename(), category, tags);
            
            return result;
            
        } catch (Exception e) {
            log.error("多Agent协同处理失败: {}", file.getOriginalFilename(), e);
            return createErrorResult(e.getMessage());
        }
    }

    /**
     * 异步多Agent协同处理
     * 使用RocketMQ+Temporal实现异步解耦
     */
    public String processDocumentAsync(MultipartFile file, Long userId) {
        try {
            log.info("开始异步多Agent协同处理文档: {}, 用户: {}", file.getOriginalFilename(), userId);
            
            // 1. 先保存文件到临时位置
            String fileName = file.getOriginalFilename();
            String fileType = getFileType(fileName);
            String tempFilePath = saveTempFile(file);
            
            // 2. 创建知识记录（初始状态）
            KnowledgeBase knowledge = new KnowledgeBase();
            knowledge.setUserId(userId);
            knowledge.setTitle(fileName);
            knowledge.setContent(""); // 初始为空，等待处理
            knowledge.setStatus(0); // 待处理状态 (0=PENDING, 1=PROCESSING, 2=COMPLETED, 3=FAILED)
            knowledge.setCreateTime(java.time.LocalDateTime.now());
            knowledge.setSourceUrl(tempFilePath);
            
            // 保存到数据库
            knowledgeService.save(knowledge);
            
            // 3. 发送RocketMQ消息触发异步处理
            KnowledgeProcessingMessage message = KnowledgeProcessingMessage.builder()
                    .knowledgeId(knowledge.getId())
                    .userId(userId)
                    .title(fileName)
                    .content("") // 初始为空
                    .fileType(fileType)
                    .filePath(tempFilePath)
                    .categoryId(null) // 待分类
                    .createTime(java.time.LocalDateTime.now())
                    .retryCount(0)
                    .priority(1)
                    .timeoutMinutes(30)
                    .build();
            
            // 发送消息到RocketMQ
            messageProducer.sendProcessingMessage(message);
            
            String taskId = "task_" + knowledge.getId() + "_" + System.currentTimeMillis();
            log.info("异步处理任务已创建: taskId={}, knowledgeId={}", taskId, knowledge.getId());
            
            return taskId;
            
        } catch (Exception e) {
            log.error("异步文档处理失败", e);
            throw new RuntimeException("异步文档处理失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 获取文件类型
     */
    private String getFileType(String fileName) {
        if (fileName == null) return "unknown";
        String extension = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
        switch (extension) {
            case "pdf": return "pdf";
            case "doc":
            case "docx": return "word";
            case "txt": return "text";
            case "md": return "markdown";
            default: return "unknown";
        }
    }
    
    /**
     * 保存临时文件
     */
    private String saveTempFile(MultipartFile file) {
        try {
            String fileName = file.getOriginalFilename();
            String tempDir = System.getProperty("java.io.tmpdir");
            String tempFilePath = tempDir + "/" + System.currentTimeMillis() + "_" + fileName;
            
            file.transferTo(new java.io.File(tempFilePath));
            return tempFilePath;
        } catch (Exception e) {
            throw new RuntimeException("保存临时文件失败", e);
        }
    }

    /**
     * 多Agent协同问答
     */
    public Map<String, Object> answerWithMultiAgent(String question, Long userId, List<Map<String, Object>> sources) {
        try {
            log.info("开始多Agent协同问答，问题: {}, 用户: {}", question, userId);
            
            // 调用RAG服务
            Map<String, Object> ragRequest = new HashMap<>();
            ragRequest.put("question", question);
            ragRequest.put("context", sources);
            
            Result<Map<String, Object>> ragResult = ragClient.ragAnswer(ragRequest);
            if (ragResult.getCode() != 200) {
                return createRAGErrorResult(question, "RAG问答失败: " + ragResult.getMessage());
            }
            
            Map<String, Object> result = ragResult.getData();
            result.put("userId", userId);
            result.put("timestamp", System.currentTimeMillis());
            
            log.info("多Agent协同问答完成，答案长度: {}", 
                result.get("answer") != null ? result.get("answer").toString().length() : 0);
            
            return result;
            
        } catch (Exception e) {
            log.error("多Agent协同问答异常", e);
            return createRAGErrorResult(question, e.getMessage());
        }
    }

    /**
     * 多轮对话处理
     */
    public Map<String, Object> continueConversationWithMultiAgent(
            String question, List<Map<String, Object>> conversationHistory, 
            List<Map<String, Object>> sources, Long userId) {
        try {
            log.info("开始多Agent协同多轮对话，问题: {}, 用户: {}", question, userId);
            
            // 调用RAG服务进行多轮对话
            Map<String, Object> conversationRequest = new HashMap<>();
            conversationRequest.put("question", question);
            conversationRequest.put("history", conversationHistory);
            conversationRequest.put("context", sources);
            
            Result<Map<String, Object>> result = ragClient.continueConversation(conversationRequest);
            if (result.getCode() != 200) {
                return createRAGErrorResult(question, "多轮对话失败: " + result.getMessage());
            }
            
            Map<String, Object> response = result.getData();
            response.put("userId", userId);
            response.put("timestamp", System.currentTimeMillis());
            
            return response;
            
        } catch (Exception e) {
            log.error("多Agent协同多轮对话异常", e);
            return createRAGErrorResult(question, e.getMessage());
        }
    }

    /**
     * 批量文档处理（异步）
     */
    public List<String> batchProcessDocumentsAsync(List<MultipartFile> files, Long userId) {
        List<String> taskIds = new ArrayList<>();
        
        for (MultipartFile file : files) {
            try {
                String taskId = processDocumentAsync(file, userId);
                taskIds.add(taskId);
            } catch (Exception e) {
                log.error("批量异步处理文档异常: {}", file.getOriginalFilename(), e);
                // 继续处理其他文件
            }
        }
        
        return taskIds;
    }
    
    /**
     * 批量文档处理（同步）
     */
    public List<KnowledgeProcessResult> batchProcessDocuments(List<MultipartFile> files, Long userId) {
        List<KnowledgeProcessResult> results = new ArrayList<>();
        
        for (MultipartFile file : files) {
            try {
                KnowledgeProcessResult result = processDocument(file, userId);
                results.add(result);
            } catch (Exception e) {
                log.error("批量处理文档异常: {}", file.getOriginalFilename(), e);
                results.add(createErrorResult(e.getMessage()));
            }
        }
        
        return results;
    }

    /**
     * 智能知识关联发现
     */
    public List<KnowledgeRelation> discoverKnowledgeRelations(List<KnowledgeBase> knowledgeList) {
        try {
            log.info("开始智能知识关联发现，知识数量: {}", knowledgeList.size());
            
            List<KnowledgeRelation> relations = new ArrayList<>();
            
            // 使用AI Factory的分类Agent分析知识关联
            for (int i = 0; i < knowledgeList.size(); i++) {
                for (int j = i + 1; j < knowledgeList.size(); j++) {
                    KnowledgeBase knowledge1 = knowledgeList.get(i);
                    KnowledgeBase knowledge2 = knowledgeList.get(j);
                    
                    // 分析关联性
                    KnowledgeRelation relation = analyzeRelation(knowledge1, knowledge2);
                    if (relation != null) {
                        relations.add(relation);
                    }
                }
            }
            
            log.info("知识关联发现完成，发现关联数: {}", relations.size());
            return relations;
            
        } catch (Exception e) {
            log.error("知识关联发现异常", e);
            return new ArrayList<>();
        }
    }

    /**
     * 构建知识库实体
     */
    private KnowledgeBase buildKnowledgeEntity(
            Map<String, Object> parseData,
            Map<String, Object> classificationData,
            Long userId) {
        
        KnowledgeBase knowledge = new KnowledgeBase();
        knowledge.setUserId(userId);
        knowledge.setTitle((String) parseData.get("title"));
        knowledge.setContent((String) parseData.get("content"));
        knowledge.setSummary((String) parseData.get("summary"));
        knowledge.setAuthor((String) parseData.get("author"));
        knowledge.setLanguage((String) parseData.get("language"));
        knowledge.setStatus(1);
        knowledge.setViewCount(0);
        knowledge.setLikeCount(0);
        knowledge.setShareCount(0);
        
        // 设置分类和标签
        String category = (String) classificationData.get("category");
        if (category != null) {
            // 这里需要根据分类名称查找或创建分类ID
            // knowledge.setCategoryId(getCategoryIdByName(category));
        }
        
        @SuppressWarnings("unchecked")
        List<String> tags = (List<String>) classificationData.get("tags");
        if (tags != null && !tags.isEmpty()) {
            knowledge.setTags(String.join(",", tags));
        }
        
        return knowledge;
    }

    /**
     * 分析知识关联
     */
    private KnowledgeRelation analyzeRelation(KnowledgeBase knowledge1, KnowledgeBase knowledge2) {
        try {
            // 使用文档分析服务分析关联性
            String combinedContent = knowledge1.getTitle() + " " + knowledge1.getSummary() + 
                                   " " + knowledge2.getTitle() + " " + knowledge2.getSummary();
            
            Map<String, Object> analysisRequest = new HashMap<>();
            analysisRequest.put("content", combinedContent);
            analysisRequest.put("fileName", "关联分析");
            
            Result<Map<String, Object>> relationAnalysis = documentAnalyzerClient.analyzeDocument(analysisRequest);
            
            if (relationAnalysis.getCode() == 200) {
                Map<String, Object> data = relationAnalysis.getData();
                Double confidence = (Double) data.get("confidence");
                
                // 如果置信度高，认为有关联
                if (confidence != null && confidence > 0.7) {
                    KnowledgeRelation relation = new KnowledgeRelation();
                    relation.setSourceId(knowledge1.getId());
                    relation.setTargetId(knowledge2.getId());
                    relation.setRelationType("相关");
                    relation.setConfidence(confidence.toString());
                    relation.setReasoning((String) data.get("reasoning"));
                    return relation;
                }
            }
            
        } catch (Exception e) {
            log.debug("分析知识关联失败", e);
        }
        
        return null;
    }

    /**
     * 创建RAG错误结果
     */
    private Map<String, Object> createRAGErrorResult(String question, String errorMessage) {
        Map<String, Object> result = new HashMap<>();
        result.put("question", question);
        result.put("answer", "抱歉，处理您的问题时发生错误：" + errorMessage);
        result.put("context", "错误信息");
        result.put("sources", new ArrayList<>());
        result.put("confidence", 0.0);
        result.put("success", false);
        result.put("error", errorMessage);
        result.put("timestamp", System.currentTimeMillis());
        return result;
    }

    /**
     * 创建错误结果
     */
    private KnowledgeProcessResult createErrorResult(String errorMessage) {
        KnowledgeProcessResult result = new KnowledgeProcessResult();
        result.setSuccess(false);
        result.setMessage("处理失败: " + errorMessage);
        result.setKnowledge(null);
        result.setParseResult(null);
        result.setClassificationResult(null);
        result.setEmbeddingResult(null);
        return result;
    }

    /**
     * 知识处理结果
     */
    public static class KnowledgeProcessResult {
        private boolean success;
        private String message;
        private KnowledgeBase knowledge;
        private Map<String, Object> parseResult;
        private Map<String, Object> classificationResult;
        private Map<String, Object> embeddingResult;

        // Getters and Setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public KnowledgeBase getKnowledge() { return knowledge; }
        public void setKnowledge(KnowledgeBase knowledge) { this.knowledge = knowledge; }
        public Map<String, Object> getParseResult() { return parseResult; }
        public void setParseResult(Map<String, Object> parseResult) { this.parseResult = parseResult; }
        public Map<String, Object> getClassificationResult() { return classificationResult; }
        public void setClassificationResult(Map<String, Object> classificationResult) { this.classificationResult = classificationResult; }
        public Map<String, Object> getEmbeddingResult() { return embeddingResult; }
        public void setEmbeddingResult(Map<String, Object> embeddingResult) { this.embeddingResult = embeddingResult; }
    }

    /**
     * 知识关联
     */
    public static class KnowledgeRelation {
        private Long sourceId;
        private Long targetId;
        private String relationType;
        private String confidence;
        private String reasoning;

        // Getters and Setters
        public Long getSourceId() { return sourceId; }
        public void setSourceId(Long sourceId) { this.sourceId = sourceId; }
        public Long getTargetId() { return targetId; }
        public void setTargetId(Long targetId) { this.targetId = targetId; }
        public String getRelationType() { return relationType; }
        public void setRelationType(String relationType) { this.relationType = relationType; }
        public String getConfidence() { return confidence; }
        public void setConfidence(String confidence) { this.confidence = confidence; }
        public String getReasoning() { return reasoning; }
        public void setReasoning(String reasoning) { this.reasoning = reasoning; }
    }
}