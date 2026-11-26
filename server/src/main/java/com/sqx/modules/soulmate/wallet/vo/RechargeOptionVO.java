package com.sqx.modules.soulmate.wallet.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 充值档位（映射 pay_classify）
 */
@Data
@ApiModel("充值档位")
public class RechargeOptionVO {

    @ApiModelProperty("充值分类ID，对应 payClassifyId")
    private Long payClassifyId;

    @ApiModelProperty("到账金币数")
    private int coins;

    @ApiModelProperty("售价（元）")
    private double price;

    @ApiModelProperty("赠送金币")
    private int giveCoins;

    @ApiModelProperty("排序")
    private Integer sort;
}
