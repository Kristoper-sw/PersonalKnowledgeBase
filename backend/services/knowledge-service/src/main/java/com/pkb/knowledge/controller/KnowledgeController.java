package com.pkb.knowledge.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pkb.common.core.result.Result;
import com.pkb.knowledge.dto.KnowledgeCreateRequest;
import com.pkb.knowledge.dto.KnowledgeQueryRequest;
import com.pkb.knowledge.dto.KnowledgeUpdateRequest;
import com.pkb.knowledge.entity.KnowledgeBase;
import com.pkb.knowledge.service.KnowledgeService;
import com.pkb.knowledge.service.MultiAgentKnowledgeService;
import com.pkb.common.core.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import org.springframework.beans.factory.annotation.Autowired;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 知识管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/knowledge")
public class KnowledgeController {

    @Autowired
    private KnowledgeService knowledgeService;

    @Autowired
    private MultiAgentKnowledgeService multiAgentKnowledgeService;
    
    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 创建知识
     */
    @PostMapping
    public Result<KnowledgeBase> createKnowledge(@Validated @RequestBody KnowledgeCreateRequest request,
                                                HttpServletRequest httpRequest) {
        Long userId = getCurrentUserId(httpRequest);
        KnowledgeBase knowledge = knowledgeService.createKnowledge(request, userId);
        return Result.success(knowledge);
    }

    /**
     * 更新知识
     */
    @PutMapping("/{id}")
    public Result<KnowledgeBase> updateKnowledge(@PathVariable Long id,
                                                @Validated @RequestBody KnowledgeUpdateRequest request,
                                                HttpServletRequest httpRequest) {
        Long userId = getCurrentUserId(httpRequest);
        KnowledgeBase knowledge = knowledgeService.updateKnowledge(id, request, userId);
        return Result.success(knowledge);
    }

    /**
     * 删除知识
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteKnowledge(@PathVariable Long id, HttpServletRequest httpRequest) {
        Long userId = getCurrentUserId(httpRequest);
        knowledgeService.deleteKnowledge(id, userId);
        return Result.success();
    }

    /**
     * 获取知识详情
     */
    @GetMapping("/{id}")
    public Result<KnowledgeBase> getKnowledgeDetail(@PathVariable Long id, HttpServletRequest httpRequest) {
        Long userId = getCurrentUserId(httpRequest);
        KnowledgeBase knowledge = knowledgeService.getKnowledgeDetail(id, userId);
        return Result.success(knowledge);
    }

    /**
     * 分页查询知识列表
     */
    @GetMapping("/list")
    public Result<Page<KnowledgeBase>> getKnowledgeList(KnowledgeQueryRequest request,
                                                       @RequestParam(defaultValue = "1") Integer current,
                                                       @RequestParam(defaultValue = "10") Integer size,
                                                       HttpServletRequest httpRequest) {
        Long userId = getCurrentUserId(httpRequest);
        Page<KnowledgeBase> page = knowledgeService.getKnowledgeList(request, userId, current, size);
        return Result.success(page);
    }

    /**
     * 搜索知识
     */
    @GetMapping("/search")
    public Result<Page<KnowledgeBase>> searchKnowledge(@RequestParam String keyword,
                                                      @RequestParam(defaultValue = "1") Integer current,
                                                      @RequestParam(defaultValue = "10") Integer size,
                                                      HttpServletRequest httpRequest) {
        Long userId = getCurrentUserId(httpRequest);
        Page<KnowledgeBase> page = knowledgeService.searchKnowledge(keyword, userId, current, size);
        return Result.success(page);
    }

    /**
     * 获取用户知识统计
     */
    @GetMapping("/stats")
    public Result<Object> getUserKnowledgeStats(HttpServletRequest httpRequest) {
        Long userId = getCurrentUserId(httpRequest);
        Object stats = knowledgeService.getUserKnowledgeStats(userId);
        return Result.success(stats);
    }

    /**
     * 点赞知识
     */
    @PostMapping("/{id}/like")
    public Result<Void> likeKnowledge(@PathVariable Long id, HttpServletRequest httpRequest) {
        Long userId = getCurrentUserId(httpRequest);
        knowledgeService.likeKnowledge(id, userId);
        return Result.success();
    }

    /**
     * 取消点赞
     */
    @DeleteMapping("/{id}/like")
    public Result<Void> unlikeKnowledge(@PathVariable Long id, HttpServletRequest httpRequest) {
        Long userId = getCurrentUserId(httpRequest);
        knowledgeService.unlikeKnowledge(id, userId);
        return Result.success();
    }

    /**
     * 分享知识
     */
    @PostMapping("/{id}/share")
    public Result<Void> shareKnowledge(@PathVariable Long id, HttpServletRequest httpRequest) {
        Long userId = getCurrentUserId(httpRequest);
        knowledgeService.shareKnowledge(id, userId);
        return Result.success();
    }

