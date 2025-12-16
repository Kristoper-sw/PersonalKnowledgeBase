package com.pkb.knowledge.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pkb.knowledge.entity.KnowledgeBase;
import org.apache.ibatis.annotations.Mapper;

/**
 * 知识库Mapper接口
 */
@Mapper
public interface KnowledgeBaseMapper extends BaseMapper<KnowledgeBase> {
}
