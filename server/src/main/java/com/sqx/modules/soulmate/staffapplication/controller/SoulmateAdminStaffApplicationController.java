package com.sqx.modules.soulmate.staffapplication.controller;

import com.sqx.modules.soulmate.application.dto.ApplicationAuditRequest;
import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.staffapplication.service.SoulmateStaffApplicationService;
import com.sqx.modules.soulmate.staffapplication.vo.StaffApplicationAdminVO;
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
 * Soulmate 管理端店员申请审核
 */
@RestController
@RequestMapping("/admin/staff-applications")
@Api(value = "Soulmate管理端店员申请", tags = {"Soulmate管理端店员申请"})
public class SoulmateAdminStaffApplicationController {

    @Autowired
    private SoulmateStaffApplicationService applicationService;

    @GetMapping
    @ApiOperation("店员申请列表（多维筛选）")
    public SoulmateResult<PageVo<StaffApplicationAdminVO>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) String applyNo,
            @RequestParam(required = false) String nickname,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String status) {
        return SoulmateResult.ok(applicationService.listAdminApplications(page, limit, applyNo, nickname, phone, status));
    }

    @PostMapping("/{id}/audit")
    @ApiOperation("店员申请审核（通过后写入店员资料）")
    public SoulmateResult<StaffApplicationAdminVO> audit(
            @PathVariable("id") String applyNo,
            @RequestBody ApplicationAuditRequest request) {
        return SoulmateResult.ok(applicationService.audit(applyNo, request));
    }
}
