package com.sqx.modules.soulmate.shop.catalog.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("服务时长价格")
public class ServicePriceItemVO {

    @ApiModelProperty("时长文案")
    private String duration;

    @ApiModelProperty("价格（元）")
    private Double price;
}
