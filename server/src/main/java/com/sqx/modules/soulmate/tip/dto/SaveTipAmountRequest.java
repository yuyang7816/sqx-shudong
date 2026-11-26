package com.sqx.modules.soulmate.tip.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("保存金额打赏档位")
public class SaveTipAmountRequest {

    @ApiModelProperty("打赏金币数")
    private Integer coins;

    @ApiModelProperty("排序")
    private Integer sort;

    @ApiModelProperty("状态 1正常 2下架")
    private Integer status;
}
