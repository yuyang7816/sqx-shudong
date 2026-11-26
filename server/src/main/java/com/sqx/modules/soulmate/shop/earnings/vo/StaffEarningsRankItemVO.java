package com.sqx.modules.soulmate.shop.earnings.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 店员收益排行单项
 */
@Data
@ApiModel("店员收益排行项")
public class StaffEarningsRankItemVO {

    @ApiModelProperty("名次")
    private Integer rank;

    @ApiModelProperty("店员业务编号")
    private String staffNo;

    @ApiModelProperty("展示名")
    private String name;

    @ApiModelProperty("头像")
    private String avatar;

    @ApiModelProperty("角标")
    private String badge;

    @ApiModelProperty("收益金额（元，字符串）")
    private String earnings;

    @ApiModelProperty("是否当前登录店员")
    private Boolean isMe;
}
