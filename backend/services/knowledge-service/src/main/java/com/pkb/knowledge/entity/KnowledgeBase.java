package com.pkb.knowledge.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.pkb.common.mybatis.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 知识库实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("knowledge_base")
public class KnowledgeBase extends BaseEntity {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 标题
     */
    private String title;

    /**
     * 内容
     */
    private String content;

    /**
     * 摘要
     */
    private String summary;

    /**
     * 标签（JSON格式）
     */
    private String tags;

    /**
     * 文件路径
     */
    private String filePath;

    /**
     * 文件名
     */
    private String fileName;

    /**
     * 文件类型
     */
    private String fileType;

    /**
     * 文件大小
     */
    private Long fileSize;

    /**
     * MIME类型
     */
    private String mimeType;

    /**
     * 来源URL
     */
    private String sourceUrl;

    /**
     * 作者
     */
    private String author;

    /**
     * 发布日期
     */
    private Date publishDate;

    /**
     * 语言
     */
    private String language;

    /**
     * 状态：1-正常，0-草稿，-1-已删除
     */
    private Integer status;

    /**
     * 浏览次数
     */
    private Integer viewCount;

    /**
     * 点赞次数
     */
    private Integer likeCount;

    /**
     * 分享次数
     */
    private Integer shareCount;
}
