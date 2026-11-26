package com.sqx.modules.soulmate.feedback.entity;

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
 * Soulmate 投诉建议 / 注销申请（soulmate_feedback）
 */
@Data
@ApiModel("Soulmate反馈")
@TableName("soulmate_feedback")
public class SoulmateFeedbackEntity implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("feedback_no")
    @ApiModelProperty("反馈业务编号")
    private String feedbackNo;

    @TableField("user_id")
    @ApiModelProperty("用户 ID")
    private Long userId;

    @ApiModelProperty("类型 feature/staff/payment/other/account_cancel/complaint")
    private String type;

    @TableField("type_label")
    @ApiModelProperty("类型展示文案")
    private String typeLabel;

    @TableField("from_scene")
    @ApiModelProperty("来源场景 wallet/settings/cancel-account 等")
    private String fromScene;

    @ApiModelProperty("反馈详情")
    private String detail;

    @ApiModelProperty("联系方式")
    private String contact;

    @TableField("images_json")
    @ApiModelProperty("图片 JSON 数组")
    private String imagesJson;

    @ApiModelProperty("状态 pending/processing/done")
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

    @TableField("created_at")
    private Date createdAt;
}
