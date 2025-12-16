package com.pkb.ai.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * 聊天请求
 */
@Data
public class ChatRequest {

    /**
     * 模型ID
     */
    @NotBlank(message = "模型ID不能为空")
    private String model;

    /**
     * 消息列表
     */
    @NotNull(message = "消息列表不能为空")
    private List<ChatMessage> messages;

    /**
     * 最大令牌数
     */
    private Integer maxTokens = 1000;

    /**
     * 温度参数 (0.0-2.0)
     */
    private Double temperature = 0.7;

    /**
     * Top-p参数 (0.0-1.0)
     */
    private Double topP = 1.0;

    /**
     * 频率惩罚 (-2.0-2.0)
     */
    private Double frequencyPenalty = 0.0;

    /**
     * 存在惩罚 (-2.0-2.0)
     */
    private Double presencePenalty = 0.0;

    /**
     * 停止词
     */
    private List<String> stop;

    /**
     * 流式输出
     */
    private Boolean stream = false;

    /**
     * 用户标识
     */
    private String user;

    /**
     * 系统提示
     */
    private String systemPrompt;

    /**
     * 额外参数
     */
    private Map<String, Object> extraParams;

    /**
     * 聊天消息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChatMessage {
        /**
         * 角色：system, user, assistant
         */
        @NotBlank(message = "角色不能为空")
        private String role;

        /**
         * 消息内容
         */
        @NotBlank(message = "消息内容不能为空")
        private String content;

        /**
         * 消息名称（可选）
         */
        private String name;

        /**
         * 函数调用（可选）
         */
        private FunctionCall functionCall;

        /**
         * 函数调用结果（可选）
         */
        private String functionResult;
    }

    /**
     * 函数调用
     */
    @Data
    public static class FunctionCall {
        private String name;
        private String arguments;
    }
}
