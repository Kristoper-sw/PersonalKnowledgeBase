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
 * OpenAI客户端实现
 */
@Slf4j
@Component
public class OpenAIClient implements AIClient {

    @Value("${ai.openai.api-key}")
    private String apiKey;

    @Value("${ai.openai.base-url}")
    private String baseUrl;

    @Value("${ai.openai.timeout:30000}")
    private int timeout;

    @Value("${ai.openai.max-retries:3}")
    private int maxRetries;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public OpenAIClient() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public TextGenerationResponse generateText(TextGenerationRequest request) {
        try {
            String url = baseUrl + "/v1/completions";
            
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", request.getModel());
            requestBody.put("prompt", request.getPrompt());
            requestBody.put("max_tokens", request.getMaxTokens());
            requestBody.put("temperature", request.getTemperature());
            requestBody.put("top_p", request.getTopP());
            requestBody.put("frequency_penalty", request.getFrequencyPenalty());
            requestBody.put("presence_penalty", request.getPresencePenalty());
            requestBody.put("stream", request.getStream());
            requestBody.put("user", request.getUser());

            HttpHeaders headers = createHeaders();
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                Map<String, Object> responseBody = response.getBody();
                List<Map<String, Object>> choices = (List<Map<String, Object>>) responseBody.get("choices");
                if (choices != null && !choices.isEmpty()) {
                    String text = (String) choices.get(0).get("text");
                    return new TextGenerationResponse(text, null, null);
                }
            }
            
            return new TextGenerationResponse("", "生成失败", null);
        } catch (Exception e) {
            log.error("OpenAI文本生成失败", e);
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
            String url = baseUrl + "/v1/embeddings";
            
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", request.getModel());
            requestBody.put("input", request.getText());

            HttpHeaders headers = createHeaders();
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                Map<String, Object> responseBody = response.getBody();
                List<Map<String, Object>> data = (List<Map<String, Object>>) responseBody.get("data");
                if (data != null && !data.isEmpty()) {
                    List<Double> embedding = (List<Double>) data.get(0).get("embedding");
                    return new TextEmbeddingResponse(embedding, null, null);
                }
            }
            
            return new TextEmbeddingResponse(Collections.emptyList(), "嵌入生成失败", null);
        } catch (Exception e) {
            log.error("OpenAI嵌入生成失败", e);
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
            String url = baseUrl + "/v1/chat/completions";
            
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", request.getModel());
            requestBody.put("messages", convertMessages(request.getMessages()));
            requestBody.put("max_tokens", request.getMaxTokens());
            requestBody.put("temperature", request.getTemperature());
            requestBody.put("top_p", request.getTopP());
            requestBody.put("frequency_penalty", request.getFrequencyPenalty());
            requestBody.put("presence_penalty", request.getPresencePenalty());
            requestBody.put("stream", request.getStream());
            requestBody.put("user", request.getUser());

            HttpHeaders headers = createHeaders();
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                Map<String, Object> responseBody = response.getBody();
                List<Map<String, Object>> choices = (List<Map<String, Object>>) responseBody.get("choices");
                if (choices != null && !choices.isEmpty()) {
                    Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
                    String content = (String) message.get("content");
                    return new ChatResponse(content, null, null);
                }
            }
            
            return new ChatResponse("", "聊天失败", null);
        } catch (Exception e) {
            log.error("OpenAI聊天失败", e);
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
        return AIProvider.OPENAI;
    }

    @Override
    public List<AIModel> getSupportedModels() {
        // 返回支持的模型列表
        List<AIModel> models = new ArrayList<>();
        models.add(new AIModel("gpt-3.5-turbo", "GPT-3.5 Turbo", AIProvider.OPENAI, 
                AIModel.ModelType.CHAT, 4096, true, false, true, true, "GPT-3.5 Turbo模型"));
        models.add(new AIModel("gpt-4", "GPT-4", AIProvider.OPENAI, 
                AIModel.ModelType.CHAT, 8192, true, false, true, true, "GPT-4模型"));
        models.add(new AIModel("text-embedding-ada-002", "Text Embedding Ada 002", AIProvider.OPENAI, 
                AIModel.ModelType.EMBEDDING, 8191, false, true, false, false, "文本嵌入模型"));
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
        return headers;
    }

    private List<Map<String, String>> convertMessages(List<ChatRequest.ChatMessage> messages) {
        List<Map<String, String>> result = new ArrayList<>();
        for (ChatRequest.ChatMessage message : messages) {
            Map<String, String> msg = new HashMap<>();
            msg.put("role", message.getRole());
            msg.put("content", message.getContent());
            result.add(msg);
        }
        return result;
    }
}
