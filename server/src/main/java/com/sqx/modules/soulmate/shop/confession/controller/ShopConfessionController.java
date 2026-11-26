package com.sqx.modules.soulmate.shop.confession.controller;

import com.sqx.modules.app.annotation.Login;
import com.sqx.modules.soulmate.auth.entity.SoulmateStaffProfileEntity;
import com.sqx.modules.soulmate.common.annotation.ShopAccess;
import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.confession.service.SoulmateConfessionService;
import com.sqx.modules.soulmate.confession.vo.ConfessionCardVO;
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
 * 店员端收到的表白
 */
@RestController
@RequestMapping("/shop/confessions")
@Api(value = "Soulmate店员表白", tags = {"Soulmate店员表白"})
public class ShopConfessionController {

    @Autowired
    private SoulmateConfessionService confessionService;

    @GetMapping
    @Login
    @ShopAccess
    @ApiOperation("收到的表白列表")
    public SoulmateResult<PageVo<ConfessionCardVO>> listReceived(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer limit) {
        SoulmateStaffProfileEntity profile =
                (SoulmateStaffProfileEntity) request.getAttribute(ShopAccessInterceptor.STAFF_PROFILE_KEY);
        return SoulmateResult.ok(confessionService.listReceived(profile.getStaffNo(), page, limit));
    }
}
