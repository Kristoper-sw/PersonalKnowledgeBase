package com.pkb.websocket.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * WebSocket消息模型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WebSocketMessage {
    
    /**
     * 消息类型
     */
    private MessageType type;
    
    /**
     * 消息内容
     */
    private String content;
    
    /**
     * 用户ID
     */
    private String userId;
    
    /**
     * 会话ID
     */
    private String sessionId;
    
    /**
     * 任务ID
     */
    private String taskId;
    
    /**
     * 进度百分比 (0-100)
     */
    private Integer progress;
    
    /**
     * 状态
     */
    private String status;
    
    /**
     * 额外数据
     */
    private Map<String, Object> data;
    
    /**
     * 时间戳
     */
    private LocalDateTime timestamp;
    
    /**
     * 错误信息
     */
    private String error;
}
