package com.sqx.modules.soulmate.wallet.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 收支明细条目（对齐 uniapp mock transactions）
 */
@Data
@ApiModel("钱包流水")
public class WalletTransactionVO {

    @ApiModelProperty("流水ID")
    private String id;

    @ApiModelProperty("类型 recharge/consume/tip/confession/refund")
    private String type;

    @ApiModelProperty("标题")
    private String title;

    @ApiModelProperty("时间描述，如 2026-06-01 09:15")
    private String desc;

    @ApiModelProperty("金额展示，如 +100 / -48")
    private String amount;

    @ApiModelProperty("金币变动，正数收入负数支出")
    private int coins;

    @ApiModelProperty("跳转类型 recharge/order/tip/confession")
    private String link;

    @ApiModelProperty("副标题，如订单号")
    private String sub;

    @ApiModelProperty("关联订单号")
    private String orderId;

    @ApiModelProperty("关联店员ID")
    private String staffId;

    @ApiModelProperty("关联店员名称")
    private String staffName;
}
