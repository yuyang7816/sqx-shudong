package com.sqx.modules.soulmate.favorite.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 收藏标签
 */
@Data
@ApiModel("收藏标签")
public class FavoriteTagVO {

    @ApiModelProperty("标签文案")
    private String label;

    @ApiModelProperty("标签类型 purple|blue|tan")
    private String type;
}
