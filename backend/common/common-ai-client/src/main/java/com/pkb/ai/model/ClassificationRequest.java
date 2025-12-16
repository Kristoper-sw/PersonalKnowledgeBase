package com.pkb.ai.model;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 分类请求
 */
@Data
public class ClassificationRequest {

    /**
     * 模型ID
     */
    @NotBlank(message = "模型ID不能为空")
    private String model;

    /**
     * 待分类的文本
     */
    @NotBlank(message = "待分类文本不能为空")
    private String text;

    /**
     * 分类标签列表
     */
    @NotNull(message = "分类标签不能为空")
    private List<String> labels;

    /**
     * 温度参数
     */
    private Double temperature = 0.0;

    /**
     * 用户标识
     */
    private String user;
}
