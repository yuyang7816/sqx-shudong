package com.sqx.modules.soulmate.shop.dashboard.dao;

import com.sqx.modules.soulmate.shop.dashboard.dto.ShopDashboardDayRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface SoulmateShopDashboardDao {

    Long countTodayOrders(@Param("staffNo") String staffNo);

    BigDecimal sumTodayEarnings(@Param("userId") Long userId);

    Long countPendingOrders(@Param("staffNo") String staffNo);

    Long countTotalOrders(@Param("staffNo") String staffNo);

    Long countTotalTips(@Param("staffNo") String staffNo);

    Long countFavorites(@Param("userId") Long userId, @Param("staffNo") String staffNo);

    BigDecimal sumTotalIncome(@Param("userId") Long userId);

    List<ShopDashboardDayRow> listDailyStats(@Param("staffNo") String staffNo, @Param("days") int days);

    List<ShopDashboardDayRow> listDailyIncome(@Param("userId") Long userId, @Param("days") int days);

    Long countTotalVisitors(@Param("userId") Long userId);

    List<ShopDashboardDayRow> listDailyVisitors(@Param("userId") Long userId, @Param("days") int days);
}
