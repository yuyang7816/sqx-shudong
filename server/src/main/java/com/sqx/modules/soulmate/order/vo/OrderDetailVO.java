package com.sqx.modules.soulmate.order.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 用户端订单详情
 */
@Data
@ApiModel("用户订单详情")
public class OrderDetailVO {

    @ApiModelProperty("订单 ID")
    private String id;

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("订单类型")
    private String type;

    @ApiModelProperty("状态")
    private String status;

    @ApiModelProperty("状态文案")
    private String statusText;

    @ApiModelProperty("是否已评价")
    private Boolean evaluated;

    @ApiModelProperty("标题")
    private String title;

    @ApiModelProperty("店员业务编号")
    private String staffId;

    @ApiModelProperty("店员名称")
    private String staffName;

    @ApiModelProperty("店员展示名")
    private String staffDisplayName;

    @ApiModelProperty("店员头像")
    private String staffAvatar;

    @ApiModelProperty("店员角标")
    private String staffBadge;

    @ApiModelProperty("店员擅长（标签文案）")
    private String staffSkills;

    @ApiModelProperty("店员是否在线")
    private Boolean staffOnline;

    @ApiModelProperty("服务类型")
    private String serviceType;

    @ApiModelProperty("时长")
    private String duration;

    @ApiModelProperty("下单时间")
    private String orderTime;

    @ApiModelProperty("金额")
    private String amount;

    @ApiModelProperty("支付方式")
    private String payType;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("提示文案")
    private String notice;
}
