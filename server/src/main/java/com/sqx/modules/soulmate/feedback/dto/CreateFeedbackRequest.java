package com.sqx.modules.soulmate.feedback.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 投诉建议 / 注销申请提交（对齐 uniapp pages/feedback/index）
 */
@Data
@ApiModel("反馈提交")
public class CreateFeedbackRequest {

    @ApiModelProperty("类型 feature/staff/payment/other/account_cancel/complaint")
    private String type;

    @ApiModelProperty("反馈详情")
    private String detail;

    @ApiModelProperty("联系方式")
    private String contact;

    @ApiModelProperty("证据图片路径列表")
    private List<String> images;

    @ApiModelProperty("来源场景 cancel-account/wallet/settings 等")
    private String from;
}
