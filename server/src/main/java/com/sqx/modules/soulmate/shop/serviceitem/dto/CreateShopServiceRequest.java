package com.sqx.modules.soulmate.shop.serviceitem.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("新增店员服务项目")
public class CreateShopServiceRequest {

    @ApiModelProperty("服务名称")
    private String name;

    @ApiModelProperty("价格（元）")
    private Double price;

    @ApiModelProperty("时长，如 1小时")
    private String duration;

    @ApiModelProperty("是否启用，默认 true")
    private Boolean enabled;
}
