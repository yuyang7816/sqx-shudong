package com.sqx.modules.soulmate.shop.earnings.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 店员收益摘要（对齐 uniapp earnings 页 summary + 统计 Tab）
 */
@Data
@ApiModel("店员收益摘要")
public class ShopEarningsVO {

    @ApiModelProperty("可提现金额")
    private String withdrawable;

    @ApiModelProperty("总资产")
    private String totalAssets;

    @ApiModelProperty("待结算")
    private String pending;

    @ApiModelProperty("日统计")
    private List<ShopEarningsStatVO> dailyStats;

    @ApiModelProperty("月统计")
    private List<ShopEarningsStatVO> monthlyStats;

    @ApiModelProperty("当前店员等级名称")
    private String levelName;

    @ApiModelProperty("店员收益比例（百分比，如 70）")
    private String shareRate;

    @ApiModelProperty("平台分成规则文案")
    private List<String> platformRules;

    @Data
    @ApiModel("收益统计行")
    public static class ShopEarningsStatVO {
        private String date;
        private String month;
        private long orders;
        private long tips;
        private String income;
    }
}
