package com.sqx.modules.soulmate.wallet.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 充值请求体
 */
@Data
@ApiModel("充值请求")
public class WalletRechargeRequest {

    @ApiModelProperty("支付方式 wechat/alipay")
    private String payType;

    @ApiModelProperty("客户端通道 mp/app/h5_wechat/h5")
    private String client;

    @ApiModelProperty("充值金币数（自定义金额时必填）")
    private Integer coins;

    @ApiModelProperty("支付金额元（自定义金额时必填，1:1 映射 coins）")
    private Double price;

    @ApiModelProperty("充值档位ID，选档位时传 payClassifyId")
    private Long payClassifyId;
}
