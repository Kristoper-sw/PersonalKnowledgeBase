package com.pkb.ai.client.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pkb.ai.client.AIClient;
import com.pkb.ai.model.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 * 阿里通义千问客户端实现
 */
@Slf4j
@Component
public class QwenClient implements AIClient {

    @Value("${ai.qwen.api-key}")
    private String apiKey;

    @Value("${ai.qwen.base-url}")
    private String baseUrl;

    @Value("${ai.qwen.timeout:30000}")
    private int timeout;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public QwenClient() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public TextGenerationResponse generateText(TextGenerationRequest request) {
        try {
            String url = baseUrl + "/api/v1/services/aigc/text-generation/generation";
            
            Map<String, Object> requestBody = new HashMap<>();
            Map<String, Object> input = new HashMap<>();
            Map<String, Object> parameters = new HashMap<>();
            
            input.put("prompt", request.getPrompt());
            parameters.put("result_format", "text");
            parameters.put("max_tokens", request.getMaxTokens());
            parameters.put("temperature", request.getTemperature());
            parameters.put("top_p", request.getTopP());
            
            requestBody.put("model", request.getModel());
            requestBody.put("input", input);
            requestBody.put("parameters", parameters);

            HttpHeaders headers = createHeaders();
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                Map<String, Object> responseBody = response.getBody();
                Map<String, Object> output = (Map<String, Object>) responseBody.get("output");
                if (output != null) {
                    String text = (String) output.get("text");
                    return new TextGenerationResponse(text, null, null);
                }
            }
            
            return new TextGenerationResponse("", "生成失败", null);
        } catch (Exception e) {
            log.error("通义千问文本生成失败", e);
            return new TextGenerationResponse("", "生成失败: " + e.getMessage(), null);
        }
    }

    @Override
    public CompletableFuture<TextGenerationResponse> generateTextAsync(TextGenerationRequest request) {
        return CompletableFuture.supplyAsync(() -> generateText(request));
    }

    @Override
    public TextEmbeddingResponse generateEmbedding(TextEmbeddingRequest request) {
        try {
            // 使用OpenAI兼容模式的端点
            String url = baseUrl + "/compatible-mode/v1/embeddings";
            
            // 映射模型名称到通义千问的实际模型
            String modelName = mapModelName(request.getModel());
            
            Map<String, Object> requestBody = new HashMap<>();
            
            // 使用OpenAI兼容格式
            requestBody.put("model", modelName);
            requestBody.put("input", request.getText());
            requestBody.put("dimensions", 1024); // 指定向量维度
            requestBody.put("encoding_format", "float");

            HttpHeaders headers = createHeaders();
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                Map<String, Object> responseBody = response.getBody();
                if (responseBody != null) {
                    // 根据OpenAI兼容格式解析响应
                    List<Map<String, Object>> data = (List<Map<String, Object>>) responseBody.get("data");
                    if (data != null && !data.isEmpty()) {
                        Map<String, Object> embeddingData = data.get(0);
                        List<Double> embedding = (List<Double>) embeddingData.get("embedding");
                        if (embedding != null) {
                            return new TextEmbeddingResponse(embedding, null, null);
                        }
                    }
                }
            }
            
            return new TextEmbeddingResponse(Collections.emptyList(), "嵌入生成失败", null);
        } catch (Exception e) {
            log.error("通义千问嵌入生成失败", e);
            return new TextEmbeddingResponse(Collections.emptyList(), "嵌入生成失败: " + e.getMessage(), null);
        }
    }

    @Override
    public CompletableFuture<TextEmbeddingResponse> generateEmbeddingAsync(TextEmbeddingRequest request) {
        return CompletableFuture.supplyAsync(() -> generateEmbedding(request));
    }

    @Override
    public ChatResponse chat(ChatRequest request) {
        try {
            String url = baseUrl + "/api/v1/services/aigc/text-generation/generation";
            
            Map<String, Object> requestBody = new HashMap<>();
            Map<String, Object> input = new HashMap<>();
            Map<String, Object> parameters = new HashMap<>();
            
            // 构建消息历史
            StringBuilder prompt = new StringBuilder();
            for (ChatRequest.ChatMessage message : request.getMessages()) {
                if ("system".equals(message.getRole())) {
                    prompt.append("系统: ").append(message.getContent()).append("\n");
                } else if ("user".equals(message.getRole())) {
                    prompt.append("用户: ").append(message.getContent()).append("\n");
                } else if ("assistant".equals(message.getRole())) {
                    prompt.append("助手: ").append(message.getContent()).append("\n");
                }
            }
            prompt.append("助手: ");
            
            input.put("prompt", prompt.toString());
            parameters.put("result_format", "text");
            parameters.put("max_tokens", request.getMaxTokens());
            parameters.put("temperature", request.getTemperature());
            parameters.put("top_p", request.getTopP());
            
            requestBody.put("model", request.getModel());
            requestBody.put("input", input);
            requestBody.put("parameters", parameters);

            HttpHeaders headers = createHeaders();
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                Map<String, Object> responseBody = response.getBody();
                Map<String, Object> output = (Map<String, Object>) responseBody.get("output");
                if (output != null) {
                    String text = (String) output.get("text");
                    return new ChatResponse(text, null, null);
                }
            }
            
            return new ChatResponse("", "聊天失败", null);
        } catch (Exception e) {
            log.error("通义千问聊天失败", e);
            return new ChatResponse("", "聊天失败: " + e.getMessage(), null);
        }
    }

    @Override
    public CompletableFuture<ChatResponse> chatAsync(ChatRequest request) {
        return CompletableFuture.supplyAsync(() -> chat(request));
    }

    @Override
    public void chatStream(ChatRequest request, StreamCallback<ChatResponse> callback) {
        // 流式聊天实现
        // TODO: 实现流式聊天
    }

    @Override
    public ClassificationResponse classify(ClassificationRequest request) {
        // 分类实现
        // TODO: 实现文本分类
        return new ClassificationResponse(Collections.emptyList(), "分类失败");
    }

    @Override
    public SummaryResponse summarize(SummaryRequest request) {
        // 摘要实现
        // TODO: 实现文本摘要
        return new SummaryResponse("", "摘要失败");
    }

    @Override
    public TranslationResponse translate(TranslationRequest request) {
        // 翻译实现
        // TODO: 实现文本翻译
        return new TranslationResponse("", "翻译失败");
    }

    @Override
    public AIProvider getProvider() {
        return AIProvider.ALIBABA_AI;
    }

    @Override
    public List<AIModel> getSupportedModels() {
        // 返回支持的模型列表
        List<AIModel> models = new ArrayList<>();
        models.add(new AIModel("qwen-turbo", "通义千问-Turbo", AIProvider.ALIBABA_AI, 
                AIModel.ModelType.CHAT, 6000, true, false, true, true, "通义千问Turbo模型"));
        models.add(new AIModel("qwen-plus", "通义千问-Plus", AIProvider.ALIBABA_AI, 
                AIModel.ModelType.CHAT, 30000, true, false, true, true, "通义千问Plus模型"));
        models.add(new AIModel("qwen-max", "通义千问-Max", AIProvider.ALIBABA_AI, 
                AIModel.ModelType.CHAT, 6000, true, false, true, true, "通义千问Max模型"));
        models.add(new AIModel("text-embedding-v1", "通义千问嵌入模型", AIProvider.ALIBABA_AI, 
                AIModel.ModelType.EMBEDDING, 2048, false, true, false, false, "文本嵌入模型"));
        return models;
    }

    @Override
    public boolean isAvailable() {
        // 简单的可用性检查
        return apiKey != null && !apiKey.isEmpty();
    }

    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + apiKey);
        headers.set("X-DashScope-SSE", "disable");
        return headers;
    }
    
    /**
     * 映射模型名称到通义千问的实际模型
     */
    private String mapModelName(String model) {
        switch (model) {
            case "qwen-turbo":
            case "qwen-plus":
            case "qwen-max":
                return "text-embedding-v4"; // 使用最新的v4模型
            default:
                return "text-embedding-v4"; // 默认使用text-embedding-v4
        }
    }
}
