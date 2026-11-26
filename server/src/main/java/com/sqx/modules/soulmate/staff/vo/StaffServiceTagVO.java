package com.sqx.modules.soulmate.staff.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 店员服务标签
 */
@Data
@ApiModel("店员服务标签")
public class StaffServiceTagVO {

    @ApiModelProperty("标签文案")
    private String label;

    @ApiModelProperty("背景色")
    private String bg;

    @ApiModelProperty("文字色")
    private String color;
}
