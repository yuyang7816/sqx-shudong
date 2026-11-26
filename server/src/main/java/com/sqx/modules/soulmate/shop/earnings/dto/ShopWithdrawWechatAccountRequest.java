package com.sqx.modules.soulmate.shop.earnings.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("保存微信收款码")
public class ShopWithdrawWechatAccountRequest {

    @ApiModelProperty("微信收款码图片 URL")
    private String wxImg;
}
