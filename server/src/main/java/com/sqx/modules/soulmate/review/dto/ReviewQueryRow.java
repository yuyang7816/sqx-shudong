package com.sqx.modules.soulmate.review.dto;

import lombok.Data;

/**
 * 评价联表查询行
 */
@Data
public class ReviewQueryRow {

    private Long id;

    private Long userId;

    private String userName;

    private String avatar;

    private Integer score;

    private String content;

    private String createTime;

    private String orderNo;

    private String staffNo;

    private String merchantReply;

    private String imagesJson;

    private String serviceLabel;

    private String duration;

    private String staffName;
}
