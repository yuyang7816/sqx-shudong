package com.sqx.modules.soulmate.shop.profile.controller;

import com.sqx.modules.app.annotation.Login;
import com.sqx.modules.soulmate.auth.entity.SoulmateStaffProfileEntity;
import com.sqx.modules.soulmate.common.annotation.ShopAccess;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.shop.interceptor.ShopAccessInterceptor;
import com.sqx.modules.soulmate.shop.profile.dto.UpdateShopProfileRequest;
import com.sqx.modules.soulmate.shop.profile.service.SoulmateShopProfileService;
import com.sqx.modules.soulmate.shop.profile.vo.ShopProfileVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

/**
 * 店员资料设置 REST
 */
@RestController
@RequestMapping("/shop/profile")
@Api(value = "Soulmate店员资料", tags = {"Soulmate店员资料"})
public class ShopProfileController {

    @Autowired
    private SoulmateShopProfileService profileService;

    @GetMapping
    @Login
    @ShopAccess
    @ApiOperation("获取店员资料")
    public SoulmateResult<ShopProfileVO> getProfile(HttpServletRequest request) {
        SoulmateStaffProfileEntity profile = staffProfile(request);
        return SoulmateResult.ok(profileService.getProfile(profile));
    }

    @PutMapping
    @Login
    @ShopAccess
    @ApiOperation("更新店员资料")
    public SoulmateResult<ShopProfileVO> updateProfile(
            HttpServletRequest request,
            @RequestBody UpdateShopProfileRequest body) {
        SoulmateStaffProfileEntity profile = staffProfile(request);
        return SoulmateResult.ok(profileService.updateProfile(profile, body));
    }

    private SoulmateStaffProfileEntity staffProfile(HttpServletRequest request) {
        return (SoulmateStaffProfileEntity) request.getAttribute(ShopAccessInterceptor.STAFF_PROFILE_KEY);
    }
}
