package com.pkb.knowledge.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 本地消息表实体
 * 用于保证分布式事务一致性
 */
@Data
@TableName("local_message")
public class LocalMessage {

    /**
     * 消息ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 消息唯一标识
     */
    private String messageId;

    /**
     * 业务ID（如文档ID）
     */
    private String businessId;

    /**
     * 业务类型
     */
    private String businessType;

    /**
     * RocketMQ主题
     */
    private String topic;

    /**
     * 消息标签
     */
    private String tag;

    /**
     * 消息内容（JSON格式）
     */
    private String messageBody;

    /**
     * 消息状态：0-待发送，1-已发送，2-发送失败
     */
    private Integer messageStatus;

    /**
     * 发送次数
     */
    private Integer sendCount;

    /**
     * 最大重试次数
     */
    private Integer maxRetryCount;

    /**
     * 下次重试时间
     */
    private LocalDateTime nextRetryTime;

    /**
     * 错误信息
     */
    private String errorMessage;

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
     * 发送成功时间
     */
    private LocalDateTime sentTime;

    /**
     * 逻辑删除：0-未删除，1-已删除
     */
    @TableLogic
    private Integer deleted;

    /**
     * 消息状态常量
     */
    public static class Status {
        public static final int PENDING = 0;  // 待发送
        public static final int SENT = 1;     // 已发送
        public static final int FAILED = 2;   // 发送失败
    }
}

