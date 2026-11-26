package com.sqx.modules.soulmate.wallet.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Map;

/**
 * 充值下单响应（含支付参数）
 */
@Data
@ApiModel("充值下单响应")
public class WalletRechargeVO {

    @ApiModelProperty("充值订单ID（pay_order.id）")
    private Long orderId;

    @ApiModelProperty("充值订单号")
    private String orderNo;

    @ApiModelProperty("到账金币")
    private int coins;

    @ApiModelProperty("支付金额（元）")
    private double price;

    @ApiModelProperty("支付方式 wechat/alipay")
    private String payType;

    @ApiModelProperty("客户端通道 mp/app/h5_wechat/h5")
    private String client;

    @ApiModelProperty("第三方支付参数，复用 wx/alipay 模块")
    private Map<String, Object> payParams;
}
