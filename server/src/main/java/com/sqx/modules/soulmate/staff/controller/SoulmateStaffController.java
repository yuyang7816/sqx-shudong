package com.sqx.modules.soulmate.staff.controller;

import com.sqx.modules.app.annotation.Login;
import com.sqx.modules.app.annotation.LoginUser;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.utils.JwtUtils;
import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.review.service.SoulmateReviewService;
import com.sqx.modules.soulmate.review.vo.ReviewSummaryVO;
import com.sqx.modules.soulmate.review.vo.ReviewVO;
import com.sqx.modules.soulmate.staff.dto.StaffQueryParam;
import com.sqx.modules.soulmate.staff.service.SoulmateStaffService;
import com.sqx.modules.soulmate.staff.vo.StaffAccessVO;
import com.sqx.modules.soulmate.staff.vo.StaffDetailVO;
import com.sqx.modules.soulmate.staff.vo.StaffListVO;
import com.sqx.modules.soulmate.staff.vo.StaffRankItemVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * Soulmate 店员浏览门面
 */
@RestController
@Api(value = "Soulmate店员", tags = {"Soulmate店员"})
public class SoulmateStaffController {

    @Autowired
    private SoulmateStaffService staffService;
    @Autowired
    private SoulmateReviewService reviewService;
    @Autowired
    private JwtUtils jwtUtils;

    @GetMapping("/staffs")
    @ApiOperation("店员列表（多维筛选）")
    public SoulmateResult<PageVo<StaffListVO>> listStaff(
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String zodiac,
            @RequestParam(required = false) String region,
            @RequestParam(required = false) String service,
            @RequestParam(required = false) Boolean onlineOnly,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer limit,
            HttpServletRequest request) {
        StaffQueryParam param = new StaffQueryParam();
        param.setGender(gender);
        param.setZodiac(zodiac);
        param.setRegion(region);
        param.setService(service);
        param.setOnlineOnly(onlineOnly);
        param.setKeyword(keyword);
        param.setPage(page);
        param.setLimit(limit);
        return SoulmateResult.ok(staffService.listStaff(param, resolveOptionalUserId(request)));
    }

    @GetMapping("/staffs/rank")
    @ApiOperation("店员排行榜 podium")
    public SoulmateResult<List<StaffRankItemVO>> rankStaff(
            @RequestParam(defaultValue = "female") String rankType) {
        return SoulmateResult.ok(staffService.rankStaff(rankType));
    }

    @GetMapping("/staffs/{staffId}")
    @ApiOperation("店员详情")
    public SoulmateResult<StaffDetailVO> staffDetail(
            @PathVariable String staffId,
            HttpServletRequest request) {
        return SoulmateResult.ok(staffService.getStaffDetail(staffId, resolveOptionalUserId(request)));
    }

    @GetMapping("/staffs/{staffId}/reviews")
    @ApiOperation("店员主页公开评价列表")
    public SoulmateResult<PageVo<ReviewVO>> staffReviews(
            @PathVariable String staffId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(defaultValue = "all") String filter) {
        return SoulmateResult.ok(reviewService.listPublicStaffReviews(staffId, page, limit, filter));
    }

    @GetMapping("/staffs/{staffId}/reviews/summary")
    @ApiOperation("店员主页公开评价摘要")
    public SoulmateResult<ReviewSummaryVO> staffReviewSummary(@PathVariable String staffId) {
        return SoulmateResult.ok(reviewService.getPublicStaffSummary(staffId));
    }

    @GetMapping("/staff/access")
    @Login
    @ApiOperation("当前用户店员权限")
    public SoulmateResult<StaffAccessVO> staffAccess(@LoginUser UserEntity user) {
        return SoulmateResult.ok(staffService.getStaffAccess(user.getUserId()));
    }

    private Long resolveOptionalUserId(HttpServletRequest request) {
        String token = request.getHeader(jwtUtils.getHeader());
        if (StringUtils.isBlank(token)) {
            token = request.getParameter(jwtUtils.getHeader());
        }
        if (StringUtils.isBlank(token)) {
            return null;
        }
        try {
            return Long.parseLong(jwtUtils.getClaimByToken(token).getSubject());
        } catch (Exception ex) {
            return null;
        }
    }
}
