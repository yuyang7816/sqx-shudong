package com.sqx.modules.soulmate.shop.profile.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("店员资料选项项（管理端）")
public class ShopProfileOptionItemVO {

    @ApiModelProperty("字典 ID")
    private Long id;

    @ApiModelProperty("类型")
    private String type;

    @ApiModelProperty("展示文案")
    private String value;

    @ApiModelProperty("排序")
    private Integer orderNum;
}
