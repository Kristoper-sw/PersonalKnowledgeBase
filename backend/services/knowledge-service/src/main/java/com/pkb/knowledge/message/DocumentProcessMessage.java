package com.pkb.knowledge.message;

import lombok.Data;

/**
 * 文档处理消息
 * 用于各个处理步骤之间的消息传递
 */
@Data
public class DocumentProcessMessage {

    /**
     * 处理流程ID
     */
    private String processId;

    /**
     * 文档ID
     */
    private Long documentId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 文档标题
     */
    private String title;

    /**
     * 文件路径
     */
    private String filePath;

    /**
     * 文件类型
     */
    private String fileType;

    /**
     * 当前步骤
     */
    private String currentStep;

    /**
     * 上一步的处理结果（JSON格式）
     */
    private String previousResult;

    /**
     * 文档内容（解析后）
     */
    private String content;

    /**
     * 创建时间戳
     */
    private Long timestamp;
}

