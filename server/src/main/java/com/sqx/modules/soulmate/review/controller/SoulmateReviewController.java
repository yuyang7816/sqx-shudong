package com.sqx.modules.soulmate.review.controller;

import com.sqx.modules.app.annotation.Login;
import com.sqx.modules.app.annotation.LoginUser;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.review.dto.CreateReviewRequest;
import com.sqx.modules.soulmate.review.dto.ReplyReviewRequest;
import com.sqx.modules.soulmate.review.service.SoulmateReviewService;
import com.sqx.modules.soulmate.review.vo.ReviewSummaryVO;
import com.sqx.modules.soulmate.review.vo.ReviewVO;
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
 * Soulmate 订单评价 REST（门面适配 takingComment）
 */
@RestController
@RequestMapping("/reviews")
@Api(value = "Soulmate评价", tags = {"Soulmate评价"})
public class SoulmateReviewController {

    @Autowired
    private SoulmateReviewService reviewService;

    @PostMapping
    @Login
    @ApiOperation("提交订单评价")
    public SoulmateResult<ReviewVO> submit(
            @LoginUser UserEntity user,
            @RequestBody CreateReviewRequest request) {
        return SoulmateResult.ok(reviewService.submitReview(user.getUserId(), request));
    }

    @GetMapping
    @Login
    @ApiOperation("评价列表（role=user 我发出的；role=shop 我收到的）")
    public SoulmateResult<PageVo<ReviewVO>> list(
            @LoginUser UserEntity user,
            @RequestParam(defaultValue = "user") String role,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(defaultValue = "all") String filter) {
        return SoulmateResult.ok(reviewService.listReviews(user.getUserId(), role, page, limit, filter));
    }

    @GetMapping("/summary")
    @Login
    @ApiOperation("评价摘要（avgScore/totalCount/tagStats）")
    public SoulmateResult<ReviewSummaryVO> summary(
            @LoginUser UserEntity user,
            @RequestParam(defaultValue = "user") String role) {
        return SoulmateResult.ok(reviewService.getSummary(user.getUserId(), role));
    }

    @PostMapping("/{reviewId}/reply")
    @Login
    @ApiOperation("店员回复评价")
    public SoulmateResult<ReviewVO> reply(
            @LoginUser UserEntity user,
            @PathVariable("reviewId") String reviewId,
            @RequestBody ReplyReviewRequest request) {
        return SoulmateResult.ok(reviewService.replyReview(user.getUserId(), reviewId, request));
    }
}
