package com.sqx.modules.soulmate.tip.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("金额打赏档位")
public class TipAmountVO {

    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("打赏金币数")
    private Integer coins;

    @ApiModelProperty("排序")
    private Integer sort;

    @ApiModelProperty("状态 1正常 2下架")
    private Integer status;
}
