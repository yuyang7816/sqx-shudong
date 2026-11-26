package com.sqx.modules.soulmate.shop.earnings.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 店员收益排行榜响应
 */
@Data
@ApiModel("店员收益排行榜")
public class StaffEarningsRankVO {

    @ApiModelProperty("周期类型 day/month/year")
    private String periodType;

    @ApiModelProperty("筛选日期值，日=yyyy-MM-dd / 月=yyyy-MM / 年=yyyy")
    private String date;

    @ApiModelProperty("周期展示文案")
    private String periodLabel;

    @ApiModelProperty("上榜人数")
    private Integer total;

    @ApiModelProperty("排行列表")
    private List<StaffEarningsRankItemVO> list = new ArrayList<>();

    @ApiModelProperty("当前店员排名（店员端）")
    private StaffEarningsRankItemVO mine;
}
