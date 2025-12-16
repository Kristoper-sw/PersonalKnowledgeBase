package com.pkb.ai.model;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * AI模型信息
 */
@Data
@AllArgsConstructor
public class AIModel {

    /**
     * 模型ID
     */
    private String modelId;

    /**
     * 模型名称
     */
    private String name;

    /**
     * 提供商
     */
    private AIProvider provider;

    /**
     * 模型类型
     */
    private ModelType type;

    /**
     * 最大令牌数
     */
    private Integer maxTokens;

    /**
     * 是否支持流式输出
     */
    private Boolean supportsStreaming;

    /**
     * 是否支持嵌入
     */
    private Boolean supportsEmbedding;

    /**
     * 是否支持聊天
     */
    private Boolean supportsChat;

    /**
     * 是否支持文本生成
     */
    private Boolean supportsTextGeneration;

    /**
     * 模型描述
     */
    private String description;

    /**
     * 模型类型枚举
     */
    public enum ModelType {
        TEXT_GENERATION("文本生成"),
        CHAT("聊天对话"),
        EMBEDDING("文本嵌入"),
        MULTIMODAL("多模态");

        private final String description;

        ModelType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}
