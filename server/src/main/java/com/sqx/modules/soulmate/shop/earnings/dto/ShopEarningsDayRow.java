package com.sqx.modules.soulmate.shop.earnings.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ShopEarningsDayRow {
    private String statDate;
    private Long orderCount;
    private Long tipCount;
    private BigDecimal income;
}
