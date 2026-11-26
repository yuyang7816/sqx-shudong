package com.sqx.modules.soulmate.shop.dashboard.controller;

import com.sqx.modules.app.annotation.Login;
import com.sqx.modules.soulmate.auth.entity.SoulmateStaffProfileEntity;
import com.sqx.modules.soulmate.common.annotation.ShopAccess;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.shop.dashboard.service.SoulmateShopDashboardService;
import com.sqx.modules.soulmate.shop.dashboard.vo.ShopDashboardVO;
import com.sqx.modules.soulmate.shop.interceptor.ShopAccessInterceptor;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

/**
 * 店员工作台 / 核心看板 REST
 */
@RestController
@RequestMapping("/shop/dashboard")
@Api(value = "Soulmate店员看板", tags = {"Soulmate店员看板"})
public class ShopDashboardController {

    @Autowired
    private SoulmateShopDashboardService dashboardService;

    @GetMapping
    @Login
    @ShopAccess
    @ApiOperation("工作台与看板统计（trend=7|30 可选）")
    public SoulmateResult<ShopDashboardVO> dashboard(
            HttpServletRequest request,
            @RequestParam(required = false) String trend) {
        SoulmateStaffProfileEntity profile = (SoulmateStaffProfileEntity) request.getAttribute(
                ShopAccessInterceptor.STAFF_PROFILE_KEY);
        return SoulmateResult.ok(dashboardService.getDashboard(profile, trend));
    }
}
