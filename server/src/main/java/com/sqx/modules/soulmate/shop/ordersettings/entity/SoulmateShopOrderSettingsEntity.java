package com.sqx.modules.soulmate.shop.ordersettings.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 店员接单设置（soulmate_shop_order_settings）
 */
@Data
@ApiModel("店员接单设置")
@TableName("soulmate_shop_order_settings")
public class SoulmateShopOrderSettingsEntity implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("staff_no")
    @ApiModelProperty("店员业务编号")
    private String staffNo;

    @TableField("user_id")
    @ApiModelProperty("店员用户 ID")
    private Long userId;

    @TableField("auto_accept")
    @ApiModelProperty("盲盒自动接单 0否 1是")
    private Integer autoAccept;

    @TableField("order_limit")
    @ApiModelProperty("接单数量上限")
    private Integer orderLimit;

    @TableField("time_slot")
    @ApiModelProperty("接单时段")
    private String timeSlot;

    @ApiModelProperty("拒单关键词")
    private String keywords;

    @TableField("sound_notify")
    @ApiModelProperty("新订单声音提醒")
    private Integer soundNotify;

    @TableField("vibrate_notify")
    @ApiModelProperty("新消息震动")
    private Integer vibrateNotify;

    @TableField("updated_at")
    private Date updatedAt;
}
