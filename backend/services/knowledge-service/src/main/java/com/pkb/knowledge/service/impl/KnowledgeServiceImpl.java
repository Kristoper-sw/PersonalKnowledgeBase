package com.pkb.knowledge.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pkb.common.core.exception.BusinessException;
import com.pkb.common.core.result.ResultCode;
import com.pkb.knowledge.dto.KnowledgeCreateRequest;
import com.pkb.knowledge.dto.KnowledgeQueryRequest;
import com.pkb.knowledge.dto.KnowledgeUpdateRequest;
import com.pkb.knowledge.entity.KnowledgeBase;
import com.pkb.knowledge.mapper.KnowledgeBaseMapper;
import com.pkb.knowledge.service.DocumentProcessingService;
import com.pkb.knowledge.service.KnowledgeService;
import com.pkb.knowledge.message.KnowledgeProcessingMessage;
import com.pkb.knowledge.producer.KnowledgeMessageProducer;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 知识服务实现类
 */
@Slf4j
@Service
public class KnowledgeServiceImpl extends ServiceImpl<KnowledgeBaseMapper, KnowledgeBase> implements KnowledgeService {

    @SuppressWarnings("unused")
	@Autowired
    private KnowledgeBaseMapper knowledgeBaseMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private KnowledgeMessageProducer messageProducer;

