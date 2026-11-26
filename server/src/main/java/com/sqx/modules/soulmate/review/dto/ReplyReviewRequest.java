package com.sqx.modules.soulmate.review.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 店员回复评价
 */
@Data
@ApiModel("店员回复评价请求")
public class ReplyReviewRequest {

    @ApiModelProperty("回复内容")
    private String reply;
}
