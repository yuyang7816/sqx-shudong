package com.sqx.modules.soulmate.confession.controller;

import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.confession.dto.ConfessionAuditRequest;
import com.sqx.modules.soulmate.confession.service.SoulmateConfessionService;
import com.sqx.modules.soulmate.confession.vo.ConfessionAdminVO;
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
 * Soulmate 管理端表白墙审核
 */
@RestController
@RequestMapping("/admin/confessions")
@Api(value = "Soulmate管理端表白墙", tags = {"Soulmate管理端表白墙"})
public class SoulmateAdminConfessionController {

    @Autowired
    private SoulmateConfessionService confessionService;

    @GetMapping
    @ApiOperation("管理端表白列表（多维筛选）")
    public SoulmateResult<PageVo<ConfessionAdminVO>> listAdminConfessions(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) String confessionNo,
            @RequestParam(required = false) String toStaffNo,
            @RequestParam(required = false) String fromName,
            @RequestParam(required = false) String status) {
        return SoulmateResult.ok(confessionService.listAdminConfessions(
                page, limit, confessionNo, toStaffNo, fromName, status));
    }

    @PostMapping("/{id}/audit")
    @ApiOperation("表白审核（approve/reject）")
    public SoulmateResult<ConfessionAdminVO> auditConfession(
            @PathVariable("id") String confessionNo,
            @RequestBody ConfessionAuditRequest request) {
        return SoulmateResult.ok(confessionService.auditConfession(confessionNo, request));
    }

    @PostMapping("/{id}/refund")
    @ApiOperation("表白退款（退回用户金币并扣回店员收益）")
    public SoulmateResult<ConfessionAdminVO> refundConfession(@PathVariable("id") String confessionNo) {
        return SoulmateResult.ok(confessionService.refundConfession(confessionNo));
    }
}
