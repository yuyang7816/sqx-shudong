package com.sqx.modules.soulmate.staff.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 店员权限查询结果
 */
@Data
@ApiModel("店员权限")
public class StaffAccessVO {

    @ApiModelProperty("是否具备店员权限（审核通过且资料 active）")
    private Boolean shopAccess;
}
