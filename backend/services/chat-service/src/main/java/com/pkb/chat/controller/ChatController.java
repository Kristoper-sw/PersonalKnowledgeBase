package com.pkb.chat.controller;

import com.pkb.common.core.result.Result;
import com.pkb.chat.dto.ChatMessageRequest;
import com.pkb.chat.dto.ChatSessionRequest;
import com.pkb.chat.entity.ChatMessage;
import com.pkb.chat.entity.ChatSession;
import com.pkb.chat.service.ChatService;
import com.pkb.common.core.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 聊天控制器
 */
@Slf4j
@RestController
@RequestMapping("/chat")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 发送消息
     */
    @PostMapping("/message")
    public Result<ChatMessage> sendMessage(@Validated @RequestBody ChatMessageRequest request,
                                          HttpServletRequest httpRequest) {
        log.info("收到聊天消息请求: {}", request);
        Long userId = getCurrentUserId(httpRequest);
        log.info("用户ID: {}", userId);
        
        ChatMessage message = chatService.sendMessage(request, userId);
        log.info("返回消息: {}", message);
        
        return Result.success(message);
    }


    /**
     * 创建会话
     */
    @PostMapping("/sessions")
    public Result<ChatSession> createSession(@Validated @RequestBody ChatSessionRequest request,
                                           HttpServletRequest httpRequest) {
        Long userId = getCurrentUserId(httpRequest);
        ChatSession session = chatService.createSession(request, userId);
        return Result.success(session);
    }

    /**
     * 获取会话列表
     */
    @GetMapping("/sessions")
    public Result<List<ChatSession>> getSessions(HttpServletRequest httpRequest) {
        Long userId = getCurrentUserId(httpRequest);
        List<ChatSession> sessions = chatService.getSessions(userId);
        return Result.success(sessions);
    }

    /**
     * 获取会话详情
     */
    @GetMapping("/sessions/{sessionId}")
    public Result<ChatSession> getSession(@PathVariable String sessionId,
                                        HttpServletRequest httpRequest) {
        Long userId = getCurrentUserId(httpRequest);
        ChatSession session = chatService.getSession(sessionId, userId);
        return Result.success(session);
    }

    /**
     * 获取会话消息列表
     */
    @GetMapping("/sessions/{sessionId}/messages")
    public Result<List<ChatMessage>> getSessionMessages(@PathVariable String sessionId,
                                                        HttpServletRequest httpRequest) {
        Long userId = getCurrentUserId(httpRequest);
        List<ChatMessage> messages = chatService.getSessionMessages(sessionId, userId);
        return Result.success(messages);
    }

    /**
     * 删除会话
     */
    @DeleteMapping("/sessions/{sessionId}")
    public Result<Void> deleteSession(@PathVariable String sessionId,
                                     HttpServletRequest httpRequest) {
        Long userId = getCurrentUserId(httpRequest);
        chatService.deleteSession(sessionId, userId);
        return Result.success();
    }

    /**
     * 更新会话标题
     */
    @PutMapping("/sessions/{sessionId}")
    public Result<ChatSession> updateSession(@PathVariable String sessionId,
                                            @RequestBody ChatSessionRequest request,
                                            HttpServletRequest httpRequest) {
        Long userId = getCurrentUserId(httpRequest);
        ChatSession session = chatService.updateSession(sessionId, request, userId);
        return Result.success(session);
    }

    /**
     * 从请求中获取当前用户ID
     */
    private Long getCurrentUserId(HttpServletRequest request) {
        try {
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null) {
                log.warn("请求头中未找到Authorization");
                return 1L; // 默认用户ID，用于测试
            }

            String token = jwtUtil.extractTokenFromHeader(authHeader);
            if (token == null) {
                log.warn("无法从Authorization头中提取令牌");
                return 1L; // 默认用户ID，用于测试
            }

            Long userId = jwtUtil.getUserIdFromToken(token);
            if (userId == null) {
                log.warn("无法从令牌中解析用户ID");
                return 1L; // 默认用户ID，用于测试
            }

            log.debug("从JWT令牌中解析到用户ID: {}", userId);
            return userId;
        } catch (Exception e) {
            log.error("解析用户ID失败: {}", e.getMessage());
            return 1L; // 默认用户ID，用于测试
        }
    }
}
