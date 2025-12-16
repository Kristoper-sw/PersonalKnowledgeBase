package com.pkb.knowledge.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pkb.knowledge.entity.LocalMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 本地消息表Mapper
 */
@Mapper
public interface LocalMessageMapper extends BaseMapper<LocalMessage> {

    /**
     * 查询需要重试的消息
     * 状态为待发送或失败，且重试次数未超过最大次数，且到达重试时间
     */
    @Select("SELECT * FROM local_message " +
            "WHERE message_status IN (0, 2) " +
            "AND send_count < max_retry_count " +
            "AND (next_retry_time IS NULL OR next_retry_time <= #{now}) " +
            "AND deleted = 0 " +
            "ORDER BY create_time ASC " +
            "LIMIT #{limit}")
    List<LocalMessage> selectRetryMessages(@Param("now") LocalDateTime now, @Param("limit") int limit);

    /**
     * 查询超过最大重试次数的失败消息
     */
    @Select("SELECT * FROM local_message " +
            "WHERE message_status = 2 " +
            "AND send_count >= max_retry_count " +
            "AND deleted = 0 " +
            "ORDER BY create_time ASC " +
            "LIMIT #{limit}")
    List<LocalMessage> selectMaxRetryFailedMessages(@Param("limit") int limit);
}

