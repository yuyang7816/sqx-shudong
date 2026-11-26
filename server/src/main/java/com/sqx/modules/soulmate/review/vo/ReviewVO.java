package com.sqx.modules.soulmate.review.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 评价列表项（对齐 uniapp 评价中心 mock）
 */
@Data
@ApiModel("评价列表项")
public class ReviewVO {

    @ApiModelProperty("评价 ID")
    private String id;

    @ApiModelProperty("评价用户昵称")
    private String userName;

    @ApiModelProperty("用户头像")
    private String avatar;

    @ApiModelProperty("评价时间")
    private String time;

    @ApiModelProperty("星级评分")
    private Integer rating;

    @ApiModelProperty("评价内容")
    private String content;

    @ApiModelProperty("关联订单展示文案")
    private String orderInfo;

    @ApiModelProperty("订单业务编号")
    private String orderId;

    @ApiModelProperty("评价等级 good|medium")
    private String level;

    @ApiModelProperty("店员回复")
    private String merchantReply;

    @ApiModelProperty("评价图片")
    private List<String> images;
}
