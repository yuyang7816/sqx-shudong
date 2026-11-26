package com.sqx.modules.soulmate.shop.ordersettings.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 店员接单设置 VO（对齐 uniapp order-settings 表单）
 */
@Data
@ApiModel("店员接单设置")
public class ShopOrderSettingsVO {

    @ApiModelProperty("接单开关（工作台）")
    private Boolean acceptOrder;

    @ApiModelProperty("盲盒自动接单")
    private Boolean autoAccept;

    @ApiModelProperty("接单数量上限")
    private Integer orderLimit;

    @ApiModelProperty("接单时段")
    private String timeSlot;

    @ApiModelProperty("拒单关键词")
    private String keywords;

    @ApiModelProperty("新订单声音提醒")
    private Boolean soundNotify;

    @ApiModelProperty("新消息震动")
    private Boolean vibrateNotify;

    @ApiModelProperty("管理端配置的接单数量上限可选项")
    private java.util.List<Integer> orderLimitOptions;

    @ApiModelProperty("兼容字段：时段由店员自设，固定为空")
    private java.util.List<String> timeSlotOptions;
}
