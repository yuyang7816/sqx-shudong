package com.sqx.modules.soulmate.shop.earnings.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel("店员提现页元数据")
public class ShopWithdrawMetaVO {

    @ApiModelProperty("可提现金额")
    private String withdrawable;

    @ApiModelProperty("手续费率（小数，如 0.1=10%）")
    private String feeRate;

    @ApiModelProperty("每日提现次数上限")
    private Integer dailyLimit;

    @ApiModelProperty("今日已提现次数")
    private Integer todayCount;

    @ApiModelProperty("微信收款码 URL")
    private String wxImg;

    @ApiModelProperty("支付宝姓名")
    private String alipayName;

    @ApiModelProperty("支付宝账号（手机号）")
    private String alipayPhone;

    @ApiModelProperty("提现规则文案")
    private List<String> rules;
}
