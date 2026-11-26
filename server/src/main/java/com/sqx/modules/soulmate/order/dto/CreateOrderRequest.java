package com.sqx.modules.soulmate.order.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 创建订单请求
 */
@Data
@ApiModel("创建订单")
public class CreateOrderRequest {

    @ApiModelProperty("订单类型 designated|blindbox|tip|confessionGift")
    private String type;

    @ApiModelProperty("店员业务编号")
    private String staffId;

    @ApiModelProperty("店员名称")
    private String staffName;

    @ApiModelProperty("店员展示名")
    private String staffDisplayName;

    @ApiModelProperty("服务类型 key")
    private String serviceKey;

    @ApiModelProperty("服务展示名")
    private String serviceLabel;

    @ApiModelProperty("服务名（兼容字段）")
    private String service;

    @ApiModelProperty("服务时长")
    private String duration;

    @ApiModelProperty("联系方式/微信号")
    private String contact;

    @ApiModelProperty("微信号（兼容字段）")
    private String wechat;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("盲盒性别偏好")
    private String gender;

    @ApiModelProperty("盲盒性别展示")
    private String genderLabel;

    @ApiModelProperty("盲盒等级")
    private String level;

    @ApiModelProperty("盲盒排除店员")
    private String excludeStaff;

    @ApiModelProperty("应付总额（元）")
    private BigDecimal total;

    @ApiModelProperty("打赏方式 gift|amount")
    private String tipType;

    @ApiModelProperty("礼物 ID")
    private String giftId;

    @ApiModelProperty("礼物名称")
    private String giftName;

    @ApiModelProperty("金币数/金额")
    private Integer amount;

    @ApiModelProperty("留言")
    private String message;

    @ApiModelProperty("是否匿名")
    private Boolean anonymous;

    @ApiModelProperty("支付方式 coin/wechat/alipay")
    private String payType;

    @ApiModelProperty("客户端通道 mp/app/h5_wechat/h5（微信/支付宝时必填）")
    private String client;
}
