package com.sqx.modules.soulmate.staffapplication.controller;

import com.sqx.modules.app.annotation.Login;
import com.sqx.modules.app.annotation.LoginUser;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.staffapplication.dto.CreateStaffApplicationRequest;
import com.sqx.modules.soulmate.staffapplication.service.SoulmateStaffApplicationService;
import com.sqx.modules.soulmate.staffapplication.vo.StaffApplicationVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Soulmate 成为店员申请
 */
@RestController
@RequestMapping("/staff-applications")
@Api(value = "Soulmate店员申请", tags = {"Soulmate店员申请"})
public class SoulmateStaffApplicationController {

    @Autowired
    private SoulmateStaffApplicationService applicationService;

    @PostMapping
    @Login
    @ApiOperation("提交成为店员申请")
    public SoulmateResult<StaffApplicationVO> submit(
            @LoginUser UserEntity user,
            @RequestBody CreateStaffApplicationRequest request) {
        return SoulmateResult.ok(applicationService.submit(user.getUserId(), request));
    }

    @GetMapping("/current")
    @Login
    @ApiOperation("当前用户最新店员申请")
    public SoulmateResult<StaffApplicationVO> current(@LoginUser UserEntity user) {
        return SoulmateResult.ok(applicationService.getCurrent(user.getUserId()));
    }
}
