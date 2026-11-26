package com.sqx.modules.soulmate.wallet.controller;

import com.sqx.modules.app.annotation.Login;
import com.sqx.modules.app.annotation.LoginUser;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.wallet.dto.WalletRechargeRequest;
import com.sqx.modules.soulmate.wallet.service.SoulmateWalletService;
import com.sqx.modules.soulmate.wallet.vo.WalletRechargeVO;
import com.sqx.modules.soulmate.wallet.vo.WalletTransactionVO;
import com.sqx.modules.soulmate.wallet.vo.WalletVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

/**
 * Soulmate 钱包门面（路径不含 context-path 前缀 /sqx_fast）
 */
@RestController
@RequestMapping("/wallet")
@Api(value = "Soulmate钱包", tags = {"Soulmate钱包"})
public class SoulmateWalletController {

    @Autowired
    private SoulmateWalletService walletService;

    @GetMapping
    @Login
    @ApiOperation("钱包概览：金币余额与充值档位")
    public SoulmateResult<WalletVO> getWallet(@LoginUser UserEntity user) {
        return SoulmateResult.ok(walletService.getWallet(user.getUserId()));
    }

    @GetMapping("/transactions")
    @Login
    @ApiOperation("收支明细分页")
    public SoulmateResult<PageVo<WalletTransactionVO>> listTransactions(
            @LoginUser UserEntity user,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer limit,
            @RequestParam(required = false) String direction) {
        return SoulmateResult.ok(walletService.listTransactions(user.getUserId(), page, limit, direction));
    }

    @PostMapping("/recharge")
    @Login
    @ApiOperation("创建充值订单并返回支付参数")
    public SoulmateResult<WalletRechargeVO> recharge(
            @LoginUser UserEntity user,
            @RequestBody WalletRechargeRequest request,
            HttpServletRequest httpRequest) {
        return SoulmateResult.ok(walletService.createRecharge(user.getUserId(), request, httpRequest));
    }
}
