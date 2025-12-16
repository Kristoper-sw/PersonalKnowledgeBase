package com.pkb.document.analyzer;

import com.pkb.ai.client.AIClient;
import com.pkb.ai.factory.AIServiceFactory;
import com.pkb.ai.model.ChatRequest;
import com.pkb.ai.model.ChatResponse;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * 文档分析服务 - 智能分析（解析+分类）
 * 分布式Agent实例，专门负责AI智能分析
 */
@Slf4j
@Service
public class DocumentAnalyzerService {

    @Autowired
    private AIServiceFactory aiServiceFactory;

    /**
     * 智能分析文档内容
     * 一次AI调用完成所有分析：标题、摘要、分类、标签、关键词等
     * @param rawContent 原始文档内容
     * @param fileName 文件名
     * @return 分析结果
     */
    public DocumentAnalysisResult analyzeDocument(String rawContent, String fileName) {
        log.info("开始智能分析文档，文件名: {}, 内容长度: {}", fileName, rawContent.length());
        
        try {
            // 直接调用AI客户端进行智能分析
            String prompt = buildAnalysisPrompt(rawContent, fileName);
            
            AIClient aiClient = aiServiceFactory.getDefaultClient();
            ChatRequest request = new ChatRequest();
            request.setModel("qwen-turbo");

            ChatRequest.ChatMessage systemMessage = new ChatRequest.ChatMessage();
            systemMessage.setRole("system");
            systemMessage.setContent("你是一个专业的文档分析和分类专家，擅长从各种文档中提取结构化信息并进行智能分类。" +
                    "请仔细分析文档内容，提取标题、摘要、关键词、作者、语言、文档类型，并确定最适合的分类和标签。" +
                    "返回JSON格式的结果，包含title、summary、keywords、category、tags、author、language、documentType、confidence、reasoning等字段。");

            ChatRequest.ChatMessage userMessage = new ChatRequest.ChatMessage();
            userMessage.setRole("user");
            userMessage.setContent(prompt);

            request.setMessages(Arrays.asList(systemMessage, userMessage));
            request.setTemperature(0.3);
            request.setMaxTokens(3000);

            ChatResponse response = aiClient.chat(request);

            if (response.getError() == null && response.getContent() != null) {
                DocumentAnalysisResult result = parseAIResponse(response.getContent());
                log.info("文档智能分析完成，标题: {}, 分类: {}, 标签: {}", 
                        result.getTitle(), result.getCategory(), result.getTags());
                return result;
            } else {
                log.error("AI智能分析失败: {}", response.getError());
                return createErrorResult("AI智能分析失败: " + response.getError());
            }
            
        } catch (Exception e) {
            log.error("文档智能分析异常", e);
            return createErrorResult("文档智能分析异常: " + e.getMessage());
        }
    }

    /**
     * 构建分析提示词
     */
    private String buildAnalysisPrompt(String content, String fileName) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请对以下文档内容进行全面分析，提取关键信息并进行分类和标签生成：\n\n");
        prompt.append("文件名：").append(fileName).append("\n\n");
        
        // 限制内容长度，避免超出模型上下文
        String contentPreview = content.length() > 5000 ? content.substring(0, 5000) + "..." : content;
        prompt.append("文档内容：\n").append(contentPreview).append("\n\n");

        prompt.append("请提取以下信息：\n");
        prompt.append("1. 文档标题\n");
        prompt.append("2. 内容摘要（200字以内）\n");
        prompt.append("3. 关键词（5-10个）\n");
        prompt.append("4. 主要分类（选择一个最合适的，例如：技术文档、学术论文、新闻资讯、教程指南、产品说明等）\n");
        prompt.append("5. 相关标签（5-8个关键词）\n");
        prompt.append("6. 作者信息（如果有）\n");
        prompt.append("7. 语言类型（例如：中文、英文）\n");
        prompt.append("8. 文档类型（例如：PDF、Word、TXT、Markdown）\n");
        prompt.append("9. 置信度（0-1之间的数值）\n");
        prompt.append("10. 分类理由（简要说明）\n\n");
        prompt.append("请以JSON格式返回结果。");

