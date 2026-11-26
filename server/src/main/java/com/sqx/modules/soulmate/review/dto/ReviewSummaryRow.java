package com.sqx.modules.soulmate.review.dto;

import lombok.Data;

/**
 * 评价摘要统计行
 */
@Data
public class ReviewSummaryRow {

    private Long total;

    private Double avgScore;

    private Long goodCount;

    private Long mediumCount;
}
