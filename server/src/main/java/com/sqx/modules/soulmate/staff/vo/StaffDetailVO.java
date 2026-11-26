package com.sqx.modules.soulmate.staff.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 店员详情 VO
 */
@Data
@ApiModel("店员详情")
public class StaffDetailVO {

    @ApiModelProperty("店员业务 ID")
    private String id;

    @ApiModelProperty("店员展示名")
    private String staffName;

    @ApiModelProperty("昵称")
    private String name;

    @ApiModelProperty("对外展示名")
    private String displayName;

    @ApiModelProperty("年龄")
    private Integer age;

    @ApiModelProperty("星座文案")
    private String zodiac;

    @ApiModelProperty("城市")
    private String city;

    @ApiModelProperty("性别 key")
    private String gender;

    @ApiModelProperty("是否在线")
    private Boolean online;

    @ApiModelProperty("头像")
    private String avatar;

    @ApiModelProperty("店员角标")
    private String badge;

    @ApiModelProperty("封面图")
    private String cover;

    @ApiModelProperty("展示素材图（主图在前，最多 6 张）")
    private List<String> gallery;

    @ApiModelProperty("语录")
    private String quote;

    @ApiModelProperty("服务标签（含样式）")
    private List<StaffServiceTagVO> serviceTags;

    @ApiModelProperty("价目表")
    private List<StaffPriceItemVO> priceList;

    @ApiModelProperty("打赏礼物（与礼物管理同源）")
    private List<StaffGiftVO> tipGifts;

    @ApiModelProperty("金额打赏快捷档位（金币）")
    private List<Integer> tipAmounts;

    @ApiModelProperty("是否已收藏")
    private Boolean favorite;
}
