package com.sqx.modules.soulmate.shop.profile.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("新增/更新店员资料选项")
public class ShopProfileOptionRequest {

    @ApiModelProperty("字典类型：shop_tag / shop_region / shop_horoscope")
    private String type;

    @ApiModelProperty("展示文案")
    private String value;

    @ApiModelProperty("排序，越小越靠前")
    private Integer orderNum;
}
