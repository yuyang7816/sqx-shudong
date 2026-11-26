package com.sqx.modules.soulmate.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Soulmate 当前用户资料（/auth/me 与登录 user 快照）
 */
@Data
@ApiModel("当前用户资料")
public class UserMeVO {

    @ApiModelProperty("用户业务 ID")
    private String userId;

    @ApiModelProperty("手机号")
    private String phone;

    @ApiModelProperty("昵称")
    private String nickname;

    @ApiModelProperty("头像")
    private String avatar;

    @ApiModelProperty("金币余额（聚合 user_money）")
    private Integer coinBalance;

    @ApiModelProperty("是否具备店员权限")
    private Boolean hasShopAccess;

    @ApiModelProperty("店员资料快照（昵称/头像/签名），无店员权限时为 null")
    private LoginResponse.LoginShopProfileVo shopProfile;

    @ApiModelProperty("店员申请状态文案，无待审申请时为 null")
    private String staffApplicationStatus;

    @ApiModelProperty("是否已绑定微信公众号 openId（微信内 H5 JSAPI 支付需要）")
    private Boolean wxMpBound;
}
