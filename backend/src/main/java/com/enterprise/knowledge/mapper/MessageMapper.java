package com.enterprise.knowledge.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.enterprise.knowledge.entity.Message;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 消息 Mapper 接口
 */
@Mapper
public interface MessageMapper extends BaseMapper<Message> {

    /**
     * 查询会话的所有消息（按时间排序）
     */
    List<Message> selectByConversationId(@Param("conversationId") Long conversationId);

    /**
     * 查询最近的消息（用于上下文）
     */
    List<Message> selectRecentMessages(@Param("conversationId") Long conversationId, @Param("limit") Integer limit);
}
