package com.sqx.modules.soulmate.favorite.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 收藏切换结果
 */
@Data
@ApiModel("收藏切换结果")
public class FavoriteToggleResultVO {

    @ApiModelProperty("店员业务编号")
    private String staffId;

    @ApiModelProperty("是否已收藏")
    private Boolean favorited;
}
