package com.sqx.modules.soulmate.message.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("充值说明卡片")
public class AgreementRechargeCardVO {

    @ApiModelProperty("卡片 ID")
    private String id;

    @ApiModelProperty("标题")
    private String title;

    @ApiModelProperty("说明")
    private String desc;
}
