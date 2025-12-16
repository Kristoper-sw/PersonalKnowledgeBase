package com.pkb.ai.model;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 摘要请求
 */
@Data
public class SummaryRequest {

    /**
     * 模型ID
     */
    @NotBlank(message = "模型ID不能为空")
    private String model;

    /**
     * 待摘要的文本
     */
    @NotBlank(message = "待摘要文本不能为空")
    private String text;

    /**
     * 摘要长度
     */
    private SummaryLength length = SummaryLength.MEDIUM;

    /**
     * 最大令牌数
     */
    private Integer maxTokens = 200;

    /**
     * 温度参数
     */
    private Double temperature = 0.3;

    /**
     * 用户标识
     */
    private String user;

    /**
     * 摘要长度枚举
     */
    public enum SummaryLength {
        SHORT("简短", 50),
        MEDIUM("中等", 150),
        LONG("详细", 300);

        private final String description;
        private final Integer maxTokens;

        SummaryLength(String description, Integer maxTokens) {
            this.description = description;
            this.maxTokens = maxTokens;
        }

        public String getDescription() {
            return description;
        }

        public Integer getMaxTokens() {
            return maxTokens;
        }
    }
}
