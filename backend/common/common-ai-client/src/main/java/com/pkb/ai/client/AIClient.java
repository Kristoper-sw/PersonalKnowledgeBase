package com.pkb.ai.client;

import com.pkb.ai.model.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * AI客户端接口
 */
public interface AIClient {

    /**
     * 文本生成
     *
     * @param request 文本生成请求
     * @return 文本生成响应
     */
    TextGenerationResponse generateText(TextGenerationRequest request);

    /**
     * 异步文本生成
     *
     * @param request 文本生成请求
     * @return 异步文本生成响应
     */
    CompletableFuture<TextGenerationResponse> generateTextAsync(TextGenerationRequest request);

    /**
     * 文本嵌入
     *
     * @param request 文本嵌入请求
     * @return 文本嵌入响应
     */
    TextEmbeddingResponse generateEmbedding(TextEmbeddingRequest request);

    /**
     * 异步文本嵌入
     *
     * @param request 文本嵌入请求
     * @return 异步文本嵌入响应
     */
    CompletableFuture<TextEmbeddingResponse> generateEmbeddingAsync(TextEmbeddingRequest request);

    /**
     * 聊天对话
     *
     * @param request 聊天请求
     * @return 聊天响应
     */
    ChatResponse chat(ChatRequest request);

    /**
     * 异步聊天对话
     *
     * @param request 聊天请求
     * @return 异步聊天响应
     */
    CompletableFuture<ChatResponse> chatAsync(ChatRequest request);

    /**
     * 流式聊天对话
     *
     * @param request 聊天请求
     * @param callback 流式回调
     */
    void chatStream(ChatRequest request, StreamCallback<ChatResponse> callback);

    /**
     * 文本分类
     *
     * @param request 分类请求
     * @return 分类响应
     */
    ClassificationResponse classify(ClassificationRequest request);

    /**
     * 文本摘要
     *
     * @param request 摘要请求
     * @return 摘要响应
     */
    SummaryResponse summarize(SummaryRequest request);

    /**
     * 文本翻译
     *
     * @param request 翻译请求
     * @return 翻译响应
     */
    TranslationResponse translate(TranslationRequest request);

    /**
     * 获取支持的模型列表
     *
     * @return 模型列表
     */
    List<AIModel> getSupportedModels();

    /**
     * 检查服务是否可用
     *
     * @return 是否可用
     */
    boolean isAvailable();

    /**
     * 获取提供商信息
     *
     * @return 提供商
     */
    AIProvider getProvider();
}
