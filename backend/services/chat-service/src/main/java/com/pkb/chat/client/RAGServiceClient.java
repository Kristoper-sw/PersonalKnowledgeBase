package com.pkb.chat.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * RAG服务Feign客户端
 */
@FeignClient(name = "rag-agent-service")
public interface RAGServiceClient {

    /**
     * 调用RAG问答服务
     */
    @PostMapping("/api/rag/answer")
    RAGResult answer(@RequestBody RAGRequest request);

    /**
     * RAG请求DTO - 与rag-agent-service保持一致
     */
    class RAGRequest {
        private String question;
        private String context;

        // 构造函数
        public RAGRequest() {}

        public RAGRequest(String question, String context) {
            this.question = question;
            this.context = context;
        }

        // Getters and Setters
        public String getQuestion() { return question; }
        public void setQuestion(String question) { this.question = question; }
        public String getContext() { return context; }
        public void setContext(String context) { this.context = context; }
    }

    /**
     * RAG结果DTO - 与rag-agent-service保持一致
     */
    class RAGResult {
        private String answer;
        private java.util.List<String> sources;
        private boolean success;
        private String errorMessage;

        // 构造函数
        public RAGResult() {}

        // Getters and Setters
        public String getAnswer() { return answer; }
        public void setAnswer(String answer) { this.answer = answer; }
        public java.util.List<String> getSources() { return sources; }
        public void setSources(java.util.List<String> sources) { this.sources = sources; }
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getErrorMessage() { return errorMessage; }
        public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    }
}
