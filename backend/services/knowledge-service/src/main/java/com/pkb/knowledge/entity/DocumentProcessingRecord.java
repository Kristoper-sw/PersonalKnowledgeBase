package com.pkb.knowledge.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文档处理记录实体
 * 记录文档处理的各个步骤和结果
 */
@Data
@TableName("document_processing_record")
public class DocumentProcessingRecord {

    /**
     * 记录ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 文档ID
     */
    private Long documentId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 处理流程ID
     */
    private String processId;

    /**
     * 当前步骤：PARSING-解析中，ANALYZING-分析中，EMBEDDING-向量化中，COMPLETED-完成，FAILED-失败
     */
    private String currentStep;

    /**
     * 状态：0-处理中，1-成功，2-失败
     */
    private Integer status;

    /**
     * 进度（0-100）
     */
    private Integer progress;

    /**
     * 解析结果（JSON格式）
     */
    private String parseResult;

    /**
     * 分析结果（JSON格式）
     */
    private String analyzeResult;

    /**
     * 向量化结果（JSON格式）
     */
    private String embeddingResult;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 逻辑删除：0-未删除，1-已删除
     */
    @TableLogic
    private Integer deleted;

    /**
     * 处理步骤常量
     */
    public static class Step {
        public static final String PARSING = "PARSING";         // 解析中
        public static final String ANALYZING = "ANALYZING";     // 分析中
        public static final String EMBEDDING = "EMBEDDING";     // 向量化中
        public static final String COMPLETED = "COMPLETED";     // 完成
        public static final String FAILED = "FAILED";           // 失败
    }

    /**
     * 状态常量
     */
    public static class Status {
        public static final int PROCESSING = 0;  // 处理中
        public static final int SUCCESS = 1;     // 成功
        public static final int FAILED = 2;      // 失败
    }
}

