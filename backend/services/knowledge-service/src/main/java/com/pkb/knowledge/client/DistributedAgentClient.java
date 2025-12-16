package com.pkb.knowledge.client;

// 这些类通过HTTP调用其他微服务，不需要直接导入
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;

/**
 * 分布式Agent客户端
 * 调用各个独立的Agent服务
 */
@Slf4j
@Component
public class DistributedAgentClient {

    @Autowired
    private RestTemplate restTemplate;

    // 使用服务名称，通过Nacos服务发现自动解析
    private static final String DOCUMENT_PARSER_SERVICE = "http://document-parser-service";
    private static final String DOCUMENT_ANALYZER_SERVICE = "http://document-analyzer-service";
    private static final String EMBEDDING_SERVICE = "http://embedding-agent-service";
    private static final String RAG_SERVICE = "http://rag-agent-service";

    /**
     * 调用DocumentParser服务提取文档内容
     */
    public DocumentParserResult extractDocumentContent(String content, String fileName) {
        try {
            log.info("调用DocumentParser服务: {}", DOCUMENT_PARSER_SERVICE);
            
            DocumentParserRequest request = new DocumentParserRequest();
            request.setContent(content);
            request.setFileName(fileName);
            
            return restTemplate.postForObject(
                    DOCUMENT_PARSER_SERVICE + "/api/document-parser/parse-text",
                    request,
                    DocumentParserResult.class
            );
        } catch (Exception e) {
            log.error("调用DocumentParser服务失败", e);
            return createErrorResult("DocumentParser服务调用失败: " + e.getMessage());
        }
    }

    /**
     * 调用DocumentAnalyzer服务分析文档
     */
    public DocumentAnalysisResult analyzeDocument(String content, String fileName) {
        try {
            log.info("调用DocumentAnalyzer服务: {}", DOCUMENT_ANALYZER_SERVICE);
            
            DocumentAnalyzerRequest request = new DocumentAnalyzerRequest();
            request.setContent(content);
            request.setFileName(fileName);
            
            return restTemplate.postForObject(
                    DOCUMENT_ANALYZER_SERVICE + "/api/document-analyzer/analyze",
                    request,
                    DocumentAnalysisResult.class
            );
        } catch (Exception e) {
            log.error("调用DocumentAnalyzer服务失败", e);
            return createErrorAnalysisResult("DocumentAnalyzer服务调用失败: " + e.getMessage());
        }
    }

    /**
     * 调用EmbeddingAgent服务向量化文档
     */
    public EmbeddingResult embedDocument(String content) {
        try {
            log.info("调用EmbeddingAgent服务: {}", EMBEDDING_SERVICE);
            
            EmbeddingRequest request = new EmbeddingRequest();
            request.setText(content);
            
            return restTemplate.postForObject(
                    EMBEDDING_SERVICE + "/api/embedding/generate",
                    request,
                    EmbeddingResult.class
            );
        } catch (Exception e) {
            log.error("调用EmbeddingAgent服务失败", e);
            return createErrorEmbeddingResult("EmbeddingAgent服务调用失败: " + e.getMessage());
        }
    }

    /**
     * 调用RAGAgent服务进行问答
     */
    public RAGResult answerQuestion(String question, String context) {
        try {
            log.info("调用RAGAgent服务: {}", RAG_SERVICE);
            
            RAGRequest request = new RAGRequest();
            request.setQuestion(question);
            request.setContext(context);
            
            return restTemplate.postForObject(
                    RAG_SERVICE + "/api/rag/answer",
                    request,
                    RAGResult.class
            );
        } catch (Exception e) {
            log.error("调用RAGAgent服务失败", e);
            return createErrorRAGResult("RAGAgent服务调用失败: " + e.getMessage());
        }
    }

    // 内部类定义
    public static class DocumentParserRequest {
        private String content;
        private String fileName;

        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public String getFileName() { return fileName; }
        public void setFileName(String fileName) { this.fileName = fileName; }
    }

    public static class DocumentParserResult {
        private String rawContent;
        private String fileName;
        private String mimeType;
        private long fileSize;
        private boolean success;
        private String error;

        public String getRawContent() { return rawContent; }
        public void setRawContent(String rawContent) { this.rawContent = rawContent; }
        public String getFileName() { return fileName; }
        public void setFileName(String fileName) { this.fileName = fileName; }
        public String getMimeType() { return mimeType; }
        public void setMimeType(String mimeType) { this.mimeType = mimeType; }
        public long getFileSize() { return fileSize; }
        public void setFileSize(long fileSize) { this.fileSize = fileSize; }
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getError() { return error; }
        public void setError(String error) { this.error = error; }
    }

    public static class DocumentAnalyzerRequest {
        private String content;
        private String fileName;

        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public String getFileName() { return fileName; }
        public void setFileName(String fileName) { this.fileName = fileName; }
    }

    public static class EmbeddingRequest {
        private String text;

        public String getText() { return text; }
        public void setText(String text) { this.text = text; }
    }

    public static class EmbeddingResult {
        private List<Double> vector;
        private int dimension;
        private boolean success;
        private String errorMessage;

        public List<Double> getVector() { return vector; }
        public void setVector(List<Double> vector) { this.vector = vector; }
        public int getDimension() { return dimension; }
        public void setDimension(int dimension) { this.dimension = dimension; }
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getErrorMessage() { return errorMessage; }
        public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    }

    public static class RAGRequest {
        private String question;
        private String context;

        public String getQuestion() { return question; }
        public void setQuestion(String question) { this.question = question; }
        public String getContext() { return context; }
        public void setContext(String context) { this.context = context; }
    }

    public static class RAGResult {
        private String answer;
        private List<String> sources;
        private boolean success;
        private String errorMessage;

        public String getAnswer() { return answer; }
        public void setAnswer(String answer) { this.answer = answer; }
        public List<String> getSources() { return sources; }
        public void setSources(List<String> sources) { this.sources = sources; }
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getErrorMessage() { return errorMessage; }
        public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    }

    // 错误结果创建方法
    private DocumentParserResult createErrorResult(String error) {
        DocumentParserResult result = new DocumentParserResult();
        result.setSuccess(false);
        result.setError(error);
        return result;
    }

    private DocumentAnalysisResult createErrorAnalysisResult(String error) {
        DocumentAnalysisResult result = new DocumentAnalysisResult();
        result.setSuccess(false);
        result.setError(error);
        return result;
    }

    private EmbeddingResult createErrorEmbeddingResult(String error) {
        EmbeddingResult result = new EmbeddingResult();
        result.setSuccess(false);
        result.setErrorMessage(error);
        return result;
    }

    private RAGResult createErrorRAGResult(String error) {
        RAGResult result = new RAGResult();
        result.setSuccess(false);
        result.setErrorMessage(error);
        return result;
    }

    // 文档分析结果类
    public static class DocumentAnalysisResult {
        private String title;
        private String summary;
        private String category;
        private List<String> tags;
        private List<String> keywords;
        private boolean success;
        private String error;

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getSummary() { return summary; }
        public void setSummary(String summary) { this.summary = summary; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public List<String> getTags() { return tags; }
        public void setTags(List<String> tags) { this.tags = tags; }
        public List<String> getKeywords() { return keywords; }
        public void setKeywords(List<String> keywords) { this.keywords = keywords; }
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getError() { return error; }
        public void setError(String error) { this.error = error; }
    }
}
