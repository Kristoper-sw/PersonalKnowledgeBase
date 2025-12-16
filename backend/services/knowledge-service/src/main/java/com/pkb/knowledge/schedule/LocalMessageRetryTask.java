package com.pkb.knowledge.schedule;

import com.pkb.knowledge.service.LocalMessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 本地消息重试定时任务
 * 定期扫描失败的消息并重试发送
 */
@Slf4j
@Component
public class LocalMessageRetryTask {

    @Autowired
    private LocalMessageService localMessageService;

    /**
     * 每分钟执行一次，重试失败的消息
     */
    @Scheduled(cron = "0 * * * * ?")
    public void retryFailedMessages() {
        try {
            log.debug("开始执行本地消息重试任务");
            localMessageService.retryFailedMessages();
            log.debug("本地消息重试任务执行完成");
        } catch (Exception e) {
            log.error("执行本地消息重试任务失败", e);
        }
    }
}

