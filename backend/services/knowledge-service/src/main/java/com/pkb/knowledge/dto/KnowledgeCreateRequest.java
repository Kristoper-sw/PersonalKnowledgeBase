package com.pkb.knowledge.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 知识创建请求DTO
 */
@Data
public class KnowledgeCreateRequest {

    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题长度不能超过200个字符")
    private String title;

    @NotBlank(message = "内容不能为空")
    private String content;

    @NotNull(message = "分类ID不能为空")
    private Long categoryId;

    private String summary;

    private List<String> tags;

    private String sourceUrl;

    private String author;

    private String language = "zh-CN";
}
