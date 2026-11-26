package com.sqx.modules.dataCenter.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface DataCenterDao {

    // ---------- 待办 ----------
    Integer countPendingCashOut();

    Integer countPendingStaffApplication();

    Integer countPendingFeedback();

    Integer countPendingAccountCancel();

    Integer countPendingServiceOrders();

    // ---------- 用户 ----------
    Integer countPhoneUsers();

    // ---------- 店员 ----------
    Integer countStaffByStatus(@Param("status") String status);

    Integer countStaffOnline();

    Integer countStaffAccepting();

    Integer countStaffCreatedByRange(@Param("startDate") String startDate, @Param("endDate") String endDate);

    // ---------- 订单 ----------
    Integer countOrdersByRange(@Param("startDate") String startDate, @Param("endDate") String endDate);

    Integer countOrdersByStatus(@Param("status") String status,
                                @Param("startDate") String startDate,
                                @Param("endDate") String endDate);

    Integer countOrdersByType(@Param("orderType") String orderType,
                              @Param("startDate") String startDate,
                              @Param("endDate") String endDate);

    Double sumOrderAmountYuanByRange(@Param("startDate") String startDate, @Param("endDate") String endDate);

    Long sumOrderCoinByRange(@Param("startDate") String startDate, @Param("endDate") String endDate);

    List<Map<String, Object>> selectOrderStatusDistribution(@Param("startDate") String startDate,
                                                            @Param("endDate") String endDate);

    List<Map<String, Object>> selectOrderTypeDistribution(@Param("startDate") String startDate,
                                                          @Param("endDate") String endDate);

    List<Map<String, Object>> selectOrderTrend(@Param("startDate") String startDate,
                                               @Param("endDate") String endDate);

    // ---------- 表白 ----------
    Integer countConfessionsByRange(@Param("startDate") String startDate, @Param("endDate") String endDate);

    Long sumConfessionCoinsByRange(@Param("startDate") String startDate, @Param("endDate") String endDate);

    // ---------- 互动 ----------
    Integer countFavorites();

    Integer countReviews();

    Integer countGoodReviews();

    Integer countChatSessions();

    Integer countVisitors();

    // ---------- 充值 / 提现 ----------
    Double sumRechargeByRange(@Param("startDate") String startDate, @Param("endDate") String endDate);

    Integer countRechargeByRange(@Param("startDate") String startDate, @Param("endDate") String endDate);

    Double sumCashOutByState(@Param("state") Integer state);

    Integer countCashOutByState(@Param("state") Integer state);

    // ---------- 趋势 ----------
    List<Map<String, Object>> selectUserTrend(@Param("startDate") String startDate,
                                              @Param("endDate") String endDate);

    List<Map<String, Object>> selectRechargeTrend(@Param("startDate") String startDate,
                                                  @Param("endDate") String endDate);
}
