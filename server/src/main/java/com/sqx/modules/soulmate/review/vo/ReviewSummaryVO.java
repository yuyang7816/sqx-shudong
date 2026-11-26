package com.sqx.modules.soulmate.review.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Map;

/**
 * 评价中心摘要（对齐 uniapp evaluationSummary）
 */
@Data
@ApiModel("评价摘要")
public class ReviewSummaryVO {

    @ApiModelProperty("平均评分（一位小数）")
    private String score;

    @ApiModelProperty("四舍五入星级")
    private Integer scoreRounded;

    @ApiModelProperty("评价总数")
    private long total;

    @ApiModelProperty("好评数（4-5 星）")
    private long goodCount;

    @ApiModelProperty("中评数（3 星）")
    private long mediumCount;

    @ApiModelProperty("标签统计，含 good/medium 计数")
    private Map<String, Long> tagStats;
}
