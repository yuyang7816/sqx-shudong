package com.sqx.modules.soulmate.shop.earnings.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 店员收支明细（对齐 uniapp transactionList）
 */
@Data
@ApiModel("店员收支明细")
public class ShopEarningTransactionVO {

    @ApiModelProperty("明细 ID")
    private String id;

    @ApiModelProperty("标题")
    private String title;

    @ApiModelProperty("日期")
    private String date;

    @ApiModelProperty("金额")
    private String amount;

    @ApiModelProperty("类型 income/expense")
    private String type;

    @ApiModelProperty("状态文案")
    private String status;

    @ApiModelProperty("状态类型 done/review")
    private String statusType;

    @ApiModelProperty("附加信息")
    private String sub;

    @ApiModelProperty("跳转 link")
    private String link;

    @ApiModelProperty("关联订单号")
    private String orderId;
}
