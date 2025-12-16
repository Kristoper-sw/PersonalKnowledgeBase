package com.pkb.knowledge.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pkb.knowledge.dto.KnowledgeCreateRequest;
import com.pkb.knowledge.dto.KnowledgeQueryRequest;
import com.pkb.knowledge.dto.KnowledgeUpdateRequest;
import com.pkb.knowledge.entity.KnowledgeBase;

import java.util.List;

/**
 * 知识服务接口
 */
public interface KnowledgeService extends IService<KnowledgeBase> {

    /**
     * 创建知识
     *
     * @param request 创建请求
     * @param userId 用户ID
     * @return 知识信息
     */
    KnowledgeBase createKnowledge(KnowledgeCreateRequest request, Long userId);

    /**
     * 更新知识
     *
     * @param id 知识ID
     * @param request 更新请求
     * @param userId 用户ID
     * @return 知识信息
     */
    KnowledgeBase updateKnowledge(Long id, KnowledgeUpdateRequest request, Long userId);

    /**
     * 删除知识
     *
     * @param id 知识ID
     * @param userId 用户ID
     */
    void deleteKnowledge(Long id, Long userId);

    /**
     * 获取知识详情
     *
     * @param id 知识ID
     * @param userId 用户ID
     * @return 知识信息
     */
    KnowledgeBase getKnowledgeDetail(Long id, Long userId);

    /**
     * 分页查询知识列表
     *
     * @param request 查询请求
     * @param userId 用户ID
     * @param current 当前页
     * @param size 页大小
     * @return 知识列表
     */
    Page<KnowledgeBase> getKnowledgeList(KnowledgeQueryRequest request, Long userId, Integer current, Integer size);

    /**
     * 搜索知识
     *
     * @param keyword 关键词
     * @param userId 用户ID
     * @param current 当前页
     * @param size 页大小
     * @return 知识列表
     */
    Page<KnowledgeBase> searchKnowledge(String keyword, Long userId, Integer current, Integer size);

    /**
     * 获取用户的知识统计
     *
     * @param userId 用户ID
     * @return 统计信息
     */
    Object getUserKnowledgeStats(Long userId);

    /**
     * 增加浏览次数
     *
     * @param id 知识ID
     */
    void incrementViewCount(Long id);

    /**
     * 点赞知识
     *
     * @param id 知识ID
     * @param userId 用户ID
     */
    void likeKnowledge(Long id, Long userId);

    /**
     * 取消点赞
     *
     * @param id 知识ID
     * @param userId 用户ID
     */
    void unlikeKnowledge(Long id, Long userId);

    /**
     * 分享知识
     *
     * @param id 知识ID
     * @param userId 用户ID
     */
    void shareKnowledge(Long id, Long userId);

    /**
     * 获取相关知识
     *
     * @param id 知识ID
     * @param limit 限制数量
     * @return 相关知识列表
     */
    List<KnowledgeBase> getRelatedKnowledge(Long id, Integer limit);

    /**
     * 批量删除知识
     *
     * @param ids 知识ID列表
     * @param userId 用户ID
     */
    void batchDeleteKnowledge(List<Long> ids, Long userId);

    /**
     * 批量更新知识分类
     *
     * @param ids 知识ID列表
     * @param categoryId 分类ID
     * @param userId 用户ID
     */
    void batchUpdateCategory(List<Long> ids, Long categoryId, Long userId);
}
