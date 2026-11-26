package com.sqx.modules.soulmate.stafflevel.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@ApiModel("店员等级")
public class StaffLevelVO {

    private Long id;

    @ApiModelProperty("等级名称")
    private String name;

    @ApiModelProperty("店员收益比例（百分比）")
    private BigDecimal shareRate;

    @ApiModelProperty("排序")
    private Integer sort;

    @ApiModelProperty("状态")
    private String status;

    @ApiModelProperty("更新时间")
    private String updatedAt;
}
