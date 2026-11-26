package com.sqx.modules.soulmate.review.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.modules.app.entity.Risk;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.service.RiskService;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.soulmate.auth.dao.SoulmateStaffProfileDao;
import com.sqx.modules.soulmate.auth.entity.SoulmateStaffProfileEntity;
import com.sqx.modules.soulmate.common.exception.SoulmateBizException;
import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.order.dao.SoulmateOrderDao;
import com.sqx.modules.soulmate.order.entity.SoulmateOrderEntity;
import com.sqx.modules.soulmate.review.dao.ReviewQueryParam;
import com.sqx.modules.soulmate.review.dao.SoulmateReviewDao;
import com.sqx.modules.soulmate.review.dto.CreateReviewRequest;
import com.sqx.modules.soulmate.review.dto.ReplyReviewRequest;
import com.sqx.modules.soulmate.review.dto.ReviewQueryRow;
import com.sqx.modules.soulmate.review.dto.ReviewSummaryRow;
import com.sqx.modules.soulmate.review.service.SoulmateReviewService;
import com.sqx.modules.soulmate.review.util.ReviewLevelUtil;
import com.sqx.modules.soulmate.review.vo.ReviewAdminVO;
import com.sqx.modules.soulmate.review.vo.ReviewSummaryVO;
import com.sqx.modules.soulmate.review.vo.ReviewVO;
import com.sqx.modules.soulmate.message.service.SoulmateNotifyPublisher;
import com.sqx.modules.taking.dao.OrderTakingCommentDao;
import com.sqx.modules.taking.entity.TakingCommnt;
import com.sqx.modules.utils.SenInfoCheckUtil;
import org.apache.commons.lang.StringUtils;
import org.apache.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Soulmate 评价服务（门面适配 AppOrderTakingCommentController / taking_commnt）
 */
@Service
public class SoulmateReviewServiceImpl implements SoulmateReviewService {

    private static final String STATUS_COMPLETED = "completed";
    private static final String STAFF_STATUS_ACTIVE = "active";
    private static final String ROLE_USER = "user";
    private static final String ROLE_SHOP = "shop";

