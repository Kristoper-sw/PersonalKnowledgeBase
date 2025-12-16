package com.pkb.knowledge.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pkb.knowledge.entity.LocalMessage;
import com.pkb.knowledge.mapper.LocalMessageMapper;
import com.pkb.knowledge.service.LocalMessageService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 本地消息服务实现类
 * 实现基于本地消息表的分布式事务最终一致性
 */
@Slf4j
@Service
public class LocalMessageServiceImpl implements LocalMessageService {

    @Autowired
    private LocalMessageMapper localMessageMapper;

    @Autowired
    private RocketMQTemplate rocketMQTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createMessage(LocalMessage message) {
        try {
            // 设置默认值
            if (message.getMessageStatus() == null) {
                message.setMessageStatus(LocalMessage.Status.PENDING);
            }
            if (message.getSendCount() == null) {
                message.setSendCount(0);
            }
            if (message.getMaxRetryCount() == null) {
                message.setMaxRetryCount(3);
            }

            int result = localMessageMapper.insert(message);
            log.info("本地消息已保存: messageId={}, businessId={}, businessType={}", 
                    message.getMessageId(), message.getBusinessId(), message.getBusinessType());
            
            return result > 0;
        } catch (Exception e) {
            log.error("保存本地消息失败: messageId={}", message.getMessageId(), e);
            throw new RuntimeException("保存本地消息失败", e);
        }
    }

    @Override
    public boolean sendMessage(String messageId) {
        try {
            // 查询消息
            LambdaQueryWrapper<LocalMessage> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(LocalMessage::getMessageId, messageId);
            LocalMessage message = localMessageMapper.selectOne(queryWrapper);

            if (message == null) {
                log.warn("消息不存在: messageId={}", messageId);
                return false;
            }

            // 发送到RocketMQ
            String destination = message.getTopic();
            if (message.getTag() != null && !message.getTag().isEmpty()) {
                destination = destination + ":" + message.getTag();
            }

            rocketMQTemplate.syncSend(destination, 
                    MessageBuilder.withPayload(message.getMessageBody()).build());

            // 更新为已发送状态
            markAsSent(messageId);
            
            log.info("消息发送成功: messageId={}, topic={}, tag={}", 
                    messageId, message.getTopic(), message.getTag());
            
            return true;
        } catch (Exception e) {
            log.error("发送消息失败: messageId={}", messageId, e);
            markAsFailed(messageId, e.getMessage());
            return false;
        }
    }

    @Override
    public void sendMessageBatch(List<LocalMessage> messages) {
        if (messages == null || messages.isEmpty()) {
            return;
        }

        for (LocalMessage message : messages) {
            try {
                sendMessage(message.getMessageId());
            } catch (Exception e) {
                log.error("批量发送消息失败: messageId={}", message.getMessageId(), e);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAsSent(String messageId) {
        LambdaUpdateWrapper<LocalMessage> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(LocalMessage::getMessageId, messageId)
                .set(LocalMessage::getMessageStatus, LocalMessage.Status.SENT)
                .set(LocalMessage::getSentTime, LocalDateTime.now())
                .setSql("send_count = send_count + 1");

        localMessageMapper.update(null, updateWrapper);
        log.debug("消息已标记为发送成功: messageId={}", messageId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAsFailed(String messageId, String errorMessage) {
        // 查询当前发送次数
        LambdaQueryWrapper<LocalMessage> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(LocalMessage::getMessageId, messageId);
        LocalMessage message = localMessageMapper.selectOne(queryWrapper);

        if (message == null) {
            return;
        }

        // 计算下次重试时间（指数退避策略）
        int nextRetrySeconds = (int) Math.pow(2, message.getSendCount()) * 60; // 1分钟、2分钟、4分钟...
        LocalDateTime nextRetryTime = LocalDateTime.now().plusSeconds(nextRetrySeconds);

        LambdaUpdateWrapper<LocalMessage> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(LocalMessage::getMessageId, messageId)
                .set(LocalMessage::getMessageStatus, LocalMessage.Status.FAILED)
                .set(LocalMessage::getErrorMessage, errorMessage)
                .set(LocalMessage::getNextRetryTime, nextRetryTime)
                .setSql("send_count = send_count + 1");

        localMessageMapper.update(null, updateWrapper);
        log.warn("消息已标记为发送失败: messageId={}, nextRetryTime={}, error={}", 
                messageId, nextRetryTime, errorMessage);
    }

    @Override
    public List<LocalMessage> getRetryMessages(int limit) {
        return localMessageMapper.selectRetryMessages(LocalDateTime.now(), limit);
    }

    @Override
    public List<LocalMessage> getMaxRetryFailedMessages(int limit) {
        return localMessageMapper.selectMaxRetryFailedMessages(limit);
    }

    @Override
    public void retryFailedMessages() {
        // 查询需要重试的消息（每次最多100条）
        List<LocalMessage> retryMessages = getRetryMessages(100);
        
        if (retryMessages.isEmpty()) {
            return;
        }

        log.info("开始重试失败消息，数量: {}", retryMessages.size());
        
        for (LocalMessage message : retryMessages) {
            try {
                sendMessage(message.getMessageId());
            } catch (Exception e) {
                log.error("重试发送消息失败: messageId={}", message.getMessageId(), e);
            }
        }

        // 记录超过最大重试次数的消息
        List<LocalMessage> maxRetryMessages = getMaxRetryFailedMessages(10);
        if (!maxRetryMessages.isEmpty()) {
            log.error("发现超过最大重试次数的消息，数量: {}", maxRetryMessages.size());
            for (LocalMessage message : maxRetryMessages) {
                log.error("消息发送彻底失败: messageId={}, businessId={}, businessType={}, sendCount={}", 
                        message.getMessageId(), message.getBusinessId(), 
                        message.getBusinessType(), message.getSendCount());
            }
        }
    }
}

