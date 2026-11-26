package com.sqx.modules.soulmate.confession.entity;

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
 * Soulmate 表白墙记录（soulmate_confession）
 */
@Data
@ApiModel("表白墙记录")
@TableName("soulmate_confession")
public class SoulmateConfessionEntity implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("confession_no")
    @ApiModelProperty("表白业务编号")
    private String confessionNo;

    @TableField("from_user_id")
    @ApiModelProperty("发布用户 ID")
    private Long fromUserId;

    @TableField("from_user_name")
    @ApiModelProperty("发布用户展示名快照")
    private String fromUserName;

    @TableField("to_staff_no")
    @ApiModelProperty("目标店员业务编号")
    private String toStaffNo;

    @TableField("to_staff_name")
    @ApiModelProperty("目标店员展示名快照")
    private String toStaffName;

    @ApiModelProperty("表白文案")
    private String content;

    @TableField("gift_id")
    @ApiModelProperty("礼物业务 ID")
    private String giftId;

    @TableField("gift_name")
    @ApiModelProperty("礼物名称")
    private String giftName;

    @TableField("gift_cat")
    @ApiModelProperty("礼物分类展示文案")
    private String giftCat;

    @TableField("pay_type")
    @ApiModelProperty("支付方式 coin/wechat/alipay")
    private String payType;

    @ApiModelProperty("现金金额（元）")
    private BigDecimal amount;

    @ApiModelProperty("消耗金币")
    private Integer coins;

    @ApiModelProperty("是否匿名 0否 1是")
    private Integer anonymous;

    @ApiModelProperty("审核状态 pending/approved/rejected")
    private String status;

    @TableField("status_text")
    @ApiModelProperty("状态展示文案")
    private String statusText;

    @TableField("audit_remark")
    @ApiModelProperty("审核备注")
    private String auditRemark;

    @TableField("audit_time")
    @ApiModelProperty("审核时间")
    private Date auditTime;

    @TableField("order_no")
    @ApiModelProperty("关联 confessionGift 订单号")
    private String orderNo;

    @TableField("created_at")
    private Date createdAt;

    @TableField("updated_at")
    private Date updatedAt;
}
