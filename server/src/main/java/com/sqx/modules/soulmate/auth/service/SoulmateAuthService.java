package com.sqx.modules.soulmate.auth.service;

import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.soulmate.common.vo.LoginResponse;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.common.vo.UserMeVO;

import java.util.Map;

/**
 * Soulmate 认证门面服务（委托 legacy UserService 登录逻辑）
 */
public interface SoulmateAuthService {

    SoulmateResult<Map<String, Object>> sendSmsCode(String phone);

    SoulmateResult<LoginResponse> smsLogin(Map<String, String> body);

    SoulmateResult<LoginResponse> wechatMiniLogin(Map<String, String> body);

    SoulmateResult<Void> logout(UserEntity user, String token);

    SoulmateResult<UserMeVO> me(UserEntity user);

    /** 微信内 H5：返回公众号 appId 与是否已绑定 wxOpenId */
    SoulmateResult<Map<String, Object>> wechatMpOAuthInfo(UserEntity user);

    /** 微信内 H5：用 OAuth code 绑定公众号 wxOpenId */
    SoulmateResult<Map<String, Object>> bindWechatMpOpenId(UserEntity user, String code);

    LoginResponse buildLoginResponse(UserEntity user, String token);
}
