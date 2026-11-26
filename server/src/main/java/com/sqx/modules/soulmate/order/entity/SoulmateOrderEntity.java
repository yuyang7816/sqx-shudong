package com.sqx.modules.soulmate.order.entity;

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
 * Soulmate 订单（soulmate_order）
 */
@Data
@ApiModel("Soulmate订单")
@TableName("soulmate_order")
public class SoulmateOrderEntity implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("order_no")
    @ApiModelProperty("订单业务编号")
    private String orderNo;

    @TableField("order_type")
    @ApiModelProperty("订单类型 designated|blindbox|tip|confessionGift")
    private String orderType;

    @TableField("user_id")
    @ApiModelProperty("下单用户")
    private Long userId;

    @TableField("staff_no")
    @ApiModelProperty("店员业务编号")
    private String staffNo;

    @TableField("staff_name")
    @ApiModelProperty("店员展示名")
    private String staffName;

    @TableField("service_key")
    @ApiModelProperty("服务类型 key")
    private String serviceKey;

    @TableField("service_label")
    @ApiModelProperty("服务展示名")
    private String serviceLabel;

    @ApiModelProperty("服务时长")
    private String duration;

    @ApiModelProperty("联系方式")
    private String contact;

    @TableField("tip_mode")
    @ApiModelProperty("打赏方式 gift|amount")
    private String tipMode;

    @TableField("gift_id")
    @ApiModelProperty("礼物 ID")
    private String giftId;

    @TableField("gift_name")
    @ApiModelProperty("礼物名称")
    private String giftName;

    @TableField("coin_amount")
    @ApiModelProperty("金币数")
    private Integer coinAmount;

    @TableField("amount_yuan")
    @ApiModelProperty("应付金额元")
    private BigDecimal amountYuan;

    @ApiModelProperty("盲盒性别偏好")
    private String gender;

    @ApiModelProperty("盲盒等级偏好")
    private String level;

    @TableField("exclude_staff")
    @ApiModelProperty("盲盒排除店员")
    private String excludeStaff;

    @TableField("customer_name")
    @ApiModelProperty("下单用户展示名")
    private String customerName;

    @TableField("pay_type")
    @ApiModelProperty("支付方式 coin/wechat/alipay")
    private String payType;

    @ApiModelProperty("留言/备注")
    private String message;

    @ApiModelProperty("是否匿名")
    private Integer anonymous;

    @ApiModelProperty("状态 pending/in_progress/completed/cancelled/after_sales/rejected")
    private String status;

    @ApiModelProperty("是否已评价")
    private Integer evaluated;

    @TableField("accepted_at")
    private Date acceptedAt;

    @TableField("completed_at")
    private Date completedAt;

    @TableField("created_at")
    private Date createdAt;

    @TableField("updated_at")
    private Date updatedAt;

    @TableField("legacy_orders_id")
    private Long legacyOrdersId;
}
