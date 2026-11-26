package com.sqx.modules.soulmate.review.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 提交订单评价
 */
@Data
@ApiModel("提交评价请求")
public class CreateReviewRequest {

    @ApiModelProperty("订单业务编号（orderNo）")
    private String orderId;

    @ApiModelProperty("星级评分 1-5")
    private Integer score;

    @ApiModelProperty("评价内容")
    private String content;

    @ApiModelProperty("评价图片 URL 列表（上传后路径）")
    private List<String> images;
}
