package com.sqx.modules.soulmate.confession.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 管理端表白审核请求
 */
@Data
@ApiModel("表白审核")
public class ConfessionAuditRequest {

    @ApiModelProperty("审核动作 approve/reject")
    private String action;

    @ApiModelProperty("审核备注")
    private String remark;
}