    /**
     * 获取相关知识
     */
    @GetMapping("/{id}/related")
    public Result<List<KnowledgeBase>> getRelatedKnowledge(@PathVariable Long id,
                                                          @RequestParam(defaultValue = "5") Integer limit) {
        List<KnowledgeBase> relatedKnowledge = knowledgeService.getRelatedKnowledge(id, limit);
        return Result.success(relatedKnowledge);
    }

    /**
     * 批量删除知识
     */
    @DeleteMapping("/batch")
    public Result<Void> batchDeleteKnowledge(@RequestBody List<Long> ids, HttpServletRequest httpRequest) {
        Long userId = getCurrentUserId(httpRequest);
        knowledgeService.batchDeleteKnowledge(ids, userId);
        return Result.success();
    }

    /**
     * 批量更新知识分类
     */
    @PutMapping("/batch/category")
    public Result<Void> batchUpdateCategory(@RequestParam List<Long> ids,
                                           @RequestParam Long categoryId,
                                           HttpServletRequest httpRequest) {
        Long userId = getCurrentUserId(httpRequest);
        knowledgeService.batchUpdateCategory(ids, categoryId, userId);
        return Result.success();
    }

    /**
     * 多Agent协同文档上传处理
     */
    @PostMapping("/upload")
    public Result<MultiAgentKnowledgeService.KnowledgeProcessResult> uploadDocument(
            @RequestParam("file") MultipartFile file,
            HttpServletRequest httpRequest) {
        Long userId = getCurrentUserId(httpRequest);
        MultiAgentKnowledgeService.KnowledgeProcessResult result = 
            multiAgentKnowledgeService.processDocument(file, userId);
        return Result.success(result);
    }

    /**
     * 异步多Agent协同文档上传处理
     * 使用本地消息表+RocketMQ实现异步解耦和分布式事务一致性
     */
    @PostMapping("/upload/async")
    public Result<String> uploadDocumentAsync(
            @RequestParam("file") MultipartFile file,
            HttpServletRequest httpRequest) {
        Long userId = getCurrentUserId(httpRequest);
        
        try {
            // 使用异步处理服务
            String taskId = multiAgentKnowledgeService.processDocumentAsync(file, userId);
            return Result.success(taskId);
        } catch (Exception e) {
            log.error("异步文档处理失败", e);
            return Result.failed("异步文档处理失败: " + e.getMessage());
        }
    }

    /**
     * 查询异步处理状态
     */
    @GetMapping("/status/{taskId}")
    public Result<Map<String, Object>> getProcessingStatus(@PathVariable String taskId) {
        try {
            // 从taskId中提取knowledgeId
            String[] parts = taskId.split("_");
            if (parts.length < 3) {
                return Result.failed("无效的任务ID");
            }
            
            Long knowledgeId = Long.parseLong(parts[1]);
            KnowledgeBase knowledge = knowledgeService.getById(knowledgeId);
            
            if (knowledge == null) {
                return Result.failed("任务不存在");
            }
            
            Map<String, Object> status = new HashMap<>();
            status.put("taskId", taskId);
            status.put("knowledgeId", knowledgeId);
            status.put("status", knowledge.getStatus());
            status.put("title", knowledge.getTitle());
            status.put("createTime", knowledge.getCreateTime());
            status.put("updateTime", knowledge.getUpdateTime());
            
            return Result.success(status);
        } catch (Exception e) {
            log.error("查询处理状态失败: taskId={}", taskId, e);
            return Result.failed("查询处理状态失败: " + e.getMessage());
        }
    }

    /**
     * 多Agent协同智能问答
     */
    @PostMapping("/qa")
    public Result<Map<String, Object>> askQuestion(
            @RequestParam String question,
            @RequestParam(required = false) List<String> sourceIds,
            HttpServletRequest httpRequest) {
        Long userId = getCurrentUserId(httpRequest);
        
        // 构建来源列表（实际应该从向量库检索）
        List<Map<String, Object>> sources = buildSourcesFromIds(sourceIds);
        
        Map<String, Object> result = multiAgentKnowledgeService.answerWithMultiAgent(question, userId, sources);
        return Result.success(result);
    }

    /**
     * 多轮对话
     */
    @PostMapping("/conversation")
    public Result<Map<String, Object>> continueConversation(
            @RequestParam String question,
            @RequestParam(required = false) List<String> conversationHistory,
            @RequestParam(required = false) List<String> sourceIds,
            HttpServletRequest httpRequest) {
        Long userId = getCurrentUserId(httpRequest);
        
        // 构建对话历史（实际应该从数据库获取）
        List<Map<String, Object>> history = buildConversationHistory(conversationHistory);
        
        // 构建来源列表
        List<Map<String, Object>> sources = buildSourcesFromIds(sourceIds);
        
        Map<String, Object> result = multiAgentKnowledgeService.continueConversationWithMultiAgent(
            question, history, sources, userId);
        return Result.success(result);
    }

