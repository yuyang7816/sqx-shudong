package com.sqx.modules.soulmate.shop.earnings.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 店员收益排行 SQL 聚合行
 */
@Data
public class StaffEarningsRankRow {
    private Long userId;
    private String staffNo;
    private String name;
    private String avatar;
    private String badge;
    private BigDecimal earnings;
}
