package com.sqx.modules.soulmate.order.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 用户端订单列表项
 */
@Data
@ApiModel("用户订单列表项")
public class OrderListItemVO {

    @ApiModelProperty("订单 ID")
    private String id;

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("订单类型")
    private String type;

    @ApiModelProperty("店员展示名")
    private String staff;

    @ApiModelProperty("店员业务编号")
    private String staffId;

    @ApiModelProperty("店员头像")
    private String staffAvatar;

    @ApiModelProperty("服务类型")
    private String service;

    @ApiModelProperty("时长")
    private String duration;

    @ApiModelProperty("服务标签文案")
    private String serviceLabel;

    @ApiModelProperty("状态")
    private String status;

    @ApiModelProperty("状态文案")
    private String statusText;

    @ApiModelProperty("是否已评价")
    private Boolean evaluated;

    @ApiModelProperty("价格")
    private String price;

    @ApiModelProperty("完成时间")
    private String completeTime;
}
