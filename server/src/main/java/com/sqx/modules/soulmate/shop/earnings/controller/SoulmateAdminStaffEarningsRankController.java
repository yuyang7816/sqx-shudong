package com.sqx.modules.soulmate.shop.earnings.controller;

import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.shop.earnings.service.SoulmateShopEarningsService;
import com.sqx.modules.soulmate.shop.earnings.vo.StaffEarningsRankVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端：店员收益排行
 */
@RestController
@RequestMapping("/admin/staff-earnings-rank")
@Api(value = "Soulmate管理端店员收益排行", tags = {"Soulmate管理端店员收益排行"})
public class SoulmateAdminStaffEarningsRankController {

    @Autowired
    private SoulmateShopEarningsService earningsService;

    @GetMapping
    @ApiOperation("店员收益排行榜")
    public SoulmateResult<StaffEarningsRankVO> rank(
            @RequestParam(defaultValue = "day") String periodType,
            @RequestParam(required = false) String date,
            @RequestParam(defaultValue = "100") Integer limit) {
        return SoulmateResult.ok(earningsService.listEarningsRank(periodType, date, limit, null));
    }
}
