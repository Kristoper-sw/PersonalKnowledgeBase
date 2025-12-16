package com.pkb.websocket.controller;

import com.pkb.websocket.model.MessageType;
import com.pkb.websocket.model.WebSocketMessage;
import com.pkb.websocket.service.WebSocketService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * WebSocket控制器
 */
@Slf4j
@Controller
public class WebSocketController {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private WebSocketService webSocketService;

    /**
     * 处理聊天消息
     */
    @MessageMapping("/chat.send")
    public void handleChatMessage(@Payload Map<String, Object> message) {
        try {
            String sessionId = (String) message.get("sessionId");
            String content = (String) message.get("content");
            String model = (String) message.get("model");
            String userId = message.get("userId").toString();

            log.info("收到聊天消息: sessionId={}, content={}, model={}, userId={}", 
                    sessionId, content, model, userId);

            // 发送开始处理消息
            sendMessage(sessionId, MessageType.CHAT_START, "开始处理您的问题...", userId, null);

            // 转发到聊天服务
            webSocketService.forwardToChatService(message);

        } catch (Exception e) {
            log.error("处理聊天消息失败", e);
            sendErrorMessage((String) message.get("sessionId"), "处理消息失败: " + e.getMessage());
        }
    }

    /**
     * 处理知识库消息
     */
    @MessageMapping("/knowledge.send")
    public void handleKnowledgeMessage(@Payload Map<String, Object> message) {
        try {
            String taskId = (String) message.get("taskId");
            String userId = message.get("userId").toString();
            String action = (String) message.get("action");

            log.info("收到知识库消息: taskId={}, action={}, userId={}", taskId, action, userId);

            // 转发到知识库服务
            webSocketService.forwardToKnowledgeService(message);

        } catch (Exception e) {
            log.error("处理知识库消息失败", e);
            sendErrorMessage((String) message.get("taskId"), "处理知识库操作失败: " + e.getMessage());
        }
    }

    /**
     * 发送消息到指定用户
     */
    public void sendMessage(String destination, MessageType type, String content, String userId, Map<String, Object> data) {
        WebSocketMessage wsMessage = WebSocketMessage.builder()
                .type(type)
                .content(content)
                .userId(userId)
                .timestamp(LocalDateTime.now())
                .data(data)
                .build();

        messagingTemplate.convertAndSendToUser(destination, "/queue/message", wsMessage);
    }

    /**
     * 发送错误消息
     */
    private void sendErrorMessage(String destination, String errorMessage) {
        WebSocketMessage wsMessage = WebSocketMessage.builder()
                .type(MessageType.SYSTEM_ERROR)
                .content(errorMessage)
                .error(errorMessage)
                .timestamp(LocalDateTime.now())
                .build();

        messagingTemplate.convertAndSendToUser(destination, "/queue/message", wsMessage);
    }
}
