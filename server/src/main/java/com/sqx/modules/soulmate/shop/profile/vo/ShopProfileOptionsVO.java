package com.sqx.modules.soulmate.shop.profile.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 店员资料可选标签 / 地区 / 星座（管理端字典配置）
 */
@Data
@ApiModel("店员资料选项")
public class ShopProfileOptionsVO {

    @ApiModelProperty("个人标签")
    private List<String> tags = new ArrayList<>();

    @ApiModelProperty("地区")
    private List<String> regions = new ArrayList<>();

    @ApiModelProperty("星座")
    private List<String> horoscopes = new ArrayList<>();
}