    @Autowired
    private SoulmateReviewDao reviewDao;
    @Autowired
    private OrderTakingCommentDao commentDao;
    @Autowired
    private SoulmateOrderDao orderDao;
    @Autowired
    private SoulmateStaffProfileDao staffProfileDao;
    @Autowired
    private UserService userService;
    @Autowired
    private RiskService riskService;
    @Autowired
    private SoulmateNotifyPublisher notifyPublisher;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ReviewVO submitReview(Long userId, CreateReviewRequest request) {
        validateSubmitRequest(request);

        String orderNo = request.getOrderId().trim();
        SoulmateOrderEntity order = findOrderByNo(orderNo);
        if (order == null || !userId.equals(order.getUserId())) {
            throw new SoulmateBizException(HttpStatus.SC_NOT_FOUND, "订单不存在");
        }
        if (!STATUS_COMPLETED.equals(order.getStatus())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "仅已完成订单可评价");
        }
        if (order.getEvaluated() != null && order.getEvaluated() == 1) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "该订单已评价，请勿重复提交");
        }

        int existing = commentDao.selectCount(new QueryWrapper<TakingCommnt>()
                .eq("order_no", orderNo)
                .eq("user_id", userId));
        if (existing > 0) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "该订单已评价，请勿重复提交");
        }

        String content = request.getContent().trim();
        if (!SenInfoCheckUtil.contentFilter(content)) {
            Risk risk = new Risk();
            risk.setUserId(userId);
            risk.setContent("系统检测触发关键词：" + content);
            risk.setRiskType(4);
            risk.setCreateTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
            riskService.save(risk);
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "内容不符合要求，请检查后重新提交");
        }

        String now = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        TakingCommnt comment = new TakingCommnt();
        comment.setUserId(userId);
        comment.setContent(content);
        comment.setScore(request.getScore());
        comment.setCreateTime(now);
        comment.setOrderNo(orderNo);
        comment.setStaffNo(StringUtils.defaultString(order.getStaffNo()));
        comment.setOrdersId(order.getId());
        comment.setImagesJson(serializeImages(request.getImages()));
        commentDao.insert(comment);

        SoulmateOrderEntity update = new SoulmateOrderEntity();
        update.setId(order.getId());
        update.setEvaluated(1);
        update.setUpdatedAt(new Date());
        orderDao.updateById(update);

        publishEvalNotifies(userId, order, comment);

        return toReviewVo(comment, order, resolveUserName(userId, null));
    }

    private void publishEvalNotifies(Long senderUserId, SoulmateOrderEntity order, TakingCommnt comment) {
        if (comment == null || comment.getId() == null) {
            return;
        }
        String commentId = String.valueOf(comment.getId());
        int score = comment.getScore() != null ? comment.getScore() : 0;
        String userName = resolveUserName(senderUserId, null);
        notifyPublisher.publishEval(
                senderUserId,
                ROLE_USER,
                "EVAL-U-" + commentId,
                "评价通知",
                "您的" + score + "星评价已提交",
                "/pages/evaluation/center",
                commentId
        );
        SoulmateStaffProfileEntity staff = null;
        if (StringUtils.isNotBlank(order.getStaffNo())) {
            staff = staffProfileDao.selectOne(new QueryWrapper<SoulmateStaffProfileEntity>()
                    .eq("staff_no", order.getStaffNo())
                    .eq("status", STAFF_STATUS_ACTIVE)
                    .last("LIMIT 1"));
        }
        if (staff != null && staff.getUserId() != null && !staff.getUserId().equals(senderUserId)) {
            notifyPublisher.publishEval(
                    staff.getUserId(),
                    ROLE_USER,
                    "EVAL-R-" + commentId,
                    "评价通知",
                    "用户\"" + userName + "\"给您" + score + "星评价",
                    "/pages/evaluation/center?role=shop",
                    commentId
            );
        }
    }

    @Override
    public PageVo<ReviewVO> listReviews(Long userId, String role, int page, int limit, String filter) {
        ReviewQueryParam query = buildRoleQuery(userId, role, filter);
        IPage<ReviewQueryRow> pageResult = reviewDao.selectReviewPage(new Page<>(page, limit), query);
        List<ReviewVO> list = new ArrayList<>();
        for (ReviewQueryRow row : pageResult.getRecords()) {
            list.add(toReviewVo(row));
        }
        PageVo<ReviewVO> vo = new PageVo<>();
        vo.setPage(page);
        vo.setLimit(limit);
        vo.setTotal(pageResult.getTotal());
        vo.setList(list);
        return vo;
    }

    @Override
    public ReviewSummaryVO getSummary(Long userId, String role) {
        ReviewQueryParam query = buildRoleQuery(userId, role, "all");
        ReviewSummaryRow row = reviewDao.selectSummary(query);
        return toSummaryVo(row);
    }

    @Override
    public PageVo<ReviewVO> listPublicStaffReviews(String staffNo, int page, int limit, String filter) {
        ReviewQueryParam query = buildPublicStaffQuery(staffNo, filter);
        IPage<ReviewQueryRow> pageResult = reviewDao.selectReviewPage(new Page<>(page, limit), query);
        List<ReviewVO> list = new ArrayList<>();
        for (ReviewQueryRow row : pageResult.getRecords()) {
            list.add(toReviewVo(row));
        }
        PageVo<ReviewVO> vo = new PageVo<>();
        vo.setPage(page);
        vo.setLimit(limit);
        vo.setTotal(pageResult.getTotal());
        vo.setList(list);
        return vo;
    }

    @Override
    public ReviewSummaryVO getPublicStaffSummary(String staffNo) {
        ReviewQueryParam query = buildPublicStaffQuery(staffNo, "all");
        ReviewSummaryRow row = reviewDao.selectSummary(query);
        return toSummaryVo(row);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ReviewVO replyReview(Long staffUserId, String reviewId, ReplyReviewRequest request) {
        SoulmateStaffProfileEntity profile = requireStaffProfile(staffUserId);
        if (request == null || StringUtils.isBlank(request.getReply())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "回复内容不能为空");
        }
        String reply = request.getReply().trim();
        if (reply.length() > 80) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "回复内容不能超过 80 字");
        }
        if (!SenInfoCheckUtil.contentFilter(reply)) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "回复内容不符合要求，请检查后重新提交");
        }

        TakingCommnt comment = requireComment(reviewId);
        if (StringUtils.isBlank(comment.getStaffNo()) || !profile.getStaffNo().equals(comment.getStaffNo())) {
            throw new SoulmateBizException(HttpStatus.SC_FORBIDDEN, "无权回复该评价");
        }

        TakingCommnt update = new TakingCommnt();
        update.setId(comment.getId());
        update.setMerchantReply(reply);
        commentDao.updateById(update);
        comment.setMerchantReply(reply);

        SoulmateOrderEntity order = findOrderByNo(comment.getOrderNo());
        UserEntity reviewer = userService.selectUserById(comment.getUserId());
        return toReviewVo(comment, order, resolveUserName(comment.getUserId(), reviewer));
    }

    @Override
    public PageVo<ReviewAdminVO> listAdminReviews(int page, int limit, String orderNo, String userName,
                                                  String phone, String content, String staffNo, String staffName,
                                                  String filter) {
        ReviewQueryParam query = new ReviewQueryParam();
        query.setOrderNo(StringUtils.trimToNull(orderNo));
        query.setUserName(StringUtils.trimToNull(userName));
        query.setPhone(StringUtils.trimToNull(phone));
        query.setContent(StringUtils.trimToNull(content));
        query.setStaffNo(StringUtils.trimToNull(staffNo));
        query.setStaffName(StringUtils.trimToNull(staffName));
        query.setFilter(normalizeFilter(filter));

        IPage<ReviewQueryRow> pageResult = reviewDao.selectReviewPage(new Page<>(page, limit), query);
        List<ReviewAdminVO> list = new ArrayList<>();
        for (ReviewQueryRow row : pageResult.getRecords()) {
            list.add(toAdminVo(row));
        }
        PageVo<ReviewAdminVO> vo = new PageVo<>();
        vo.setPage(page);
        vo.setLimit(limit);
        vo.setTotal(pageResult.getTotal());
        vo.setList(list);
        return vo;
    }

    private ReviewQueryParam buildRoleQuery(Long userId, String role, String filter) {
        String normalizedRole = StringUtils.defaultIfBlank(role, ROLE_USER).trim().toLowerCase();
        ReviewQueryParam query = new ReviewQueryParam();
        query.setFilter(normalizeFilter(filter));
        if (ROLE_SHOP.equals(normalizedRole)) {
            SoulmateStaffProfileEntity profile = requireStaffProfile(userId);
            query.setRole(ROLE_SHOP);
            query.setStaffNo(profile.getStaffNo());
        } else {
            query.setRole(ROLE_USER);
            query.setUserId(userId);
        }
        return query;
    }

    /** 公开店员评价：不绑定登录角色，仅按 staff_no 过滤 */
    private ReviewQueryParam buildPublicStaffQuery(String staffNo, String filter) {
        if (StringUtils.isBlank(staffNo)) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "店员编号不能为空");
        }
        String trimmed = staffNo.trim();
        SoulmateStaffProfileEntity profile = staffProfileDao.selectOne(new QueryWrapper<SoulmateStaffProfileEntity>()
                .eq("staff_no", trimmed)
                .eq("status", STAFF_STATUS_ACTIVE)
                .last("LIMIT 1"));
        if (profile == null) {
            throw new SoulmateBizException(HttpStatus.SC_NOT_FOUND, "店员不存在");
        }
        ReviewQueryParam query = new ReviewQueryParam();
        query.setStaffNo(trimmed);
        query.setFilter(normalizeFilter(filter));
        return query;
    }

    private ReviewSummaryVO toSummaryVo(ReviewSummaryRow row) {
        ReviewSummaryVO vo = new ReviewSummaryVO();
        long total = row != null && row.getTotal() != null ? row.getTotal() : 0L;
        double avg = row != null && row.getAvgScore() != null ? row.getAvgScore() : 0D;
        long goodCount = row != null && row.getGoodCount() != null ? row.getGoodCount() : 0L;
        long mediumCount = row != null && row.getMediumCount() != null ? row.getMediumCount() : 0L;

        String scoreText = total > 0
                ? BigDecimal.valueOf(avg).setScale(1, RoundingMode.HALF_UP).toPlainString()
                : "5.0";
        int scoreRounded = total > 0
                ? (int) Math.round(avg)
                : 5;

        vo.setScore(scoreText);
        vo.setScoreRounded(scoreRounded);
        vo.setTotal(total);
        vo.setGoodCount(goodCount);
        vo.setMediumCount(mediumCount);

        Map<String, Long> tagStats = new HashMap<>();
        tagStats.put("good", goodCount);
        tagStats.put("medium", mediumCount);
        vo.setTagStats(tagStats);
        return vo;
    }

    private ReviewVO toReviewVo(ReviewQueryRow row) {
        ReviewVO vo = new ReviewVO();
        vo.setId(String.valueOf(row.getId()));
        vo.setUserName(StringUtils.defaultIfBlank(row.getUserName(), "神秘用户"));
        vo.setAvatar(row.getAvatar());
        vo.setTime(formatDisplayTime(row.getCreateTime()));
        vo.setRating(row.getScore());
        vo.setContent(row.getContent());
        vo.setOrderInfo(buildOrderInfo(row.getServiceLabel(), row.getDuration()));
        vo.setOrderId(row.getOrderNo());
        vo.setLevel(ReviewLevelUtil.resolveLevel(row.getScore()));
        vo.setMerchantReply(StringUtils.defaultString(row.getMerchantReply()));
        vo.setImages(parseImages(row.getImagesJson()));
        return vo;
    }

    private ReviewVO toReviewVo(TakingCommnt comment, SoulmateOrderEntity order, String userName) {
        ReviewVO vo = new ReviewVO();
        vo.setId(String.valueOf(comment.getId()));
        vo.setUserName(userName);
        UserEntity reviewer = comment.getUserId() != null ? userService.selectUserById(comment.getUserId()) : null;
        if (reviewer != null && StringUtils.isNotBlank(reviewer.getAvatar())) {
            vo.setAvatar(reviewer.getAvatar());
        }
        vo.setTime(formatDisplayTime(comment.getCreateTime()));
        vo.setRating(comment.getScore());
        vo.setContent(comment.getContent());
        if (order != null) {
            vo.setOrderInfo(buildOrderInfo(order.getServiceLabel(), order.getDuration()));
            vo.setOrderId(order.getOrderNo());
        } else {
            vo.setOrderInfo("");
            vo.setOrderId(comment.getOrderNo());
        }
        vo.setLevel(ReviewLevelUtil.resolveLevel(comment.getScore()));
        vo.setMerchantReply(StringUtils.defaultString(comment.getMerchantReply()));
        vo.setImages(parseImages(comment.getImagesJson()));
        return vo;
    }

    private ReviewAdminVO toAdminVo(ReviewQueryRow row) {
        ReviewAdminVO vo = new ReviewAdminVO();
        vo.setReviewId(String.valueOf(row.getId()));
        vo.setOrderNo(row.getOrderNo());
        vo.setUserId(row.getUserId() != null ? String.valueOf(row.getUserId()) : "");
        vo.setUserName(StringUtils.defaultIfBlank(row.getUserName(), "神秘用户"));
        UserEntity user = row.getUserId() != null ? userService.selectUserById(row.getUserId()) : null;
        vo.setUserPhone(user != null ? StringUtils.defaultString(user.getPhone()) : "");
        vo.setStaffNo(row.getStaffNo());
        vo.setStaffName(StringUtils.defaultIfBlank(row.getStaffName(), row.getStaffNo()));
        vo.setScore(row.getScore());
        vo.setLevel(ReviewLevelUtil.resolveLevel(row.getScore()));
        vo.setContent(row.getContent());
        vo.setMerchantReply(StringUtils.defaultString(row.getMerchantReply()));
        vo.setImages(parseImages(row.getImagesJson()));
        vo.setCreatedAt(formatDisplayTime(row.getCreateTime()));
        return vo;
    }

    private TakingCommnt requireComment(String reviewId) {
        if (StringUtils.isBlank(reviewId)) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "评价 ID 不能为空");
        }
        Long id;
        try {
            id = Long.parseLong(reviewId.trim());
        } catch (NumberFormatException ex) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "评价 ID 格式不正确");
        }
        TakingCommnt comment = commentDao.selectById(id);
        if (comment == null || StringUtils.isBlank(comment.getOrderNo())) {
            throw new SoulmateBizException(HttpStatus.SC_NOT_FOUND, "评价不存在");
        }
        return comment;
    }

    private SoulmateStaffProfileEntity requireStaffProfile(Long staffUserId) {
        SoulmateStaffProfileEntity profile = staffProfileDao.selectOne(new QueryWrapper<SoulmateStaffProfileEntity>()
                .eq("user_id", staffUserId)
                .eq("status", STAFF_STATUS_ACTIVE)
                .last("LIMIT 1"));
        if (profile == null) {
            throw new SoulmateBizException(HttpStatus.SC_FORBIDDEN, "当前账号无店员接单权限");
        }
        return profile;
    }

    private SoulmateOrderEntity findOrderByNo(String orderNo) {
        if (StringUtils.isBlank(orderNo)) {
            return null;
        }
        return orderDao.selectOne(new QueryWrapper<SoulmateOrderEntity>()
                .eq("order_no", orderNo.trim())
                .last("LIMIT 1"));
    }

    private void validateSubmitRequest(CreateReviewRequest request) {
        if (request == null) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "请求体不能为空");
        }
        if (StringUtils.isBlank(request.getOrderId())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "订单编号不能为空");
        }
        if (request.getScore() == null || request.getScore() < 1 || request.getScore() > 5) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "请选择 1-5 星评分");
        }
        if (StringUtils.isBlank(request.getContent())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "请填写评价内容");
        }
        if (request.getContent().trim().length() > 200) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "评价内容不能超过 200 字");
        }
    }

    private String normalizeFilter(String filter) {
        if (StringUtils.isBlank(filter) || "all".equalsIgnoreCase(filter.trim())) {
            return "all";
        }
        String value = filter.trim().toLowerCase();
        if ("good".equals(value) || "medium".equals(value)) {
            return value;
        }
        return "all";
    }

    private String buildOrderInfo(String serviceLabel, String duration) {
        String service = StringUtils.defaultString(serviceLabel);
        if (StringUtils.isBlank(duration)) {
            return service;
        }
        if (StringUtils.isBlank(service)) {
            return duration;
        }
        return service + " " + duration;
    }

    private String resolveUserName(Long userId, UserEntity user) {
        UserEntity entity = user != null ? user : userService.selectUserById(userId);
        if (entity == null || StringUtils.isBlank(entity.getUserName())) {
            return "神秘用户";
        }
        return entity.getUserName();
    }

    private String formatDisplayTime(String createTime) {
        if (StringUtils.isBlank(createTime)) {
            return "";
        }
        String value = createTime.trim();
        if (value.length() >= 16) {
            return value.substring(0, 16);
        }
        return value;
    }

    private String serializeImages(List<String> images) {
        if (images == null || images.isEmpty()) {
            return "[]";
        }
        return JSON.toJSONString(images);
    }

    private List<String> parseImages(String json) {
        if (StringUtils.isBlank(json)) {
            return Collections.emptyList();
        }
        try {
            return JSON.parseArray(json, String.class);
        } catch (Exception ex) {
            return Collections.emptyList();
        }
    }
}
