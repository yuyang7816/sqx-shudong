package com.sqx.modules.soulmate.review.service;

import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.review.dto.CreateReviewRequest;
import com.sqx.modules.soulmate.review.dto.ReplyReviewRequest;
import com.sqx.modules.soulmate.review.vo.ReviewAdminVO;
import com.sqx.modules.soulmate.review.vo.ReviewSummaryVO;
import com.sqx.modules.soulmate.review.vo.ReviewVO;

/**
 * Soulmate 订单评价
 */
public interface SoulmateReviewService {

    ReviewVO submitReview(Long userId, CreateReviewRequest request);

    PageVo<ReviewVO> listReviews(Long userId, String role, int page, int limit, String filter);

    ReviewSummaryVO getSummary(Long userId, String role);

    /** 店员主页公开评价列表（按 staffNo） */
    PageVo<ReviewVO> listPublicStaffReviews(String staffNo, int page, int limit, String filter);

    /** 店员主页公开评价摘要（按 staffNo） */
    ReviewSummaryVO getPublicStaffSummary(String staffNo);

    ReviewVO replyReview(Long staffUserId, String reviewId, ReplyReviewRequest request);

    PageVo<ReviewAdminVO> listAdminReviews(int page, int limit, String orderNo, String userName,
                                          String phone, String content, String staffNo, String staffName,
                                          String filter);
}
