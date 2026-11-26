package com.sqx.modules.soulmate.feedback.service;

import com.sqx.modules.soulmate.application.dto.ApplicationAuditRequest;
import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.feedback.dto.CreateFeedbackRequest;
import com.sqx.modules.soulmate.feedback.vo.FeedbackAdminVO;
import com.sqx.modules.soulmate.feedback.vo.FeedbackVO;

public interface SoulmateFeedbackService {

    FeedbackVO submit(Long userId, CreateFeedbackRequest request);

    FeedbackVO getLatest(Long userId, String fromScene);

    PageVo<FeedbackAdminVO> listAdminFeedbacks(int page, int limit, String feedbackNo,
                                               String type, String fromScene, String status);

    FeedbackAdminVO audit(String feedbackNo, ApplicationAuditRequest request);
}
