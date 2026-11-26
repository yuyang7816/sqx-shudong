package com.sqx.modules.soulmate.staff.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 店员列表卡片 VO（对齐 uniapp mock staffList）
 */
@Data
@ApiModel("店员列表项")
public class StaffListVO {

    @ApiModelProperty("店员业务 ID")
    private String id;

    @ApiModelProperty("展示昵称")
    private String name;

    @ApiModelProperty("对外展示名")
    private String displayName;

    @ApiModelProperty("年龄")
    private Integer age;

    @ApiModelProperty("性别文案")
    private String gender;

    @ApiModelProperty("星座 key")
    private String zodiac;

    @ApiModelProperty("地区 key")
    private String region;

    @ApiModelProperty("服务类型 key 列表")
    private List<String> services;

    @ApiModelProperty("头像")
    private String avatar;

    @ApiModelProperty("店员角标")
    private String badge;

    @ApiModelProperty("服务标签")
    private List<String> tags;

    @ApiModelProperty("风格标签")
    private List<String> styleTags;

    @ApiModelProperty("语录")
    private String quote;

    @ApiModelProperty("起步价")
    private String price;

    @ApiModelProperty("是否在线")
    private Boolean online;

    @ApiModelProperty("是否已收藏")
    private Boolean liked;

    @ApiModelProperty("是否已收藏（详情字段名）")
    private Boolean favorite;
}
