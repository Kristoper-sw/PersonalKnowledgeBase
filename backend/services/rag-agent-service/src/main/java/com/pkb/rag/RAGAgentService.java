package com.pkb.rag;

import com.pkb.ai.client.AIClient;
import com.pkb.ai.factory.AIServiceFactory;
import com.pkb.ai.model.ChatRequest;
import com.pkb.ai.model.ChatResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * RAG问答服务 - 专门负责智能问答
 * 分布式Agent实例，专门负责RAG问答处理
 */
@Slf4j
@Service
public class RAGAgentService {

    @Autowired
    private AIServiceFactory aiServiceFactory;

    /**
     * RAG问答
     * @param question 用户问题
     * @param context 上下文信息
     * @return 问答结果
     */
    public RAGResult answerQuestion(String question, String context) {
        log.info("开始RAG问答，问题长度: {}, 上下文长度: {}", question.length(), context.length());
        
        try {
            // 直接调用AI客户端进行RAG问答
            AIClient aiClient = aiServiceFactory.getDefaultClient();
            
            String prompt = buildRAGPrompt(question, context);
            
            ChatRequest request = new ChatRequest();
            request.setModel("qwen-turbo");

            ChatRequest.ChatMessage systemMessage = new ChatRequest.ChatMessage();
            systemMessage.setRole("system");
            systemMessage.setContent("你是一个专业的智能助手，能够基于提供的上下文信息回答用户问题。" +
                    "请仔细阅读上下文内容，结合你的知识，给出准确、有用的回答。" +
                    "如果上下文中没有相关信息，请诚实说明。");

            ChatRequest.ChatMessage userMessage = new ChatRequest.ChatMessage();
            userMessage.setRole("user");
            userMessage.setContent(prompt);

            request.setMessages(Arrays.asList(systemMessage, userMessage));
            request.setTemperature(0.3);
            request.setMaxTokens(2000);

            ChatResponse response = aiClient.chat(request);

            if (response.getError() == null && response.getContent() != null) {
                RAGResult result = new RAGResult();
                result.setSuccess(true);
                result.setAnswer(response.getContent());
                result.setSources(Arrays.asList("上下文信息"));
                result.setErrorMessage(null);
                
                log.info("RAG问答成功，答案长度: {}", result.getAnswer().length());
                return result;
            } else {
                log.error("RAG问答失败: {}", response.getError());
                return createErrorResult("RAG问答失败: " + response.getError());
            }
            
        } catch (Exception e) {
            log.error("RAG问答异常", e);
            return createErrorResult("RAG问答异常: " + e.getMessage());
        }
    }

    /**
     * 继续对话
     * @param question 用户问题
     * @param context 上下文信息
     * @param history 历史对话
     * @return 问答结果
     */
    public RAGResult continueConversation(String question, String context, List<String> history) {
        log.info("继续对话，问题长度: {}, 上下文长度: {}, 历史条数: {}", 
                question.length(), context.length(), history.size());
        
        try {
            // 构建包含历史对话的上下文
            StringBuilder fullContext = new StringBuilder(context);
            if (history != null && !history.isEmpty()) {
                fullContext.append("\n\n历史对话：\n");
                for (String h : history) {
                    fullContext.append(h).append("\n");
                }
            }
            
            return answerQuestion(question, fullContext.toString());
            
        } catch (Exception e) {
            log.error("对话继续异常", e);
            return createErrorResult("对话继续异常: " + e.getMessage());
        }
    }

    /**
     * 批量问答
     * @param questions 问题列表
     * @param contexts 上下文列表
     * @return 问答结果列表
     */
    public List<RAGResult> batchAnswerQuestions(List<String> questions, List<String> contexts) {
        log.info("开始批量问答，问题数量: {}", questions.size());
        
        List<RAGResult> results = new java.util.ArrayList<>();
        
        for (int i = 0; i < questions.size(); i++) {
            String question = questions.get(i);
            String context = i < contexts.size() ? contexts.get(i) : "";
            
            RAGResult result = answerQuestion(question, context);
            results.add(result);
        }
        
        long successCount = results.stream().mapToLong(r -> r.isSuccess() ? 1 : 0).sum();
        log.info("批量问答完成，成功: {}, 失败: {}", successCount, questions.size() - successCount);
        
        return results;
    }

    /**
     * 获取RAG统计信息
     * @return 统计信息
     */
    public RAGStats getRAGStats() {
        // 这里可以添加统计逻辑
        return RAGStats.builder()
                .totalQuestions(0)
                .successCount(0)
                .failureCount(0)
                .averageResponseTime(0.0)
                .build();
    }

    /**
     * 构建RAG提示词
     */
    private String buildRAGPrompt(String question, String context) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("基于以下上下文信息回答用户问题：\n\n");
        prompt.append("上下文信息：\n").append(context).append("\n\n");
        prompt.append("用户问题：").append(question).append("\n\n");
        prompt.append("请基于上下文信息给出准确、有用的回答。");
        return prompt.toString();
    }

    /**
     * 创建错误结果
     */
    private RAGResult createErrorResult(String error) {
        RAGResult result = new RAGResult();
        result.setSuccess(false);
        result.setErrorMessage(error);
        return result;
    }

    /**
     * RAG问答结果
     */
    public static class RAGResult {
        private String answer;
        private List<String> sources;
        private boolean success;
        private String errorMessage;

        // 构造函数
        public RAGResult() {}

        // Getters and Setters
        public String getAnswer() { return answer; }
        public void setAnswer(String answer) { this.answer = answer; }
        public List<String> getSources() { return sources; }
        public void setSources(List<String> sources) { this.sources = sources; }
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getErrorMessage() { return errorMessage; }
        public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    }

    /**
     * RAG统计信息
     */
    public static class RAGStats {
        private long totalQuestions;
        private long successCount;
        private long failureCount;
        private double averageResponseTime;

        // 构造函数
        public RAGStats() {}

        // Builder模式
        public static RAGStatsBuilder builder() {
            return new RAGStatsBuilder();
        }

        public static class RAGStatsBuilder {
            private long totalQuestions;
            private long successCount;
            private long failureCount;
            private double averageResponseTime;

            public RAGStatsBuilder totalQuestions(long totalQuestions) {
                this.totalQuestions = totalQuestions;
                return this;
            }

            public RAGStatsBuilder successCount(long successCount) {
                this.successCount = successCount;
                return this;
            }

            public RAGStatsBuilder failureCount(long failureCount) {
                this.failureCount = failureCount;
                return this;
            }

            public RAGStatsBuilder averageResponseTime(double averageResponseTime) {
                this.averageResponseTime = averageResponseTime;
                return this;
            }

            public RAGStats build() {
                RAGStats stats = new RAGStats();
                stats.totalQuestions = this.totalQuestions;
                stats.successCount = this.successCount;
                stats.failureCount = this.failureCount;
                stats.averageResponseTime = this.averageResponseTime;
                return stats;
            }
        }

        // Getters and Setters
        public long getTotalQuestions() { return totalQuestions; }
        public void setTotalQuestions(long totalQuestions) { this.totalQuestions = totalQuestions; }
        public long getSuccessCount() { return successCount; }
        public void setSuccessCount(long successCount) { this.successCount = successCount; }
        public long getFailureCount() { return failureCount; }
        public void setFailureCount(long failureCount) { this.failureCount = failureCount; }
        public double getAverageResponseTime() { return averageResponseTime; }
        public void setAverageResponseTime(double averageResponseTime) { this.averageResponseTime = averageResponseTime; }
    }
}
