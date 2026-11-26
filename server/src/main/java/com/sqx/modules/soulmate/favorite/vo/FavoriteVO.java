package com.sqx.modules.soulmate.favorite.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 收藏列表项 VO
 */
@Data
@ApiModel("收藏店员项")
public class FavoriteVO {

    @ApiModelProperty("收藏记录 ID")
    private Long id;

    @ApiModelProperty("店员业务编号")
    private String staffId;

    @ApiModelProperty("店员展示名")
    private String staffName;

    @ApiModelProperty("昵称")
    private String name;

    @ApiModelProperty("头像")
    private String avatar;

    @ApiModelProperty("是否在线")
    private Boolean online;

    @ApiModelProperty("状态文案")
    private String statusText;

    @ApiModelProperty("等级文案")
    private String level;

    @ApiModelProperty("等级类型")
    private String levelType;

    @ApiModelProperty("语录")
    private String quote;

    @ApiModelProperty("标签")
    private List<FavoriteTagVO> tags;

    @ApiModelProperty("卡片样式 normal|featured")
    private String variant;
}
