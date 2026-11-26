package com.sqx.modules.soulmate.stafflevel.controller;

import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.stafflevel.dto.SaveStaffLevelRequest;
import com.sqx.modules.soulmate.stafflevel.service.SoulmateStaffLevelService;
import com.sqx.modules.soulmate.stafflevel.vo.StaffLevelVO;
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

import java.util.List;

@RestController
@RequestMapping("/admin/staff-levels")
@Api(value = "Soulmate管理端店员等级", tags = {"Soulmate管理端店员等级"})
public class SoulmateAdminStaffLevelController {

    @Autowired
    private SoulmateStaffLevelService staffLevelService;

    @GetMapping
    @ApiOperation("店员等级分页")
    public SoulmateResult<PageVo<StaffLevelVO>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String status) {
        return SoulmateResult.ok(staffLevelService.listAdmin(page, limit, name, status));
    }

    @GetMapping("/options")
    @ApiOperation("启用中的店员等级选项")
    public SoulmateResult<List<StaffLevelVO>> options() {
        return SoulmateResult.ok(staffLevelService.listActiveOptions());
    }

    @PostMapping
    @ApiOperation("新增店员等级")
    public SoulmateResult<StaffLevelVO> create(@RequestBody SaveStaffLevelRequest request) {
        return SoulmateResult.ok(staffLevelService.create(request));
    }

    @PostMapping("/{id}")
    @ApiOperation("更新店员等级")
    public SoulmateResult<StaffLevelVO> update(
            @PathVariable("id") Long id,
            @RequestBody SaveStaffLevelRequest request) {
        return SoulmateResult.ok(staffLevelService.update(id, request));
    }

    @PostMapping("/{id}/delete")
    @ApiOperation("删除店员等级")
    public SoulmateResult<Void> delete(@PathVariable("id") Long id) {
        staffLevelService.delete(id);
        return SoulmateResult.ok();
    }
}
