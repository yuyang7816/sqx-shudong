package com.sqx.modules.soulmate.shop.earnings.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("保存支付宝账号")
public class ShopWithdrawAlipayAccountRequest {

    @ApiModelProperty("真实姓名")
    private String name;

    @ApiModelProperty("手机号（作为支付宝账号）")
    private String phone;
}
