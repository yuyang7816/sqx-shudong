package com.sqx.modules.soulmate.order.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 店员端订单 VO
 */
@Data
@ApiModel("店员订单")
public class ShopOrderVO {

    @ApiModelProperty("订单 ID")
    private String id;

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("状态")
    private String status;

    @ApiModelProperty("状态文案")
    private String statusText;

    @ApiModelProperty("客户名称")
    private String customerName;

    @ApiModelProperty("客户头像")
    private String customerAvatar;

    @ApiModelProperty("列表时间简写")
    private String listTime;

    @ApiModelProperty("下单时间简写")
    private String orderTimeShort;

    @ApiModelProperty("下单时间完整")
    private String orderTimeFull;

    @ApiModelProperty("服务类型")
    private String serviceType;

    @ApiModelProperty("时长")
    private String duration;

    @ApiModelProperty("金额")
    private String amount;

    @ApiModelProperty("标签类型 designated|blindbox")
    private String tagType;

    @ApiModelProperty("标签文案")
    private String tagLabel;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("时间线提示")
    private String timelineHint;

    @ApiModelProperty("接单时间")
    private String acceptedTime;

    @ApiModelProperty("完成时间")
    private String completedTime;
}
