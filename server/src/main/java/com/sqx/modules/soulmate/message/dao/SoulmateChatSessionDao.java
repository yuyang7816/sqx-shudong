package com.sqx.modules.soulmate.message.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sqx.modules.soulmate.message.dto.ChatSessionRow;
import com.sqx.modules.soulmate.message.entity.SoulmateChatSessionEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SoulmateChatSessionDao extends BaseMapper<SoulmateChatSessionEntity> {

    List<ChatSessionRow> selectSessionPage(@Param("viewerUserId") Long viewerUserId,
                                           @Param("role") String role,
                                           @Param("orderNo") String orderNo,
                                           @Param("offset") int offset,
                                           @Param("limit") int limit);

    long countSessions(@Param("viewerUserId") Long viewerUserId,
                       @Param("role") String role,
                       @Param("orderNo") String orderNo);

    int countUnreadChat(@Param("viewerUserId") Long viewerUserId,
                        @Param("role") String role,
                        @Param("orderNo") String orderNo);

    /** 标记该用户作为接收方的全部私聊未读 */
    int markAllChatReadForUser(@Param("viewerUserId") Long viewerUserId);
}
