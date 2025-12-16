package com.pkb.chat.service;

import com.pkb.chat.dto.ChatMessageRequest;
import com.pkb.chat.dto.ChatSessionRequest;
import com.pkb.chat.entity.ChatMessage;
import com.pkb.chat.entity.ChatSession;
import com.pkb.chat.client.RAGServiceClient;
import com.pkb.common.core.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 聊天服务
 */
@Slf4j
@Service
public class ChatService {

    @Autowired
    private RAGServiceClient ragServiceClient;


    // 临时存储，实际应该使用数据库
    private final ConcurrentHashMap<String, ChatSession> sessions = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, List<ChatMessage>> sessionMessages = new ConcurrentHashMap<>();

    /**
     * 发送消息
     */
    public ChatMessage sendMessage(ChatMessageRequest request, Long userId) {
        try {
            // 创建用户消息
            ChatMessage userMessage = new ChatMessage();
            userMessage.setId(UUID.randomUUID().toString());
            userMessage.setSessionId(request.getSessionId());
            userMessage.setContent(request.getContent());
            userMessage.setType("user");
            userMessage.setModel(request.getModel());
            userMessage.setCreateTime(LocalDateTime.now());
            userMessage.setUpdateTime(LocalDateTime.now());

            // 保存用户消息
            saveMessage(userMessage);

            // 调用RAG服务生成AI回复
            String aiResponse = callRAGService(request.getContent(), userId, request.getModel());

            // 创建AI回复消息
            ChatMessage assistantMessage = new ChatMessage();
            assistantMessage.setId(UUID.randomUUID().toString());
            assistantMessage.setSessionId(request.getSessionId());
            assistantMessage.setContent(aiResponse);
            assistantMessage.setType("assistant");
            assistantMessage.setModel(request.getModel());
            assistantMessage.setCreateTime(LocalDateTime.now());
            assistantMessage.setUpdateTime(LocalDateTime.now());

            // 模拟来源信息
            List<ChatMessage.Source> sources = generateMockSources();
            assistantMessage.setSources(sources);

            // 保存AI回复
            saveMessage(assistantMessage);

            // 更新会话信息
            updateSessionInfo(request.getSessionId(), assistantMessage.getContent());

            log.info("消息发送成功，会话ID: {}, 用户ID: {}", request.getSessionId(), userId);
            return assistantMessage;

        } catch (Exception e) {
            log.error("发送消息失败", e);
            throw new RuntimeException("发送消息失败: " + e.getMessage());
        }
    }

    /**
     * 创建会话
     */
    public ChatSession createSession(ChatSessionRequest request, Long userId) {
        ChatSession session = new ChatSession();
        session.setId(UUID.randomUUID().toString());
        session.setUserId(userId);
        session.setTitle(request.getTitle());
        session.setModel(request.getModel());
        session.setMessageCount(0);
        session.setLastMessage("");
        session.setCreateTime(LocalDateTime.now());
        session.setUpdateTime(LocalDateTime.now());

        sessions.put(session.getId(), session);
        sessionMessages.put(session.getId(), new ArrayList<>());

        log.info("会话创建成功，会话ID: {}, 用户ID: {}", session.getId(), userId);
        return session;
    }

    /**
     * 获取会话列表
     */
    public List<ChatSession> getSessions(Long userId) {
        return sessions.values().stream()
            .filter(session -> session.getUserId().equals(userId))
            .sorted((a, b) -> b.getUpdateTime().compareTo(a.getUpdateTime()))
            .collect(Collectors.toList());
    }

    /**
     * 获取会话详情
     */
    public ChatSession getSession(String sessionId, Long userId) {
        ChatSession session = sessions.get(sessionId);
        if (session == null || !session.getUserId().equals(userId)) {
            throw new RuntimeException("会话不存在或无权限访问");
        }
        return session;
    }

