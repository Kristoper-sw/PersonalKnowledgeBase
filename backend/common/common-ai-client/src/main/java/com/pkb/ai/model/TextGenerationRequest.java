package com.pkb.ai.model;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;

/**
 * 文本生成请求
 */
@Data
public class TextGenerationRequest {

    /**
     * 模型ID
     */
    @NotBlank(message = "模型ID不能为空")
    private String model;

    /**
     * 提示词
     */
    @NotBlank(message = "提示词不能为空")
    private String prompt;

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
     * 额外参数
     */
    private Map<String, Object> extraParams;
}
