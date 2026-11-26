package com.sqx.modules.soulmate.feedback.controller;

import com.sqx.modules.soulmate.application.dto.ApplicationAuditRequest;
import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.feedback.service.SoulmateFeedbackService;
import com.sqx.modules.soulmate.feedback.vo.FeedbackAdminVO;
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
 * Soulmate 管理端反馈审核
 */
@RestController
@RequestMapping("/admin/feedbacks")
@Api(value = "Soulmate管理端反馈", tags = {"Soulmate管理端反馈"})
public class SoulmateAdminFeedbackController {

    @Autowired
    private SoulmateFeedbackService feedbackService;

    @GetMapping
    @ApiOperation("反馈列表（支持 type=account_cancel 筛选注销申请）")
    public SoulmateResult<PageVo<FeedbackAdminVO>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) String feedbackNo,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String fromScene,
            @RequestParam(required = false) String status) {
        return SoulmateResult.ok(feedbackService.listAdminFeedbacks(page, limit, feedbackNo, type, fromScene, status));
    }

    @PostMapping("/{id}/audit")
    @ApiOperation("反馈审核")
    public SoulmateResult<FeedbackAdminVO> audit(
            @PathVariable("id") String feedbackNo,
            @RequestBody ApplicationAuditRequest request) {
        return SoulmateResult.ok(feedbackService.audit(feedbackNo, request));
    }
}
