package com.sqx.modules.soulmate.review.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 管理端评价列表项
 */
@Data
@ApiModel("管理端评价")
public class ReviewAdminVO {

    @ApiModelProperty("评价 ID")
    private String reviewId;

    @ApiModelProperty("订单业务编号")
    private String orderNo;

    @ApiModelProperty("评价用户 ID")
    private String userId;

    @ApiModelProperty("评价用户昵称")
    private String userName;

    @ApiModelProperty("评价用户手机号")
    private String userPhone;

    @ApiModelProperty("店员业务编号")
    private String staffNo;

    @ApiModelProperty("店员展示名")
    private String staffName;

    @ApiModelProperty("星级评分")
    private Integer score;

    @ApiModelProperty("评价等级 good|medium")
    private String level;

    @ApiModelProperty("评价内容")
    private String content;

    @ApiModelProperty("店员回复")
    private String merchantReply;

    @ApiModelProperty("评价图片")
    private List<String> images;

    @ApiModelProperty("评价时间")
    private String createdAt;
}
