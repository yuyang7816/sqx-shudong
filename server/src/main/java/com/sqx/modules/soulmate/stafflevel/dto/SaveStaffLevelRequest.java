package com.sqx.modules.soulmate.stafflevel.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@ApiModel("保存店员等级")
public class SaveStaffLevelRequest {

    @ApiModelProperty("等级名称，如金牌/钻石")
    private String name;

    @ApiModelProperty("店员收益比例（百分比，如 70）")
    private BigDecimal shareRate;

    @ApiModelProperty("排序")
    private Integer sort;

    @ApiModelProperty("状态 active/inactive")
    private String status;
}
