package com.sqx.modules.soulmate.wallet.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 钱包概览（对齐 uniapp GET /wallet）
 */
@Data
@ApiModel("钱包概览")
public class WalletVO {

    @ApiModelProperty("金币余额，映射 user_money.money 1:1")
    private int coinBalance;

    @ApiModelProperty("充值档位列表")
    private List<RechargeOptionVO> rechargeOptions;
}
