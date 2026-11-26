package com.sqx.modules.soulmate.shop.dashboard.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 看板按日聚合行
 */
@Data
public class ShopDashboardDayRow {

    /** 统计日期 yyyy-MM-dd */
    private String statDate;

    /** 订单笔数（指定/盲盒，不含打赏） */
    private Long orderCount;

    /** 打赏笔数 */
    private Long tipCount;

    /** 收入（元） */
    private BigDecimal income;

    /** 访客数（去重人数） */
    private Long visitorCount;
}
