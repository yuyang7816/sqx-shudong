package com.sqx.modules.soulmate.wallet.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 钱包退款参数（订单取消等场景）
 */
@Data
@ApiModel("钱包退款")
public class WalletRefundParam {

    @ApiModelProperty("退款金币数")
    private BigDecimal amount;

    @ApiModelProperty("业务类型 refund")
    private String bizType;

    @ApiModelProperty("幂等业务 ID")
    private String bizId;

    @ApiModelProperty("流水标题")
    private String title;

    @ApiModelProperty("关联订单号")
    private String orderId;
}
