package com.sqx.modules.soulmate.feedback.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 管理端反馈列表项
 */
@Data
@ApiModel("管理端反馈")
public class FeedbackAdminVO {

    @ApiModelProperty("反馈业务编号")
    private String feedbackNo;

    @ApiModelProperty("用户 ID")
    private String userId;

    @ApiModelProperty("用户手机号")
    private String userPhone;

    @ApiModelProperty("类型")
    private String type;

    @ApiModelProperty("类型文案")
    private String typeLabel;

    @ApiModelProperty("来源场景")
    private String fromScene;

    @ApiModelProperty("详情")
    private String detail;

    @ApiModelProperty("联系方式")
    private String contact;

    @ApiModelProperty("图片")
    private List<String> images;

    @ApiModelProperty("状态")
    private String status;

    @ApiModelProperty("状态文案")
    private String statusText;

    @ApiModelProperty("提交时间")
    private String submittedAt;

    @ApiModelProperty("审核备注")
    private String auditRemark;

    @ApiModelProperty("审核时间")
    private String auditTime;
}
