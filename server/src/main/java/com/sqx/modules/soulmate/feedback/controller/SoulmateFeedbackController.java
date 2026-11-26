package com.sqx.modules.soulmate.feedback.controller;

import com.sqx.modules.app.annotation.Login;
import com.sqx.modules.app.annotation.LoginUser;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.feedback.dto.CreateFeedbackRequest;
import com.sqx.modules.soulmate.feedback.service.SoulmateFeedbackService;
import com.sqx.modules.soulmate.feedback.vo.FeedbackVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Soulmate 投诉建议 / 注销申请
 */
@RestController
@RequestMapping("/feedbacks")
@Api(value = "Soulmate反馈", tags = {"Soulmate反馈"})
public class SoulmateFeedbackController {

    @Autowired
    private SoulmateFeedbackService feedbackService;

    @PostMapping
    @Login
    @ApiOperation("提交投诉建议或注销申请")
    public SoulmateResult<FeedbackVO> submit(
            @LoginUser UserEntity user,
            @RequestBody CreateFeedbackRequest request) {
        return SoulmateResult.ok(feedbackService.submit(user.getUserId(), request));
    }

    @GetMapping("/latest")
    @Login
    @ApiOperation("当前用户最新反馈（可按来源场景筛选）")
    public SoulmateResult<FeedbackVO> latest(
            @LoginUser UserEntity user,
            @RequestParam(required = false) String from) {
        return SoulmateResult.ok(feedbackService.getLatest(user.getUserId(), from));
    }
}
