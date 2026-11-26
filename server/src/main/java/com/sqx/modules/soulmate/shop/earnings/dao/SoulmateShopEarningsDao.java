package com.sqx.modules.soulmate.shop.earnings.dao;

import com.sqx.modules.soulmate.shop.earnings.dto.ShopEarningsDayRow;
import com.sqx.modules.soulmate.shop.earnings.dto.StaffEarningsRankRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface SoulmateShopEarningsDao {

    BigDecimal sumPendingSettlement(@Param("staffNo") String staffNo);

    BigDecimal sumStaffIncomeTotal(@Param("userId") Long userId);

    List<ShopEarningsDayRow> listDailyIncome(@Param("staffNo") String staffNo, @Param("days") int days);

    List<ShopEarningsDayRow> listDailyStaffEarn(@Param("userId") Long userId, @Param("days") int days);

    /**
     * 店员净收益排行（收入 - 扣回），按区间筛选
     */
    List<StaffEarningsRankRow> listStaffEarningsRank(
            @Param("startTime") String startTime,
            @Param("endTime") String endTime,
            @Param("limit") int limit);

    /**
     * 指定店员在区间内的净收益
     */
    BigDecimal sumStaffNetEarningsInRange(
            @Param("userId") Long userId,
            @Param("startTime") String startTime,
            @Param("endTime") String endTime);

    /**
     * 区间内净收益高于指定金额的店员人数（用于计算我的名次）
     */
    int countStaffWithHigherEarnings(
            @Param("earnings") BigDecimal earnings,
            @Param("startTime") String startTime,
            @Param("endTime") String endTime);
}
