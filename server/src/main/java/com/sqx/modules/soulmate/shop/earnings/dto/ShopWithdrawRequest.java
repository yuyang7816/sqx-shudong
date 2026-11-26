package com.sqx.modules.soulmate.shop.earnings.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("店员提现请求")
public class ShopWithdrawRequest {

    @ApiModelProperty("提现金额（元）")
    private Double amount;

    @ApiModelProperty("提现渠道 wechat/alipay")
    private String channel;

    @ApiModelProperty("收款账户展示名（可选）")
    private String account;
}
