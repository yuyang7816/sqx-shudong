package com.sqx.modules.soulmate.order.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 订单创建结果
 */
@Data
@ApiModel("订单结果")
public class OrderVO {

    @ApiModelProperty("订单业务编号")
    private String orderId;

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("订单类型")
    private String orderType;

    @ApiModelProperty("状态")
    private String status;

    @ApiModelProperty("状态文案")
    private String statusText;

    @ApiModelProperty("金币数")
    private Integer coinAmount;

    @ApiModelProperty("应付金额元")
    private BigDecimal amount;

    @ApiModelProperty("店员业务编号")
    private String staffId;

    @ApiModelProperty("店员名称")
    private String staffName;

    @ApiModelProperty("店员展示名")
    private String staffDisplayName;

    @ApiModelProperty("支付方式")
    private String payType;

    @ApiModelProperty("第三方支付参数（wx/alipay 时返回）")
    private Map<String, Object> payInfo;
}
