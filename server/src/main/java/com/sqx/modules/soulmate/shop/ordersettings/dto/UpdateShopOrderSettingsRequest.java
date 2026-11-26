package com.sqx.modules.soulmate.shop.ordersettings.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 更新店员接单设置
 */
@Data
@ApiModel("更新接单设置")
public class UpdateShopOrderSettingsRequest {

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
}