    @Autowired
    private DocumentProcessingService documentProcessingService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    @Transactional(rollbackFor = Exception.class)
    public KnowledgeBase createKnowledge(KnowledgeCreateRequest request, Long userId) {
        KnowledgeBase knowledge = new KnowledgeBase();
        knowledge.setUserId(userId);
        knowledge.setCategoryId(request.getCategoryId());
        knowledge.setTitle(request.getTitle());
        knowledge.setContent(request.getContent());
        knowledge.setSummary(request.getSummary());
        knowledge.setSourceUrl(request.getSourceUrl());
        knowledge.setAuthor(request.getAuthor());
        knowledge.setLanguage(request.getLanguage());
        knowledge.setStatus(1);
        knowledge.setViewCount(0);
        knowledge.setLikeCount(0);
        knowledge.setShareCount(0);

        // 处理标签
        if (request.getTags() != null && !request.getTags().isEmpty()) {
            try {
                knowledge.setTags(objectMapper.writeValueAsString(request.getTags()));
            } catch (JsonProcessingException e) {
                log.error("标签序列化失败", e);
            }
        }

        // 保存知识
        save(knowledge);

        // 发送异步处理消息
        sendAsyncProcessingMessage(knowledge);

        log.info("创建知识成功: {}, 用户: {}", knowledge.getTitle(), userId);
        return knowledge;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public KnowledgeBase updateKnowledge(Long id, KnowledgeUpdateRequest request, Long userId) {
        KnowledgeBase knowledge = getById(id);
        if (knowledge == null) {
            throw new BusinessException(ResultCode.KNOWLEDGE_NOT_FOUND);
        }

        if (!knowledge.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        // 更新知识信息
        knowledge.setTitle(request.getTitle());
        knowledge.setContent(request.getContent());
        knowledge.setSummary(request.getSummary());
        knowledge.setSourceUrl(request.getSourceUrl());
        knowledge.setAuthor(request.getAuthor());
        knowledge.setLanguage(request.getLanguage());

        if (request.getCategoryId() != null) {
            knowledge.setCategoryId(request.getCategoryId());
        }

        // 处理标签
        if (request.getTags() != null) {
            try {
                knowledge.setTags(objectMapper.writeValueAsString(request.getTags()));
            } catch (JsonProcessingException e) {
                log.error("标签序列化失败", e);
            }
        }

        updateById(knowledge);

        // 发送异步处理消息
        sendAsyncProcessingMessage(knowledge);

        log.info("更新知识成功: {}, 用户: {}", knowledge.getTitle(), userId);
        return knowledge;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteKnowledge(Long id, Long userId) {
        KnowledgeBase knowledge = getById(id);
        if (knowledge == null) {
            throw new BusinessException(ResultCode.KNOWLEDGE_NOT_FOUND);
        }

        if (!knowledge.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        // 逻辑删除
        knowledge.setStatus(-1);
        updateById(knowledge);

        log.info("删除知识成功: {}, 用户: {}", knowledge.getTitle(), userId);
    }

    @Override
    public KnowledgeBase getKnowledgeDetail(Long id, Long userId) {
        KnowledgeBase knowledge = getById(id);
        if (knowledge == null) {
            throw new BusinessException(ResultCode.KNOWLEDGE_NOT_FOUND);
        }

        if (!knowledge.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        // 增加浏览次数
        incrementViewCount(id);

        return knowledge;
    }

    @Override
    public Page<KnowledgeBase> getKnowledgeList(KnowledgeQueryRequest request, Long userId, Integer current, Integer size) {
        Page<KnowledgeBase> page = new Page<>(current, size);
        LambdaQueryWrapper<KnowledgeBase> queryWrapper = new LambdaQueryWrapper<>();

        queryWrapper.eq(KnowledgeBase::getUserId, userId)
                   .ne(KnowledgeBase::getStatus, -1); // 排除已删除的

        // 关键词搜索
        if (StringUtils.isNotBlank(request.getKeyword())) {
            queryWrapper.and(wrapper -> wrapper
                .like(KnowledgeBase::getTitle, request.getKeyword())
                .or()
                .like(KnowledgeBase::getContent, request.getKeyword())
                .or()
                .like(KnowledgeBase::getSummary, request.getKeyword())
            );
        }

        // 分类筛选
        if (request.getCategoryId() != null) {
            queryWrapper.eq(KnowledgeBase::getCategoryId, request.getCategoryId());
        }

        // 标签筛选
        if (StringUtils.isNotBlank(request.getTag())) {
            queryWrapper.like(KnowledgeBase::getTags, request.getTag());
        }

        // 状态筛选
        if (request.getStatus() != null) {
            queryWrapper.eq(KnowledgeBase::getStatus, request.getStatus());
        }

        // 语言筛选
        if (StringUtils.isNotBlank(request.getLanguage())) {
            queryWrapper.eq(KnowledgeBase::getLanguage, request.getLanguage());
        }

        // 时间范围筛选
        if (StringUtils.isNotBlank(request.getStartTime())) {
            queryWrapper.ge(KnowledgeBase::getCreateTime, request.getStartTime());
        }
        if (StringUtils.isNotBlank(request.getEndTime())) {
            queryWrapper.le(KnowledgeBase::getCreateTime, request.getEndTime());
        }

        // 排序
        if ("asc".equalsIgnoreCase(request.getSortOrder())) {
            queryWrapper.orderByAsc(KnowledgeBase::getCreateTime);
        } else {
            queryWrapper.orderByDesc(KnowledgeBase::getCreateTime);
        }

        return page(page, queryWrapper);
    }

    @Override
    public Page<KnowledgeBase> searchKnowledge(String keyword, Long userId, Integer current, Integer size) {
        KnowledgeQueryRequest request = new KnowledgeQueryRequest();
        request.setKeyword(keyword);
        return getKnowledgeList(request, userId, current, size);
    }

    @Override
    public Object getUserKnowledgeStats(Long userId) {
        String cacheKey = "knowledge:stats:" + userId;
        Object cachedStats = redisTemplate.opsForValue().get(cacheKey);
        if (cachedStats != null) {
            return cachedStats;
        }

        LambdaQueryWrapper<KnowledgeBase> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(KnowledgeBase::getUserId, userId)
                   .ne(KnowledgeBase::getStatus, -1);

        // 总数量
        long totalCount = count(queryWrapper);

        // 各状态数量
        queryWrapper.clear();
        queryWrapper.eq(KnowledgeBase::getUserId, userId)
                   .eq(KnowledgeBase::getStatus, 1);
        long publishedCount = count(queryWrapper);

        queryWrapper.clear();
        queryWrapper.eq(KnowledgeBase::getUserId, userId)
                   .eq(KnowledgeBase::getStatus, 0);
        long draftCount = count(queryWrapper);

        // 总浏览次数
        queryWrapper.clear();
        queryWrapper.eq(KnowledgeBase::getUserId, userId)
                   .ne(KnowledgeBase::getStatus, -1);
        List<KnowledgeBase> allKnowledge = list(queryWrapper);
        int totalViewCount = allKnowledge.stream().mapToInt(KnowledgeBase::getViewCount).sum();

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalCount", totalCount);
        stats.put("publishedCount", publishedCount);
        stats.put("draftCount", draftCount);
        stats.put("totalViewCount", totalViewCount);

        // 缓存5分钟
        redisTemplate.opsForValue().set(cacheKey, stats, 5, TimeUnit.MINUTES);

        return stats;
    }

    @Override
    public void incrementViewCount(Long id) {
        String lockKey = "knowledge:view:lock:" + id;
        Boolean acquired = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", 1, TimeUnit.SECONDS);
        
        if (Boolean.TRUE.equals(acquired)) {
            try {
                KnowledgeBase knowledge = getById(id);
                if (knowledge != null) {
                    knowledge.setViewCount(knowledge.getViewCount() + 1);
                    updateById(knowledge);
                }
            } finally {
                redisTemplate.delete(lockKey);
            }
        }
    }

    @Override
    public void likeKnowledge(Long id, Long userId) {
        String likeKey = "knowledge:like:" + id + ":" + userId;
        Boolean liked = redisTemplate.opsForValue().setIfAbsent(likeKey, "1", 1, TimeUnit.DAYS);
        
        if (Boolean.TRUE.equals(liked)) {
            KnowledgeBase knowledge = getById(id);
            if (knowledge != null) {
                knowledge.setLikeCount(knowledge.getLikeCount() + 1);
                updateById(knowledge);
            }
        }
    }

    @Override
    public void unlikeKnowledge(Long id, Long userId) {
        String likeKey = "knowledge:like:" + id + ":" + userId;
        Boolean deleted = redisTemplate.delete(likeKey);
        
        if (Boolean.TRUE.equals(deleted)) {
            KnowledgeBase knowledge = getById(id);
            if (knowledge != null && knowledge.getLikeCount() > 0) {
                knowledge.setLikeCount(knowledge.getLikeCount() - 1);
                updateById(knowledge);
            }
        }
    }

    @Override
    public void shareKnowledge(Long id, Long userId) {
        String shareKey = "knowledge:share:" + id + ":" + userId;
        Boolean shared = redisTemplate.opsForValue().setIfAbsent(shareKey, "1", 1, TimeUnit.HOURS);
        
        if (Boolean.TRUE.equals(shared)) {
            KnowledgeBase knowledge = getById(id);
            if (knowledge != null) {
                knowledge.setShareCount(knowledge.getShareCount() + 1);
                updateById(knowledge);
            }
        }
    }

    @Override
    public List<KnowledgeBase> getRelatedKnowledge(Long id, Integer limit) {
        KnowledgeBase knowledge = getById(id);
        if (knowledge == null) {
            return List.of();
        }

        LambdaQueryWrapper<KnowledgeBase> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(KnowledgeBase::getUserId, knowledge.getUserId())
                   .ne(KnowledgeBase::getId, id)
                   .ne(KnowledgeBase::getStatus, -1)
                   .orderByDesc(KnowledgeBase::getCreateTime)
                   .last("LIMIT " + limit);

        return list(queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDeleteKnowledge(List<Long> ids, Long userId) {
        LambdaQueryWrapper<KnowledgeBase> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(KnowledgeBase::getId, ids)
                   .eq(KnowledgeBase::getUserId, userId);

        List<KnowledgeBase> knowledgeList = list(queryWrapper);
        for (KnowledgeBase knowledge : knowledgeList) {
            knowledge.setStatus(-1);
        }

        updateBatchById(knowledgeList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateCategory(List<Long> ids, Long categoryId, Long userId) {
        LambdaQueryWrapper<KnowledgeBase> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(KnowledgeBase::getId, ids)
                   .eq(KnowledgeBase::getUserId, userId);

        List<KnowledgeBase> knowledgeList = list(queryWrapper);
        for (KnowledgeBase knowledge : knowledgeList) {
            knowledge.setCategoryId(categoryId);
        }

        updateBatchById(knowledgeList);
    }

    /**
     * 发送异步处理消息（使用本地消息表+RocketMQ保证最终一致性）
     */
    private void sendAsyncProcessingMessage(KnowledgeBase knowledge) {
        try {
            // 使用新的文档处理服务，基于本地消息表实现分布式事务
            String processId = documentProcessingService.startDocumentProcessing(
                    knowledge.getId(),
                    knowledge.getUserId(),
                    knowledge.getTitle(),
                    knowledge.getFilePath() != null ? knowledge.getFilePath() : knowledge.getSourceUrl(),
                    knowledge.getFileType() != null ? knowledge.getFileType() : "text"
            );
            
            log.info("已启动文档处理流程（本地消息表方案）: knowledgeId={}, userId={}, processId={}", 
                    knowledge.getId(), knowledge.getUserId(), processId);
            
        } catch (Exception e) {
            log.error("启动文档处理流程失败: knowledgeId={}", knowledge.getId(), e);
            // 不抛出异常，避免影响知识创建的主流程
        }
    }
}
