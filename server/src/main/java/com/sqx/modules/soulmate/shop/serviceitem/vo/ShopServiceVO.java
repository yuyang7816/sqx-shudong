package com.sqx.modules.soulmate.shop.serviceitem.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 店员服务项目 VO（对齐 uniapp service-manage）
 */
@Data
@ApiModel("店员服务项目")
public class ShopServiceVO {

    @ApiModelProperty("服务项目业务 ID")
    private String id;

    @ApiModelProperty("服务名称")
    private String name;

    @ApiModelProperty("价格（元）")
    private Double price;

    @ApiModelProperty("时长展示")
    private String duration;

    @ApiModelProperty("是否启用")
    private Boolean enabled;
}