    /**
     * 获取会话消息列表
     */
    public List<ChatMessage> getSessionMessages(String sessionId, Long userId) {
        ChatSession session = getSession(sessionId, userId);
        return sessionMessages.getOrDefault(sessionId, new ArrayList<>());
    }

    /**
     * 删除会话
     */
    public void deleteSession(String sessionId, Long userId) {
        ChatSession session = getSession(sessionId, userId);
        sessions.remove(sessionId);
        sessionMessages.remove(sessionId);
        log.info("会话删除成功，会话ID: {}, 用户ID: {}", sessionId, userId);
    }

    /**
     * 更新会话
     */
    public ChatSession updateSession(String sessionId, ChatSessionRequest request, Long userId) {
        ChatSession session = getSession(sessionId, userId);
        session.setTitle(request.getTitle());
        session.setModel(request.getModel());
        session.setUpdateTime(LocalDateTime.now());
        
        sessions.put(sessionId, session);
        log.info("会话更新成功，会话ID: {}, 用户ID: {}", sessionId, userId);
        return session;
    }

    /**
     * 保存消息
     */
    public void saveMessage(ChatMessage message) {
        String sessionId = message.getSessionId();
        List<ChatMessage> messages = sessionMessages.getOrDefault(sessionId, new ArrayList<>());
        messages.add(message);
        sessionMessages.put(sessionId, messages);
    }

    /**
     * 更新会话信息
     */
    private void updateSessionInfo(String sessionId, String lastMessage) {
        ChatSession session = sessions.get(sessionId);
        if (session != null) {
            session.setLastMessage(lastMessage);
            session.setMessageCount(sessionMessages.getOrDefault(sessionId, new ArrayList<>()).size());
            session.setUpdateTime(LocalDateTime.now());
            sessions.put(sessionId, session);
        }
    }

    /**
     * 调用RAG服务
     */
    private String callRAGService(String question, Long userId, String model) {
        try {
            // 构建Feign请求 - 使用新的构造函数
            RAGServiceClient.RAGRequest request = new RAGServiceClient.RAGRequest(
                question, "用户问题上下文" // 简化上下文，实际可以从知识库获取
            );
            
            // 使用Feign客户端调用RAG服务
            RAGServiceClient.RAGResult response = ragServiceClient.answer(request);
            
            if (response.isSuccess() && response.getAnswer() != null) {
                return response.getAnswer();
            } else {
                log.warn("RAG服务返回错误: {}", response.getErrorMessage());
                return generateMockAIResponse(question);
            }
        } catch (Exception e) {
            log.error("调用RAG服务失败，使用默认回复", e);
            return generateMockAIResponse(question);
        }
    }

    /**
     * 生成模拟AI回复
     */
    private String generateMockAIResponse(String question) {
        return "根据您的问题「" + question + "」，我为您找到了相关信息。这是一个基于知识库的智能回答，实际部署时会连接到真实的RAG服务。";
    }




    /**
     * 生成流式响应
     */
    public String generateStreamingResponse(String content, Long userId, String model) {
        try {
            // 调用RAG服务生成回复
            String aiResponse = callRAGService(content, userId, model);
            return aiResponse;
        } catch (Exception e) {
            log.error("生成流式响应失败", e);
            return "抱歉，我遇到了一些问题，请稍后再试。";
        }
    }

    /**
     * 生成模拟来源信息
     */
    private List<ChatMessage.Source> generateMockSources() {
        List<ChatMessage.Source> sources = new ArrayList<>();
        
        ChatMessage.Source source1 = new ChatMessage.Source();
        source1.setId("1");
        source1.setTitle("相关知识文档1");
        source1.setSnippet("这是相关的知识内容片段...");
        source1.setScore(0.95);
        sources.add(source1);
        
        ChatMessage.Source source2 = new ChatMessage.Source();
        source2.setId("2");
        source2.setTitle("相关知识文档2");
        source2.setSnippet("这是另一个相关的知识内容片段...");
        source2.setScore(0.87);
        sources.add(source2);
        
        return sources;
    }
}
