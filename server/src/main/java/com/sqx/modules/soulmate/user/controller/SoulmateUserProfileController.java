package com.sqx.modules.soulmate.user.controller;

import com.sqx.modules.app.annotation.Login;
import com.sqx.modules.app.annotation.LoginUser;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.common.vo.UserMeVO;
import com.sqx.modules.soulmate.user.dto.UpdateUserProfileRequest;
import com.sqx.modules.soulmate.user.service.SoulmateUserProfileService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户资料 REST（需求文档 GET/PUT /user/profile）
 */
@RestController
@RequestMapping("/user")
@Api(value = "Soulmate用户资料", tags = {"Soulmate用户资料"})
public class SoulmateUserProfileController {

    @Autowired
    private SoulmateUserProfileService userProfileService;

    @GetMapping("/profile")
    @Login
    @ApiOperation("获取用户资料")
    public SoulmateResult<UserMeVO> getProfile(@LoginUser UserEntity user) {
        return SoulmateResult.ok(userProfileService.getProfile(user));
    }

    @PutMapping("/profile")
    @Login
    @ApiOperation("更新用户资料")
    public SoulmateResult<UserMeVO> updateProfile(
            @LoginUser UserEntity user,
            @RequestBody UpdateUserProfileRequest body) {
        return SoulmateResult.ok(userProfileService.updateProfile(user, body));
    }
}
