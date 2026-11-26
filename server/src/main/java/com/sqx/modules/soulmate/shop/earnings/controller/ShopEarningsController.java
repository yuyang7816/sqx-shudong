package com.sqx.modules.soulmate.shop.earnings.controller;

import com.sqx.modules.app.annotation.Login;
import com.sqx.modules.soulmate.auth.entity.SoulmateStaffProfileEntity;
import com.sqx.modules.soulmate.common.annotation.ShopAccess;
import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.shop.earnings.service.SoulmateShopEarningsService;
import com.sqx.modules.soulmate.shop.earnings.vo.ShopEarningTransactionVO;
import com.sqx.modules.soulmate.shop.earnings.vo.ShopEarningsVO;
import com.sqx.modules.soulmate.shop.earnings.vo.StaffEarningsRankVO;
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
 * 店员收益与提现 REST
 */
@RestController
@RequestMapping("/shop/earnings")
@Api(value = "Soulmate店员收益", tags = {"Soulmate店员收益"})
public class ShopEarningsController {

    @Autowired
    private SoulmateShopEarningsService earningsService;

    @GetMapping
    @Login
    @ShopAccess
    @ApiOperation("收益摘要")
    public SoulmateResult<ShopEarningsVO> earnings(HttpServletRequest request) {
        SoulmateStaffProfileEntity profile = staffProfile(request);
        return SoulmateResult.ok(earningsService.getEarnings(profile));
    }

    @GetMapping("/transactions")
    @Login
    @ShopAccess
    @ApiOperation("收支明细")
    public SoulmateResult<PageVo<ShopEarningTransactionVO>> transactions(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer limit) {
        SoulmateStaffProfileEntity profile = staffProfile(request);
        return SoulmateResult.ok(earningsService.listTransactions(profile, page, limit));
    }

    @GetMapping("/rank")
    @Login
    @ShopAccess
    @ApiOperation("店员收益排行榜")
    public SoulmateResult<StaffEarningsRankVO> rank(
            HttpServletRequest request,
            @RequestParam(defaultValue = "day") String periodType,
            @RequestParam(required = false) String date,
            @RequestParam(defaultValue = "50") Integer limit) {
        SoulmateStaffProfileEntity profile = staffProfile(request);
        return SoulmateResult.ok(earningsService.listEarningsRank(periodType, date, limit, profile));
    }

    private SoulmateStaffProfileEntity staffProfile(HttpServletRequest request) {
        return (SoulmateStaffProfileEntity) request.getAttribute(ShopAccessInterceptor.STAFF_PROFILE_KEY);
    }
}
