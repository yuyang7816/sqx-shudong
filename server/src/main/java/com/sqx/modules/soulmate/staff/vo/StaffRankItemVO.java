package com.sqx.modules.soulmate.staff.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 排行榜 podium 单项
 */
@Data
@ApiModel("排行榜项")
public class StaffRankItemVO {

    @ApiModelProperty("名次 1/2/3")
    private Integer rank;

    @ApiModelProperty("店员业务 ID")
    private String id;

    @ApiModelProperty("展示名")
    private String name;

    @ApiModelProperty("头像")
    private String avatar;
}
