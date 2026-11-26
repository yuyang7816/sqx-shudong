package com.sqx.modules.soulmate.favorite.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 收藏切换请求
 */
@Data
@ApiModel("收藏切换")
public class FavoriteToggleRequest {

    @ApiModelProperty("店员业务编号")
    private String staffId;
}
