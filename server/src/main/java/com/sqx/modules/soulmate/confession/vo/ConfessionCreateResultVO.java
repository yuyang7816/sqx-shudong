package com.sqx.modules.soulmate.confession.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Map;

/**
 * 发布表白结果
 */
@Data
@ApiModel("发布表白结果")
public class ConfessionCreateResultVO {

    @ApiModelProperty("表白业务编号")
    private String confessionNo;

    @ApiModelProperty("审核状态 pending")
    private String status;

    @ApiModelProperty("状态展示文案")
    private String statusText;

    @ApiModelProperty("关联 confessionGift 订单号（非 coin 支付时有值）")
    private String orderNo;

    @ApiModelProperty("支付方式")
    private String payType;

    @ApiModelProperty("客户端通道")
    private String client;

    @ApiModelProperty("第三方支付参数（wx/alipay 时返回）")
    private Map<String, Object> payParams;
}
