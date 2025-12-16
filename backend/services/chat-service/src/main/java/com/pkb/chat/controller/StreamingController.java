package com.pkb.chat.controller;

import com.pkb.chat.dto.ChatMessageRequest;
import com.pkb.chat.service.ChatService;
import com.pkb.common.core.result.Result;
import com.pkb.common.core.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * 流式响应控制器
 */
@Slf4j
@RestController
@RequestMapping("/chat/streaming")
public class StreamingController {

    @Autowired
    private ChatService chatService;
    
    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 流式聊天接口
     */
    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamChat(@RequestBody ChatMessageRequest request, 
                                HttpServletRequest httpRequest) {
        log.info("收到流式聊天请求: {}", request);
        
        try {
            // 获取用户ID
            Long userId = getCurrentUserId(httpRequest);
            
            // 创建SSE连接
            SseEmitter emitter = new SseEmitter(300000L); // 5分钟超时
        
        // 生成会话ID
        String sessionId = request.getSessionId();
        if (sessionId == null || sessionId.isEmpty()) {
            sessionId = UUID.randomUUID().toString();
        }
        
        log.info("开始流式聊天，会话ID: {}, 用户ID: {}", sessionId, userId);
        
        // 异步处理消息
        final String finalSessionId = sessionId;
        CompletableFuture.runAsync(() -> {
            try {
                // 发送开始事件
                sendEvent(emitter, "start", "开始处理您的问题...", null);
                
                // 发送思考中事件
                sendEvent(emitter, "thinking", "AI正在思考中...", null);
                
                // 获取完整响应
                String response = chatService.generateStreamingResponse(request.getContent(), userId, request.getModel());
                log.info("流式响应: {}", response);
                
                // 按固定长度分块发送响应
                int chunkSize = 2000; // 每块20个字符，减少乱序风险
                for (int i = 0; i < response.length(); i += chunkSize) {
                    int endIndex = Math.min(i + chunkSize, response.length());
                    String chunk = response.substring(i, endIndex);
                    
                    // 发送字符块
                    sendEvent(emitter, "content", chunk, null);
                    
                    // 短暂延迟，让前端有时间处理
                    Thread.sleep(100);
                }
                
                // 发送完成事件
                sendEvent(emitter, "complete", "消息处理完成", null);
                
                // 完成连接
                emitter.complete();
                
            } catch (Exception e) {
                log.error("流式响应处理失败", e);
                try {
                    sendEvent(emitter, "error", "处理失败: " + e.getMessage(), null);
                    emitter.completeWithError(e);
                } catch (Exception ioException) {
                    log.error("发送错误事件失败", ioException);
                }
            }
        });
        
            // 设置连接关闭处理
            emitter.onCompletion(() -> log.info("SSE连接完成，会话ID: {}", finalSessionId));
            emitter.onTimeout(() -> log.warn("SSE连接超时，会话ID: {}", finalSessionId));
            emitter.onError((ex) -> log.error("SSE连接错误，会话ID: {}", finalSessionId, ex));
            
            return emitter;
            
        } catch (Exception e) {
            log.error("创建SSE连接失败", e);
            SseEmitter errorEmitter = new SseEmitter();
            try {
                errorEmitter.send(SseEmitter.event()
                    .name("error")
                    .data("服务器内部错误: " + e.getMessage()));
                errorEmitter.completeWithError(e);
            } catch (IOException ioException) {
                log.error("发送错误事件失败", ioException);
            }
            return errorEmitter;
        }
    }
    
    /**
     * 发送SSE事件
     */
    private void sendEvent(SseEmitter emitter, String event, String data, String id) {
        try {
            log.info("发送SSE事件: event={}, data={}", event, data);
            SseEmitter.SseEventBuilder eventBuilder = SseEmitter.event()
                    .name(event)
                    .data(data);
            
            if (id != null) {
                eventBuilder.id(id);
            }
            
            emitter.send(eventBuilder);
        } catch (IOException e) {
            log.error("发送SSE事件失败", e);
        }
    }
    
    /**
     * 获取当前用户ID
     */
    private Long getCurrentUserId(HttpServletRequest request) {
        try {
            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                Long userId = jwtUtil.getUserIdFromToken(token);
                if (userId != null) {
                    log.info("从JWT令牌中解析到用户ID: {}", userId);
                    return userId;
                }
            }
            log.warn("无法从请求中获取用户ID，使用默认值");
            return 1L;
        } catch (Exception e) {
            log.error("解析用户ID失败", e);
            return 1L;
        }
    }
}
