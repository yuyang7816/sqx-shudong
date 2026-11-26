package com.sqx.modules.soulmate.staff.controller;

import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.staff.dto.UpdateStaffAdminRequest;
import com.sqx.modules.soulmate.staff.service.SoulmateAdminStaffService;
import com.sqx.modules.soulmate.staff.vo.StaffAdminVO;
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

/**
 * Soulmate 管理端店员资料
 */
@RestController
@RequestMapping("/admin/staffs")
@Api(value = "Soulmate管理端店员", tags = {"Soulmate管理端店员"})
public class SoulmateAdminStaffController {

    @Autowired
    private SoulmateAdminStaffService adminStaffService;

    @GetMapping
    @ApiOperation("店员列表（全部店员）")
    public SoulmateResult<PageVo<StaffAdminVO>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) String staffNo,
            @RequestParam(required = false) String displayName,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String badge,
            @RequestParam(required = false) String status) {
        return SoulmateResult.ok(adminStaffService.list(page, limit, staffNo, displayName, phone, badge, status));
    }

    @GetMapping("/{staffNo}")
    @ApiOperation("店员详情")
    public SoulmateResult<StaffAdminVO> detail(@PathVariable("staffNo") String staffNo) {
        return SoulmateResult.ok(adminStaffService.getByStaffNo(staffNo));
    }

    @PostMapping("/{staffNo}")
    @ApiOperation("修改店员资料 / 设置角标")
    public SoulmateResult<StaffAdminVO> update(
            @PathVariable("staffNo") String staffNo,
            @RequestBody UpdateStaffAdminRequest request) {
        return SoulmateResult.ok(adminStaffService.update(staffNo, request));
    }

    @PostMapping("/{staffNo}/revoke")
    @ApiOperation("取消店员身份")
    public SoulmateResult<StaffAdminVO> revoke(@PathVariable("staffNo") String staffNo) {
        return SoulmateResult.ok(adminStaffService.revoke(staffNo));
    }
}