    /**
     * 批量文档处理
     */
    @PostMapping("/batch-upload")
    public Result<List<MultiAgentKnowledgeService.KnowledgeProcessResult>> batchUploadDocuments(
            @RequestParam("files") List<MultipartFile> files,
            HttpServletRequest httpRequest) {
        Long userId = getCurrentUserId(httpRequest);
        List<MultiAgentKnowledgeService.KnowledgeProcessResult> results = 
            multiAgentKnowledgeService.batchProcessDocuments(files, userId);
        return Result.success(results);
    }

    /**
     * 智能知识关联发现
     */
    @PostMapping("/discover-relations")
    public Result<List<MultiAgentKnowledgeService.KnowledgeRelation>> discoverRelations(
            @RequestParam List<Long> knowledgeIds,
            HttpServletRequest httpRequest) {
        Long userId = getCurrentUserId(httpRequest);
        
        // 获取知识列表（实际应该从数据库查询）
        List<KnowledgeBase> knowledgeList = getKnowledgeListByIds(knowledgeIds, userId);
        
        List<MultiAgentKnowledgeService.KnowledgeRelation> relations = 
            multiAgentKnowledgeService.discoverKnowledgeRelations(knowledgeList);
        return Result.success(relations);
    }

    /**
     * 获取Agent处理状态
     */
    @GetMapping("/agent-status")
    public Result<Object> getAgentStatus() {
        // 实际应该从Agent协调器获取状态
        return Result.success("Agent状态监控功能待实现");
    }

    /**
     * 构建来源列表
     */
    private List<Map<String, Object>> buildSourcesFromIds(List<String> sourceIds) {
        // 实际应该从向量库检索相关文档
        List<Map<String, Object>> sources = new java.util.ArrayList<>();
        
        if (sourceIds != null) {
            for (String sourceId : sourceIds) {
                Map<String, Object> source = new java.util.HashMap<>();
                source.put("id", sourceId);
                source.put("title", "知识文档 " + sourceId);
                source.put("content", "这是从知识库检索到的相关内容...");
                source.put("score", 0.85);
                source.put("type", "knowledge");
                source.put("metadata", new java.util.HashMap<>());
                sources.add(source);
            }
        }
        
        return sources;
    }

    /**
     * 构建对话历史
     */
    private List<Map<String, Object>> buildConversationHistory(List<String> conversationIds) {
        // 实际应该从数据库获取对话历史
        List<Map<String, Object>> history = new java.util.ArrayList<>();
        
        if (conversationIds != null) {
            for (String conversationId : conversationIds) {
                Map<String, Object> result = new java.util.HashMap<>();
                result.put("question", "历史问题 " + conversationId);
                result.put("answer", "历史答案 " + conversationId);
                result.put("metadata", new java.util.HashMap<>());
                history.add(result);
            }
        }
        
        return history;
    }

    /**
     * 根据ID获取知识列表
     */
    private List<KnowledgeBase> getKnowledgeListByIds(List<Long> knowledgeIds, Long userId) {
        // 实际应该从数据库查询
        List<KnowledgeBase> knowledgeList = new java.util.ArrayList<>();
        
        for (Long id : knowledgeIds) {
            KnowledgeBase knowledge = new KnowledgeBase();
            knowledge.setId(id);
            knowledge.setTitle("知识 " + id);
            knowledge.setContent("知识内容 " + id);
            knowledge.setSummary("知识摘要 " + id);
            knowledgeList.add(knowledge);
        }
        
        return knowledgeList;
    }

    /**
     * 从请求中获取当前用户ID
     * 从JWT令牌中解析用户ID
     */
    private Long getCurrentUserId(HttpServletRequest request) {
        // 记录所有请求头用于调试
        log.info("knowledge-service收到的请求头:");
        request.getHeaderNames().asIterator().forEachRemaining(headerName -> {
            String headerValue = request.getHeader(headerName);
            log.info("  {}: {}", headerName, headerValue);
        });
        
        // 从Authorization头中解析JWT令牌
        String authHeader = request.getHeader("Authorization");
        log.info("knowledge-service收到的Authorization头: {}", authHeader);
        
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = jwtUtil.extractTokenFromHeader(authHeader);
            log.info("提取的JWT token: {}", token != null ? token.substring(0, Math.min(20, token.length())) + "..." : "null");
            
            if (token != null && jwtUtil.validateToken(token)) {
                Long userId = jwtUtil.getUserIdFromToken(token);
                if (userId != null) {
                    log.info("从JWT令牌中获取用户ID: {}", userId);
                    return userId;
                } else {
                    log.warn("JWT token中未找到用户ID");
                }
            } else {
                log.warn("JWT token验证失败");
            }
        } else {
            log.warn("未找到有效的Authorization头");
        }
        
        // 如果JWT解析失败，返回默认用户ID
        log.warn("未找到有效的用户ID，使用默认用户ID: 1");
        return 1L;
    }
}
