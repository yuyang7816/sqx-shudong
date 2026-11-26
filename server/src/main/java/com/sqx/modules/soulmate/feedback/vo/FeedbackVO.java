package com.sqx.modules.soulmate.feedback.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 反馈详情（对齐 uniapp mock payload）
 */
@Data
@ApiModel("反馈详情")
public class FeedbackVO {

    @ApiModelProperty("反馈业务编号")
    private String id;

    @ApiModelProperty("类型")
    private String type;

    @ApiModelProperty("类型展示文案")
    private String typeLabel;

    @ApiModelProperty("详情")
    private String detail;

    @ApiModelProperty("联系方式")
    private String contact;

    @ApiModelProperty("证据图片")
    private List<String> images;

    @ApiModelProperty("来源场景")
    private String from;

    @ApiModelProperty("提交时间")
    private String submittedAt;

    @ApiModelProperty("状态")
    private String status;

    @ApiModelProperty("状态展示文案")
    private String statusText;
}
