package com.sqx.modules.soulmate.staff.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 管理端更新店员资料请求
 */
@Data
@ApiModel("管理端更新店员资料")
public class UpdateStaffAdminRequest {

    @ApiModelProperty("展示昵称")
    private String displayName;

    @ApiModelProperty("头像 URL")
    private String avatar;

    @ApiModelProperty("个性签名")
    private String signature;

    @ApiModelProperty("语录")
    private String quote;

    @ApiModelProperty("年龄")
    private Integer age;

    @ApiModelProperty("性别文案：男/女")
    private String gender;

    @ApiModelProperty("展示素材图 URL 列表（主图在前，最多 6 张）")
    private List<String> media;

    @ApiModelProperty("个人标签")
    private List<String> tags;

    @ApiModelProperty("地区")
    private String region;

    @ApiModelProperty("星座")
    private String horoscope;

    @ApiModelProperty("店员等级，如金牌/钻石")
    private String badge;

    @ApiModelProperty("状态 active/inactive")
    private String status;

    @ApiModelProperty("是否在线")
    private Boolean online;

    @ApiModelProperty("是否接单")
    private Boolean acceptOrder;

    @ApiModelProperty("排行积分")
    private BigDecimal rankScore;
}
