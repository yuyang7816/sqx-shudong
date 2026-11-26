package com.sqx.modules.soulmate.stafflevel.controller;

import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.stafflevel.service.SoulmateStaffLevelService;
import com.sqx.modules.soulmate.stafflevel.vo.StaffLevelVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * C 端公开店员等级选项（盲盒筛选等）
 */
@RestController
@RequestMapping("/common")
@Api(value = "Soulmate公共店员等级", tags = {"Soulmate公共店员等级"})
public class StaffLevelCommonController {

    @Autowired
    private SoulmateStaffLevelService staffLevelService;

    @GetMapping("/staff-levels")
    @ApiOperation("启用中的店员等级选项")
    public SoulmateResult<List<StaffLevelVO>> options() {
        return SoulmateResult.ok(staffLevelService.listActiveOptions());
    }
}
