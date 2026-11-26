package com.sqx.modules.soulmate.staff.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 店员服务项目价目
 */
@Data
@ApiModel("店员价目项")
public class StaffPriceItemVO {

    @ApiModelProperty("服务项目 ID")
    private String id;

    @ApiModelProperty("服务名称")
    private String name;

    @ApiModelProperty("服务图标")
    private String iconUrl;

    @ApiModelProperty("服务说明")
    private String desc;

    @ApiModelProperty("价格（金币）")
    private Integer price;
}
