package com.pkb.knowledge.controller;

import com.pkb.knowledge.message.KnowledgeStatusMessage;
import com.pkb.knowledge.service.KnowledgeStatusService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 知识处理状态控制器
 * 提供状态查询API
 */
@Slf4j
@RestController
@RequestMapping("/api/knowledge/status")
public class KnowledgeStatusController {

    @Autowired
    private KnowledgeStatusService statusService;

    /**
     * 获取处理状态
     * @param knowledgeId 知识ID
     * @return 状态信息
     */
    @GetMapping("/{knowledgeId}")
    public KnowledgeStatusMessage getProcessingStatus(@PathVariable Long knowledgeId) {
        log.info("查询处理状态: knowledgeId={}", knowledgeId);
        return statusService.getProcessingStatus(knowledgeId);
    }

    /**
     * 批量获取处理状态
     * @param knowledgeIds 知识ID列表
     * @return 状态信息列表
     */
    @PostMapping("/batch")
    public java.util.List<KnowledgeStatusMessage> getBatchProcessingStatus(
            @RequestBody java.util.List<Long> knowledgeIds) {
        log.info("批量查询处理状态: knowledgeIds={}", knowledgeIds);
        
        return knowledgeIds.stream()
                .map(statusService::getProcessingStatus)
                .collect(java.util.stream.Collectors.toList());
    }
}
