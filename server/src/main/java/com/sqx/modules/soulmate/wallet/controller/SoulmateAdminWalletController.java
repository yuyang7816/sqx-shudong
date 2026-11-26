package com.sqx.modules.soulmate.wallet.controller;

import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.wallet.service.SoulmateWalletService;
import com.sqx.modules.soulmate.wallet.vo.RechargeOptionVO;
import com.sqx.modules.soulmate.wallet.vo.WalletTransactionVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Soulmate 钱包管理端配置（Shiro 鉴权，对接 admin 充值档位页）
 */
@RestController
@RequestMapping("/admin/wallet")
@Api(value = "Soulmate钱包管理", tags = {"Soulmate钱包管理"})
public class SoulmateAdminWalletController {

    @Autowired
    private SoulmateWalletService walletService;

    @GetMapping("/recharge-config")
    @ApiOperation("查询充值档位配置")
    public SoulmateResult<Map<String, Object>> getRechargeConfig() {
        List<RechargeOptionVO> list = walletService.listRechargeConfig();
        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        return SoulmateResult.ok(data);
    }

    @PostMapping("/recharge-config")
    @ApiOperation("新增或更新充值档位")
    public SoulmateResult<Void> saveRechargeConfig(@RequestBody RechargeOptionVO config) {
        walletService.saveRechargeConfig(config);
        return SoulmateResult.ok();
    }

    @GetMapping("/transactions")
    @ApiOperation("管理端查询指定用户钱包流水")
    public SoulmateResult<PageVo<WalletTransactionVO>> listUserTransactions(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) String direction) {
        return SoulmateResult.ok(walletService.listTransactions(userId, page, limit, direction));
    }
}
