package com.sqx.modules.soulmate.shop.earnings.controller;

import com.sqx.modules.app.annotation.Login;
import com.sqx.modules.soulmate.auth.entity.SoulmateStaffProfileEntity;
import com.sqx.modules.soulmate.common.annotation.ShopAccess;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.shop.earnings.dto.ShopWithdrawAlipayAccountRequest;
import com.sqx.modules.soulmate.shop.earnings.dto.ShopWithdrawRequest;
import com.sqx.modules.soulmate.shop.earnings.dto.ShopWithdrawWechatAccountRequest;
import com.sqx.modules.soulmate.shop.earnings.service.SoulmateShopEarningsService;
import com.sqx.modules.soulmate.shop.earnings.vo.ShopWithdrawMetaVO;
import com.sqx.modules.soulmate.shop.earnings.vo.ShopWithdrawResultVO;
import com.sqx.modules.soulmate.shop.interceptor.ShopAccessInterceptor;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

/**
 * 店员提现 REST（复用 cash 模块）
 */
@RestController
@RequestMapping("/shop/withdraw")
@Api(value = "Soulmate店员提现", tags = {"Soulmate店员提现"})
public class ShopWithdrawController {

    @Autowired
    private SoulmateShopEarningsService earningsService;

    @GetMapping("/meta")
    @Login
    @ShopAccess
    @ApiOperation("提现页元数据（账户/费率/次数）")
    public SoulmateResult<ShopWithdrawMetaVO> meta(HttpServletRequest request) {
        return SoulmateResult.ok(earningsService.getWithdrawMeta(requireProfile(request)));
    }

    @PutMapping("/account/wechat")
    @Login
    @ShopAccess
    @ApiOperation("保存微信收款码")
    public SoulmateResult<ShopWithdrawMetaVO> saveWechat(
            HttpServletRequest request,
            @RequestBody ShopWithdrawWechatAccountRequest body) {
        return SoulmateResult.ok(earningsService.saveWechatAccount(requireProfile(request), body));
    }

    @PutMapping("/account/alipay")
    @Login
    @ShopAccess
    @ApiOperation("保存支付宝账号")
    public SoulmateResult<ShopWithdrawMetaVO> saveAlipay(
            HttpServletRequest request,
            @RequestBody ShopWithdrawAlipayAccountRequest body) {
        return SoulmateResult.ok(earningsService.saveAlipayAccount(requireProfile(request), body));
    }

    @PostMapping
    @Login
    @ShopAccess
    @ApiOperation("发起提现")
    public SoulmateResult<ShopWithdrawResultVO> withdraw(
            HttpServletRequest request,
            @RequestBody ShopWithdrawRequest body) {
        return SoulmateResult.ok(earningsService.withdraw(requireProfile(request), body));
    }

    private SoulmateStaffProfileEntity requireProfile(HttpServletRequest request) {
        return (SoulmateStaffProfileEntity) request.getAttribute(ShopAccessInterceptor.STAFF_PROFILE_KEY);
    }
}
