package com.pkb.common.client;

import com.pkb.common.core.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * AI Factory服务Feign客户端
 */
@FeignClient(name = "ai-factory")
public interface AIFactoryClient {

    /**
     * 聊天对话
     */
    @PostMapping("/api/ai/chat")
    Result<ChatResponse> chat(@RequestBody ChatRequest request);

    /**
     * 文本嵌入
     */
    @PostMapping("/api/ai/embedding")
    Result<EmbeddingResponse> generateEmbedding(@RequestBody EmbeddingRequest request);

    /**
     * 聊天请求
     */
    class ChatRequest {
        private String model;
        private List<ChatMessage> messages;
        private Double temperature;
        private Integer maxTokens;

        // 构造函数
        public ChatRequest() {}

        public ChatRequest(String model, List<ChatMessage> messages, Double temperature, Integer maxTokens) {
            this.model = model;
            this.messages = messages;
            this.temperature = temperature;
            this.maxTokens = maxTokens;
        }

        // Getters and Setters
        public String getModel() { return model; }
        public void setModel(String model) { this.model = model; }
        public List<ChatMessage> getMessages() { return messages; }
        public void setMessages(List<ChatMessage> messages) { this.messages = messages; }
        public Double getTemperature() { return temperature; }
        public void setTemperature(Double temperature) { this.temperature = temperature; }
        public Integer getMaxTokens() { return maxTokens; }
        public void setMaxTokens(Integer maxTokens) { this.maxTokens = maxTokens; }
    }

    /**
     * 聊天消息
     */
    class ChatMessage {
        private String role;
        private String content;

        // 构造函数
        public ChatMessage() {}

        public ChatMessage(String role, String content) {
            this.role = role;
            this.content = content;
        }

        // Getters and Setters
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
    }

    /**
     * 聊天响应
     */
    class ChatResponse {
        private String content;
        private String error;

        // 构造函数
        public ChatResponse() {}

        // Getters and Setters
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public String getError() { return error; }
        public void setError(String error) { this.error = error; }
    }

    /**
     * 嵌入请求
     */
    class EmbeddingRequest {
        private String model;
        private String text;

        // 构造函数
        public EmbeddingRequest() {}

        public EmbeddingRequest(String model, String text) {
            this.model = model;
            this.text = text;
        }

        // Getters and Setters
        public String getModel() { return model; }
        public void setModel(String model) { this.model = model; }
        public String getText() { return text; }
        public void setText(String text) { this.text = text; }
    }

    /**
     * 嵌入响应
     */
    class EmbeddingResponse {
        private List<Double> embedding;
        private String error;

        // 构造函数
        public EmbeddingResponse() {}

        // Getters and Setters
        public List<Double> getEmbedding() { return embedding; }
        public void setEmbedding(List<Double> embedding) { this.embedding = embedding; }
        public String getError() { return error; }
        public void setError(String error) { this.error = error; }
    }
}
