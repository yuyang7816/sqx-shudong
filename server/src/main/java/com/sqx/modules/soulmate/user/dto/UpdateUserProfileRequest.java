package com.sqx.modules.soulmate.user.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 更新用户资料请求
 */
@Data
@ApiModel("更新用户资料")
public class UpdateUserProfileRequest {

    @ApiModelProperty("昵称")
    private String nickname;

    @ApiModelProperty("头像 URL")
    private String avatar;
}
