package com.sqx.modules.soulmate.message.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sqx.modules.soulmate.message.entity.SoulmateNotifyMessageEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface SoulmateNotifyMessageDao extends BaseMapper<SoulmateNotifyMessageEntity> {

    int upsertNotifyMessage(SoulmateNotifyMessageEntity entity);

    List<SoulmateNotifyMessageEntity> selectByCategory(@Param("userId") Long userId,
                                                       @Param("role") String role,
                                                       @Param("category") String category,
                                                       @Param("offset") int offset,
                                                       @Param("limit") int limit);

    long countByCategory(@Param("userId") Long userId,
                         @Param("role") String role,
                         @Param("category") String category);

    int countUnreadByCategory(@Param("userId") Long userId,
                              @Param("role") String role,
                              @Param("category") String category);

    List<Map<String, Object>> countUnreadGroupByCategory(@Param("userId") Long userId,
                                                         @Param("role") String role);

    List<Map<String, Object>> selectTipSourceRows(@Param("userId") Long userId,
                                                  @Param("role") String role,
                                                  @Param("staffNo") String staffNo);

    List<Map<String, Object>> selectEvalSourceRows(@Param("userId") Long userId,
                                                   @Param("role") String role,
                                                   @Param("staffNo") String staffNo);

    List<Map<String, Object>> selectSystemSourceRows(@Param("userId") Long userId,
                                                     @Param("role") String role);

    int deleteMisclassifiedTipSystemNotifies(@Param("userId") Long userId,
                                             @Param("role") String role);

    int markRead(@Param("userId") Long userId,
                 @Param("messageNos") List<String> messageNos,
                 @Param("category") String category);
}
