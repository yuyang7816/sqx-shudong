package com.sqx.modules.soulmate.shop.earnings.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("店员提现结果")
public class ShopWithdrawResultVO {

    @ApiModelProperty("提现金额")
    private String amount;

    @ApiModelProperty("手续费")
    private String fee;

    @ApiModelProperty("实际到账")
    private String actual;

    @ApiModelProperty("渠道")
    private String channel;

    @ApiModelProperty("状态 pending/success")
    private String status;

    @ApiModelProperty("提示信息")
    private String message;
}
