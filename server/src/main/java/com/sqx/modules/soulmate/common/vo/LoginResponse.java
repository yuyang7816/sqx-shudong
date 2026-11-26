package com.sqx.modules.soulmate.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Soulmate 登录响应（对齐移动端 auth 契约）
 */
@Data
@ApiModel("登录响应")
public class LoginResponse {

    @ApiModelProperty("访问令牌")
    private String token;

    @ApiModelProperty("刷新令牌")
    private String refreshToken;

    @ApiModelProperty("用户资料快照")
    private UserMeVO user;

    @ApiModelProperty("店员资料快照，无店员权限时为 null")
    private LoginShopProfileVo shopProfile;

    @Data
    @ApiModel("登录店员资料")
    public static class LoginShopProfileVo {
        @ApiModelProperty("店员业务编号")
        private String staffId;
        @ApiModelProperty("店员昵称")
        private String name;
        @ApiModelProperty("头像")
        private String avatar;
        @ApiModelProperty("个性签名")
        private String signature;
    }
}
