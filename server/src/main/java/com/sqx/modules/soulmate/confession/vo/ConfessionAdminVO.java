package com.sqx.modules.soulmate.confession.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 管理端表白列表项 VO
 */
@Data
@ApiModel("管理端表白项")
public class ConfessionAdminVO {

    @ApiModelProperty("表白业务编号")
    private String confessionNo;

    @ApiModelProperty("发布用户展示名（管理端始终为真实昵称）")
    private String fromName;

    @ApiModelProperty("发布用户 ID")
    private Long fromUserId;

    @ApiModelProperty("目标店员业务编号")
    private String toStaffNo;

    @ApiModelProperty("目标店员展示名")
    private String toName;

    @ApiModelProperty("礼物名称")
    private String giftName;

    @ApiModelProperty("礼物分类")
    private String giftCat;

    @ApiModelProperty("现金价展示")
    private String price;

    @ApiModelProperty("消耗金币")
    private Integer coins;

    @ApiModelProperty("支付方式")
    private String payType;

    @ApiModelProperty("表白文案")
    private String content;

    @ApiModelProperty("是否匿名")
    private Boolean anonymous;

    @ApiModelProperty("审核状态 pending/approved/rejected")
    private String status;

    @ApiModelProperty("状态展示文案")
    private String statusText;

    @ApiModelProperty("审核备注")
    private String auditRemark;

    @ApiModelProperty("提交时间")
    private String time;

    @ApiModelProperty("审核时间")
    private String auditTime;

    @ApiModelProperty("关联订单号")
    private String orderNo;

    @ApiModelProperty("是否可退款")
    private Boolean canRefund;
}
