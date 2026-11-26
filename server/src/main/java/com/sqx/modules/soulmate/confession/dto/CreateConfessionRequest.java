package com.sqx.modules.soulmate.confession.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 发布表白请求
 */
@Data
@ApiModel("发布表白")
public class CreateConfessionRequest {

    @ApiModelProperty("目标店员业务编号")
    private String targetStaffId;

    @ApiModelProperty("礼物业务 ID")
    private String giftId;

    @ApiModelProperty("表白文案")
    private String content;

    @ApiModelProperty("是否匿名")
    private Boolean anonymous;

    @ApiModelProperty("支付方式 coin/wechat/alipay，默认 coin")
    private String payType;

    @ApiModelProperty("客户端通道 mp/app/h5_wechat/h5（微信/支付宝时必填）")
    private String client;
}
