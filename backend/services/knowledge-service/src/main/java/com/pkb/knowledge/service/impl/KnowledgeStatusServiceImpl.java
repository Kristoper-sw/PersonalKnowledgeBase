package com.pkb.knowledge.service.impl;

import com.pkb.knowledge.message.KnowledgeStatusMessage;
import com.pkb.knowledge.service.KnowledgeStatusService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

/**
 * 知识处理状态服务实现
 */
@Slf4j
@Service
public class KnowledgeStatusServiceImpl implements KnowledgeStatusService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String STATUS_KEY_PREFIX = "knowledge:status:";
    private static final int STATUS_EXPIRE_HOURS = 24; // 状态信息保存24小时

    @Override
    public void updateProcessingStatus(KnowledgeStatusMessage statusMessage) {
        try {
            String key = STATUS_KEY_PREFIX + statusMessage.getKnowledgeId();
            redisTemplate.opsForValue().set(key, statusMessage, STATUS_EXPIRE_HOURS, TimeUnit.HOURS);
            
            log.info("更新处理状态成功: knowledgeId={}, status={}, progress={}%", 
                    statusMessage.getKnowledgeId(), statusMessage.getStatus(), statusMessage.getProgress());
        } catch (Exception e) {
            log.error("更新处理状态失败: knowledgeId={}", statusMessage.getKnowledgeId(), e);
        }
    }

    @Override
    public KnowledgeStatusMessage getProcessingStatus(Long knowledgeId) {
        try {
            String key = STATUS_KEY_PREFIX + knowledgeId;
            Object statusObj = redisTemplate.opsForValue().get(key);
            
            if (statusObj instanceof KnowledgeStatusMessage) {
                return (KnowledgeStatusMessage) statusObj;
            }
            
            // 如果Redis中没有状态信息，返回默认状态
            return KnowledgeStatusMessage.builder()
                    .knowledgeId(knowledgeId)
                    .status("UNKNOWN")
                    .currentStep("状态未知")
                    .progress(0)
                    .updateTime(LocalDateTime.now())
                    .build();
        } catch (Exception e) {
            log.error("获取处理状态失败: knowledgeId={}", knowledgeId, e);
            return null;
        }
    }

    @Override
    public void cleanExpiredStatus(int hours) {
        try {
            // Redis会自动清理过期的key，这里可以添加额外的清理逻辑
            log.info("清理过期状态信息: {}小时前", hours);
        } catch (Exception e) {
            log.error("清理过期状态失败", e);
        }
    }
}
