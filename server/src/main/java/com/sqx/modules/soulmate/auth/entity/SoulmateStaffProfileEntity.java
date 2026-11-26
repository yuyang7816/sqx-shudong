package com.sqx.modules.soulmate.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * Soulmate 店员资料（soulmate_staff_profile）
 */
@Data
@ApiModel("Soulmate店员资料")
@TableName("soulmate_staff_profile")
public class SoulmateStaffProfileEntity implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("staff_no")
    @ApiModelProperty("店员业务编号")
    private String staffNo;

    @TableField("user_id")
    @ApiModelProperty("关联用户 ID")
    private Long userId;

    @TableField("display_name")
    @ApiModelProperty("对外展示昵称")
    private String displayName;

    @ApiModelProperty("头像")
    private String avatar;

    @ApiModelProperty("个性签名")
    private String signature;

    @ApiModelProperty("对外展示语录")
    private String quote;

    @ApiModelProperty("服务标签 JSON 数组")
    private String tags;

    @TableField("services_json")
    @ApiModelProperty("服务类型 key JSON 数组")
    private String servicesJson;

    @ApiModelProperty("所在地区 key")
    private String region;

    @ApiModelProperty("星座 key")
    private String horoscope;

    @ApiModelProperty("店员角标，如金牌/金牌店员/镇店")
    private String badge;

    @TableField("media_json")
    @ApiModelProperty("展示图 JSON")
    private String mediaJson;

    @TableField("online_status")
    @ApiModelProperty("在线状态 0离线 1在线")
    private Integer onlineStatus;

    @TableField("accept_order")
    @ApiModelProperty("是否接单")
    private Integer acceptOrder;

    @TableField("rank_score")
    @ApiModelProperty("排行积分")
    private BigDecimal rankScore;

    @TableField("favorite_count")
    @ApiModelProperty("收藏数")
    private Integer favoriteCount;

    @ApiModelProperty("状态 active/inactive")
    private String status;

    @TableField("created_at")
    private Date createdAt;

    @TableField("updated_at")
    private Date updatedAt;
}
