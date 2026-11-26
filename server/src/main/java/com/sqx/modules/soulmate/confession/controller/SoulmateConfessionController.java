package com.sqx.modules.soulmate.confession.controller;

import com.sqx.modules.app.annotation.Login;
import com.sqx.modules.app.annotation.LoginUser;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.confession.dto.CreateConfessionRequest;
import com.sqx.modules.soulmate.confession.service.SoulmateConfessionGiftService;
import com.sqx.modules.soulmate.confession.service.SoulmateConfessionService;
import com.sqx.modules.soulmate.confession.vo.ConfessionCardVO;
import com.sqx.modules.soulmate.confession.vo.ConfessionCreateResultVO;
import com.sqx.modules.soulmate.staff.vo.StaffGiftVO;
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

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * Soulmate 表白墙门面
 */
@RestController
@RequestMapping("/confessions")
@Api(value = "Soulmate表白墙", tags = {"Soulmate表白墙"})
public class SoulmateConfessionController {

    @Autowired
    private SoulmateConfessionService confessionService;
    @Autowired
    private SoulmateConfessionGiftService confessionGiftService;

    @GetMapping
    @ApiOperation("表白墙列表（已上墙，分页）")
    public SoulmateResult<PageVo<ConfessionCardVO>> listConfessions(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) String toStaffNo,
            @RequestParam(required = false) String giftName) {
        return SoulmateResult.ok(confessionService.listApprovedConfessions(page, limit, toStaffNo, giftName));
    }

    @GetMapping("/mine")
    @Login
    @ApiOperation("我发出的表白")
    public SoulmateResult<PageVo<ConfessionCardVO>> listMine(
            @LoginUser UserEntity user,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer limit) {
        return SoulmateResult.ok(confessionService.listMine(user.getUserId(), page, limit));
    }

    @PostMapping
    @Login
    @ApiOperation("发布表白（支付成功即上墙，无需审核）")
    public SoulmateResult<ConfessionCreateResultVO> createConfession(
            @LoginUser UserEntity user,
            @RequestBody CreateConfessionRequest request,
            HttpServletRequest httpRequest) {
        return SoulmateResult.ok(confessionService.createConfession(user.getUserId(), request, httpRequest));
    }

    @PostMapping("/{confessionNo}/abandon")
    @Login
    @ApiOperation("取消待支付表白草稿（取消微信/支付宝时调用）")
    public SoulmateResult<Void> abandonConfession(
            @LoginUser UserEntity user,
            @PathVariable("confessionNo") String confessionNo) {
        confessionService.abandonCashConfession(user.getUserId(), confessionNo);
        return SoulmateResult.ok();
    }

    @GetMapping("/gifts")
    @ApiOperation("表白礼物列表（与打赏管理礼物管理同源）")
    public SoulmateResult<List<StaffGiftVO>> listConfessionGifts() {
        return SoulmateResult.ok(confessionGiftService.listConfessionGifts());
    }
}