        return prompt.toString();
    }

    /**
     * 解析AI响应
     */
    private DocumentAnalysisResult parseAIResponse(String aiResponse) {
        try {
            DocumentAnalysisResult result = new DocumentAnalysisResult();
            JSONObject jsonObject = JSON.parseObject(aiResponse);

            result.setTitle(jsonObject.getString("title"));
            result.setSummary(jsonObject.getString("summary"));
            result.setKeywords(jsonObject.getJSONArray("keywords").toJavaList(String.class));
            result.setCategory(jsonObject.getString("category"));
            result.setTags(jsonObject.getJSONArray("tags").toJavaList(String.class));
            result.setAuthor(jsonObject.getString("author"));
            result.setLanguage(jsonObject.getString("language"));
            result.setDocumentType(jsonObject.getString("documentType"));
            result.setConfidence(jsonObject.getDouble("confidence"));
            result.setReasoning(jsonObject.getString("reasoning"));
            result.setSuccess(true);

            return result;

        } catch (Exception e) {
            log.error("解析AI响应失败: {}", aiResponse, e);
            return createErrorResult("解析AI响应失败: " + e.getMessage());
        }
    }

    /**
     * 创建错误结果
     */
    private DocumentAnalysisResult createErrorResult(String error) {
        DocumentAnalysisResult result = new DocumentAnalysisResult();
        result.setSuccess(false);
        result.setError(error);
        return result;
    }

    /**
     * 批量分析文档
     * @param contents 文档内容列表
     * @param fileNames 文件名列表
     * @return 分析结果列表
     */
    public List<DocumentAnalysisResult> batchAnalyzeDocuments(
            List<String> contents, 
            List<String> fileNames) {
        
        log.info("开始批量分析文档，数量: {}", contents.size());
        
        List<DocumentAnalysisResult> results = new java.util.ArrayList<>();
        
        for (int i = 0; i < contents.size(); i++) {
            String content = contents.get(i);
            String fileName = i < fileNames.size() ? fileNames.get(i) : "document_" + i;
            
            DocumentAnalysisResult result = analyzeDocument(content, fileName);
            results.add(result);
        }
        
        log.info("批量分析完成，成功: {}, 失败: {}", 
                results.stream().mapToInt(r -> r.isSuccess() ? 1 : 0).sum(),
                results.stream().mapToInt(r -> r.isSuccess() ? 0 : 1).sum());
        
        return results;
    }

    /**
     * 获取分析统计信息
     * @return 统计信息
     */
    public AnalysisStats getAnalysisStats() {
        // 这里可以添加统计逻辑，比如处理数量、成功率等
        return AnalysisStats.builder()
                .totalProcessed(0)
                .successCount(0)
                .failureCount(0)
                .averageProcessingTime(0.0)
                .build();
    }

    /**
     * 文档分析结果
     */
    public static class DocumentAnalysisResult {
        private String title;
        private String summary;
        private List<String> keywords;
        private String category;
        private List<String> tags;
        private String author;
        private String language;
        private String documentType;
        private Double confidence;
        private String reasoning;
        private boolean success;
        private String error;

        // 构造函数
        public DocumentAnalysisResult() {}

        // Getters and Setters
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getSummary() { return summary; }
        public void setSummary(String summary) { this.summary = summary; }
        public List<String> getKeywords() { return keywords; }
        public void setKeywords(List<String> keywords) { this.keywords = keywords; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public List<String> getTags() { return tags; }
        public void setTags(List<String> tags) { this.tags = tags; }
        public String getAuthor() { return author; }
        public void setAuthor(String author) { this.author = author; }
        public String getLanguage() { return language; }
        public void setLanguage(String language) { this.language = language; }
        public String getDocumentType() { return documentType; }
        public void setDocumentType(String documentType) { this.documentType = documentType; }
        public Double getConfidence() { return confidence; }
        public void setConfidence(Double confidence) { this.confidence = confidence; }
        public String getReasoning() { return reasoning; }
        public void setReasoning(String reasoning) { this.reasoning = reasoning; }
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getError() { return error; }
        public void setError(String error) { this.error = error; }
    }

    /**
     * 分析统计信息
     */
    public static class AnalysisStats {
        private long totalProcessed;
        private long successCount;
        private long failureCount;
        private double averageProcessingTime;

        // 构造函数
        public AnalysisStats() {}

        // Builder模式
        public static AnalysisStatsBuilder builder() {
            return new AnalysisStatsBuilder();
        }

        public static class AnalysisStatsBuilder {
            private long totalProcessed;
            private long successCount;
            private long failureCount;
            private double averageProcessingTime;

            public AnalysisStatsBuilder totalProcessed(long totalProcessed) {
                this.totalProcessed = totalProcessed;
                return this;
            }

            public AnalysisStatsBuilder successCount(long successCount) {
                this.successCount = successCount;
                return this;
            }

            public AnalysisStatsBuilder failureCount(long failureCount) {
                this.failureCount = failureCount;
                return this;
            }

            public AnalysisStatsBuilder averageProcessingTime(double averageProcessingTime) {
                this.averageProcessingTime = averageProcessingTime;
                return this;
            }

            public AnalysisStats build() {
                AnalysisStats stats = new AnalysisStats();
                stats.totalProcessed = this.totalProcessed;
                stats.successCount = this.successCount;
                stats.failureCount = this.failureCount;
                stats.averageProcessingTime = this.averageProcessingTime;
                return stats;
            }
        }

        // Getters and Setters
        public long getTotalProcessed() { return totalProcessed; }
        public void setTotalProcessed(long totalProcessed) { this.totalProcessed = totalProcessed; }
        public long getSuccessCount() { return successCount; }
        public void setSuccessCount(long successCount) { this.successCount = successCount; }
        public long getFailureCount() { return failureCount; }
        public void setFailureCount(long failureCount) { this.failureCount = failureCount; }
        public double getAverageProcessingTime() { return averageProcessingTime; }
        public void setAverageProcessingTime(double averageProcessingTime) { this.averageProcessingTime = averageProcessingTime; }
    }
}
