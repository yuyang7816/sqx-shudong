package com.sqx.modules.soulmate.tip.controller;

import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.tip.dto.SaveTipAmountRequest;
import com.sqx.modules.soulmate.tip.service.SoulmateTipAmountService;
import com.sqx.modules.soulmate.tip.vo.TipAmountVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/tip-amounts")
@Api(value = "Soulmate管理端金额打赏配置", tags = {"Soulmate管理端金额打赏配置"})
public class SoulmateAdminTipAmountController {

    @Autowired
    private SoulmateTipAmountService tipAmountService;

    @GetMapping
    @ApiOperation("金额打赏档位分页")
    public SoulmateResult<PageVo<TipAmountVO>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) Integer status) {
        return SoulmateResult.ok(tipAmountService.listAdmin(page, limit, status));
    }

    @PostMapping
    @ApiOperation("新增金额打赏档位")
    public SoulmateResult<TipAmountVO> create(@RequestBody SaveTipAmountRequest request) {
        return SoulmateResult.ok(tipAmountService.create(request));
    }

    @PostMapping("/{id}")
    @ApiOperation("更新金额打赏档位")
    public SoulmateResult<TipAmountVO> update(
            @PathVariable("id") Long id,
            @RequestBody SaveTipAmountRequest request) {
        return SoulmateResult.ok(tipAmountService.update(id, request));
    }

    @PostMapping("/{id}/delete")
    @ApiOperation("删除金额打赏档位")
    public SoulmateResult<Void> delete(@PathVariable("id") Long id) {
        tipAmountService.delete(id);
        return SoulmateResult.ok();
    }
}
