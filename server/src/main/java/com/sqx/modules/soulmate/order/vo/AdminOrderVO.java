package com.sqx.modules.soulmate.order.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 管理端订单列表项
 */
@Data
@ApiModel("管理端订单")
public class AdminOrderVO {

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("订单类型 designated|blindbox|tip|confessionGift|legacy")
    private String orderType;

    @ApiModelProperty("类型文案")
    private String orderTypeText;

    @ApiModelProperty("Soulmate 状态")
    private String status;

    @ApiModelProperty("状态文案")
    private String statusText;

    @ApiModelProperty("用户 ID")
    private Long userId;

    @ApiModelProperty("用户名称")
    private String customerName;

    @ApiModelProperty("店员编号")
    private String staffId;

    @ApiModelProperty("店员名称")
    private String staffName;

    @ApiModelProperty("服务类型")
    private String serviceType;

    @ApiModelProperty("时长")
    private String duration;

    @ApiModelProperty("金额")
    private String amount;

    @ApiModelProperty("支付方式")
    private String payType;

    @ApiModelProperty("下单时间")
    private String orderTime;

    @ApiModelProperty("礼物名称（打赏/表白）")
    private String giftName;

    @ApiModelProperty("打赏方式 gift|amount")
    private String tipMode;

    @ApiModelProperty("留言")
    private String message;
}
