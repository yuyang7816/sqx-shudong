package com.sqx.modules.soulmate.application.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 管理端申请/反馈审核请求
 */
@Data
@ApiModel("申请审核")
public class ApplicationAuditRequest {

    @ApiModelProperty("审核动作 approve/reject")
    private String action;

    @ApiModelProperty("审核备注")
    private String remark;
}
