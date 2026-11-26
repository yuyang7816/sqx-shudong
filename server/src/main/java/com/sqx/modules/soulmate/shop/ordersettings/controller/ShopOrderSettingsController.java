package com.sqx.modules.soulmate.shop.ordersettings.controller;

import com.sqx.modules.app.annotation.Login;
import com.sqx.modules.app.annotation.LoginUser;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.soulmate.auth.entity.SoulmateStaffProfileEntity;
import com.sqx.modules.soulmate.common.annotation.ShopAccess;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.shop.interceptor.ShopAccessInterceptor;
import com.sqx.modules.soulmate.shop.ordersettings.dto.UpdateShopOrderSettingsRequest;
import com.sqx.modules.soulmate.shop.ordersettings.service.SoulmateShopOrderSettingsService;
import com.sqx.modules.soulmate.shop.ordersettings.vo.ShopOrderSettingsVO;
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
 * 店员接单设置 REST
 */
@RestController
@RequestMapping("/shop/order-settings")
@Api(value = "Soulmate店员接单设置", tags = {"Soulmate店员接单设置"})
public class ShopOrderSettingsController {

    @Autowired
    private SoulmateShopOrderSettingsService settingsService;

    @GetMapping
    @Login
    @ShopAccess
    @ApiOperation("获取接单设置")
    public SoulmateResult<ShopOrderSettingsVO> getSettings(
            @LoginUser UserEntity user,
            HttpServletRequest request) {
        SoulmateStaffProfileEntity profile = staffProfile(request);
        return SoulmateResult.ok(settingsService.getSettings(profile));
    }

    @PutMapping
    @Login
    @ShopAccess
    @ApiOperation("更新接单设置")
    public SoulmateResult<ShopOrderSettingsVO> updateSettings(
            @LoginUser UserEntity user,
            HttpServletRequest request,
            @RequestBody UpdateShopOrderSettingsRequest body) {
        SoulmateStaffProfileEntity profile = staffProfile(request);
        return SoulmateResult.ok(settingsService.updateSettings(profile, body));
    }

    private SoulmateStaffProfileEntity staffProfile(HttpServletRequest request) {
        return (SoulmateStaffProfileEntity) request.getAttribute(ShopAccessInterceptor.STAFF_PROFILE_KEY);
    }
}
