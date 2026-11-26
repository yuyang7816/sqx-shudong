package com.sqx.modules.soulmate.review.controller;

import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.review.service.SoulmateReviewService;
import com.sqx.modules.soulmate.review.vo.ReviewAdminVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Soulmate 管理端评价中心
 */
@RestController
@RequestMapping("/admin/reviews")
@Api(value = "Soulmate管理端评价", tags = {"Soulmate管理端评价"})
public class SoulmateAdminReviewController {

    @Autowired
    private SoulmateReviewService reviewService;

    @GetMapping
    @ApiOperation("评价列表（多维筛选）")
    public SoulmateResult<PageVo<ReviewAdminVO>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String content,
            @RequestParam(required = false) String staffNo,
            @RequestParam(required = false) String staffName,
            @RequestParam(required = false) String filter) {
        return SoulmateResult.ok(reviewService.listAdminReviews(page, limit, orderNo, userName, phone,
                content, staffNo, staffName, filter));
    }
}
