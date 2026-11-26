package com.sqx.modules.soulmate.auth.controller;

import com.sqx.modules.app.annotation.Login;
import com.sqx.modules.app.annotation.LoginUser;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.utils.JwtUtils;
import com.sqx.modules.soulmate.auth.service.SoulmateAuthService;
import com.sqx.modules.soulmate.common.vo.LoginResponse;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.common.vo.UserMeVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * Soulmate 认证门面（路径不含 context-path 前缀 /sqx_fast）
 */
@RestController
@RequestMapping("/auth")
@Api(value = "Soulmate认证", tags = {"Soulmate认证"})
public class SoulmateAuthController {

    @Autowired
    private SoulmateAuthService authService;
    @Autowired
    private JwtUtils jwtUtils;

    @PostMapping("/sms/send")
    @ApiOperation("发送短信验证码")
    public SoulmateResult<Map<String, Object>> sendSmsCode(@RequestBody Map<String, String> body) {
        String phone = body != null ? body.get("phone") : null;
        return authService.sendSmsCode(phone);
    }

    @PostMapping("/sms/login")
    @ApiOperation("手机号验证码登录")
    public SoulmateResult<LoginResponse> smsLogin(@RequestBody Map<String, String> body) {
        return authService.smsLogin(body);
    }

    @PostMapping("/wechat-mini/login")
    @ApiOperation("微信小程序授权登录")
    public SoulmateResult<LoginResponse> wechatMiniLogin(@RequestBody Map<String, String> body) {
        return authService.wechatMiniLogin(body);
    }

    @PostMapping("/logout")
    @Login
    @ApiOperation("退出登录")
    public SoulmateResult<Void> logout(@LoginUser UserEntity user, HttpServletRequest request) {
        String token = request.getHeader(jwtUtils.getHeader());
        if (token == null || token.trim().isEmpty()) {
            token = request.getParameter(jwtUtils.getHeader());
        }
        return authService.logout(user, token);
    }

    @GetMapping("/me")
    @Login
    @ApiOperation("当前登录用户资料")
    public SoulmateResult<UserMeVO> me(@LoginUser UserEntity user) {
        return authService.me(user);
    }

    @GetMapping("/wechat-mp")
    @Login
    @ApiOperation("微信内 H5 公众号授权信息（appId / 是否已绑定）")
    public SoulmateResult<Map<String, Object>> wechatMpOAuthInfo(@LoginUser UserEntity user) {
        return authService.wechatMpOAuthInfo(user);
    }

    @PostMapping("/wechat-mp/bind")
    @Login
    @ApiOperation("微信内 H5：OAuth code 绑定公众号 openId")
    public SoulmateResult<Map<String, Object>> bindWechatMpOpenId(
            @LoginUser UserEntity user,
            @RequestBody Map<String, String> body) {
        String code = body != null ? body.get("code") : null;
        return authService.bindWechatMpOpenId(user, code);
    }
}
