package com.pkb.websocket.service;

import com.pkb.websocket.model.MessageType;
import com.pkb.websocket.model.WebSocketMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * WebSocket服务
 */
@Slf4j
@Service
public class WebSocketService {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private RestTemplate restTemplate;

    /**
     * 转发到聊天服务
     */
    public void forwardToChatService(Map<String, Object> message) {
        log.info("转发消息到聊天服务: {}", message);
        
        CompletableFuture.runAsync(() -> {
            try {
                // 调用chat-service的WebSocket API
                String chatServiceUrl = "http://chat-service/chat/websocket/message";
                
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                
                HttpEntity<Map<String, Object>> request = new HttpEntity<>(message, headers);
                
                // 发送请求到chat-service
                restTemplate.postForObject(chatServiceUrl, request, String.class);
                
                log.info("成功转发消息到chat-service");
                
            } catch (Exception e) {
                log.error("调用chat-service失败", e);
                // 发送错误消息
                sendMessage((String) message.get("sessionId"), MessageType.CHAT_ERROR, 
                    "调用聊天服务失败: " + e.getMessage(), (String) message.get("userId"), null);
            }
        });
    }

    /**
     * 转发到知识库服务
     */
    public void forwardToKnowledgeService(Map<String, Object> message) {
        log.info("转发消息到知识库服务: {}", message);
        
        String taskId = (String) message.get("taskId");
        String userId = (String) message.get("userId");
        String action = (String) message.get("action");
        
        CompletableFuture.runAsync(() -> {
            try {
                switch (action) {
                    case "upload":
                        handleDocumentUpload(taskId, userId);
                        break;
                    case "process":
                        handleDocumentProcess(taskId, userId);
                        break;
                    default:
                        log.warn("未知的知识库操作: {}", action);
                }
            } catch (Exception e) {
                log.error("处理知识库消息失败", e);
                sendMessage(taskId, MessageType.KNOWLEDGE_ERROR, 
                    "处理失败: " + e.getMessage(), userId, null);
            }
        });
    }

    /**
     * 处理文档上传
     */
    private void handleDocumentUpload(String taskId, String userId) {
        // 发送上传开始
        sendMessage(taskId, MessageType.KNOWLEDGE_UPLOAD_START, 
            "开始上传文档...", userId, null);
        
        // 模拟上传进度
        for (int i = 0; i <= 100; i += 10) {
            sendMessage(taskId, MessageType.KNOWLEDGE_UPLOAD_PROGRESS, 
                "上传进度: " + i + "%", userId, Map.of("progress", i));
            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        
        // 发送上传完成
        sendMessage(taskId, MessageType.KNOWLEDGE_UPLOAD_COMPLETE, 
            "文档上传完成", userId, null);
    }

    /**
     * 处理文档处理
     */
    private void handleDocumentProcess(String taskId, String userId) {
        // 发送处理开始
        sendMessage(taskId, MessageType.KNOWLEDGE_PROCESSING_START, 
            "开始处理文档...", userId, null);
        
        // 模拟处理进度
        String[] steps = {"解析文档", "提取文本", "生成向量", "建立索引", "完成处理"};
        for (int i = 0; i < steps.length; i++) {
            int progress = (i + 1) * 20;
            sendMessage(taskId, MessageType.KNOWLEDGE_PROCESSING_PROGRESS, 
                steps[i] + " (" + progress + "%)", userId, Map.of("progress", progress));
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        
        // 发送处理完成
        sendMessage(taskId, MessageType.KNOWLEDGE_PROCESSING_COMPLETE, 
            "文档处理完成", userId, null);
    }

    /**
     * 发送消息到指定目标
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
     * 广播消息到所有用户
     */
    public void broadcastMessage(MessageType type, String content, Map<String, Object> data) {
        WebSocketMessage wsMessage = WebSocketMessage.builder()
                .type(type)
                .content(content)
                .timestamp(LocalDateTime.now())
                .data(data)
                .build();

        messagingTemplate.convertAndSend("/topic/broadcast", wsMessage);
    }
}
