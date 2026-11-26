package com.sqx.modules.soulmate.shop.profile.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 店员资料设置 VO（对齐 uniapp profile-settings）
 */
@Data
@ApiModel("店员资料")
public class ShopProfileVO {

    @ApiModelProperty("头像")
    private String avatar;

    @ApiModelProperty("昵称")
    private String nickname;

    @ApiModelProperty("个性签名")
    private String signature;

    @ApiModelProperty("个人标签")
    private List<String> tags;

    @ApiModelProperty("地区")
    private String region;

    @ApiModelProperty("星座")
    private String horoscope;

    @ApiModelProperty("展示素材")
    private List<ShopProfileMediaVO> media;

    @Data
    @ApiModel("展示素材项")
    public static class ShopProfileMediaVO {
        private String id;
        @ApiModelProperty("类型 image/add/placeholder")
        private String type;
        private String url;
    }
}
