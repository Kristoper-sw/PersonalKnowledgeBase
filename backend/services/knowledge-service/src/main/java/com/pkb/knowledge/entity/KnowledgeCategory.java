package com.pkb.knowledge.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.pkb.common.mybatis.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 知识分类实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("knowledge_categories")
public class KnowledgeCategory extends BaseEntity {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 分类名称
     */
    private String name;

    /**
     * 父分类ID
     */
    private Long parentId;

    /**
     * 分类描述
     */
    private String description;

    /**
     * 排序
     */
    private Integer sortOrder;
}
