package com.sqx.modules.soulmate.shop.catalog.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("店员服务开关")
public class ToggleStaffServiceRequest {

    @ApiModelProperty("是否开启")
    private Boolean enabled;
}
