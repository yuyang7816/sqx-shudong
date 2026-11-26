package com.sqx.modules.soulmate.wallet.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 内部扣款参数（供订单/表白模块调用）
 */
@Data
@ApiModel("钱包扣款参数")
public class WalletDeductParam {

    @ApiModelProperty("扣减金币数（正数）")
    private BigDecimal amount;

    @ApiModelProperty("业务类型 consume/tip/confession")
    private String bizType;

    @ApiModelProperty("业务幂等键，如订单号")
    private String bizId;

    @ApiModelProperty("流水标题")
    private String title;

    @ApiModelProperty("跳转 link：order/tip/confession")
    private String link;

    @ApiModelProperty("关联订单号")
    private String orderId;

    @ApiModelProperty("关联店员ID")
    private String staffId;

    @ApiModelProperty("关联店员名称")
    private String staffName;

    @ApiModelProperty("副标题")
    private String sub;
}
