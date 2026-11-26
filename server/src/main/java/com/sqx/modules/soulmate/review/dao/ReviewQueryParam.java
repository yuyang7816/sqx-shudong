package com.sqx.modules.soulmate.review.dao;

import lombok.Data;

/**
 * 评价分页/摘要查询条件
 */
@Data
public class ReviewQueryParam {

    /** user=我发出的评价；shop=我收到的评价 */
    private String role;

    private Long userId;

    private String staffNo;

    /** all|good|medium */
    private String filter;

    private String orderNo;

    private String userName;

    private String phone;

    private String content;

    private String staffName;
}
