package com.sqx.modules.soulmate.feedback.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.soulmate.application.dto.ApplicationAuditRequest;
import com.sqx.modules.soulmate.common.exception.SoulmateBizException;
import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.feedback.dao.SoulmateFeedbackDao;
import com.sqx.modules.soulmate.feedback.dto.CreateFeedbackRequest;
import com.sqx.modules.soulmate.feedback.entity.SoulmateFeedbackEntity;
import com.sqx.modules.soulmate.feedback.service.SoulmateFeedbackService;
import com.sqx.modules.soulmate.feedback.vo.FeedbackAdminVO;
import com.sqx.modules.soulmate.feedback.vo.FeedbackVO;
import org.apache.commons.lang.StringUtils;
import org.apache.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 投诉建议 / 注销申请
 */
@Service
public class SoulmateFeedbackServiceImpl implements SoulmateFeedbackService {

    private static final String STATUS_PENDING = "pending";
    private static final String STATUS_DONE = "done";
    private static final String TYPE_ACCOUNT_CANCEL = "account_cancel";
    private static final String SCENE_CANCEL_ACCOUNT = "cancel-account";
    private static final AtomicInteger FEEDBACK_SEQ = new AtomicInteger(0);

    private static final Map<String, String> TYPE_LABELS = new HashMap<>();

    static {
        TYPE_LABELS.put("feature", "功能建议");
        TYPE_LABELS.put("staff", "店员投诉");
        TYPE_LABELS.put("payment", "支付问题");
        TYPE_LABELS.put("other", "其他");
        TYPE_LABELS.put("complaint", "投诉");
        TYPE_LABELS.put(TYPE_ACCOUNT_CANCEL, "注销账号");
    }

    @Autowired
    private SoulmateFeedbackDao feedbackDao;
    @Autowired
    private UserService userService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FeedbackVO submit(Long userId, CreateFeedbackRequest request) {
        validateSubmitRequest(request);

        String fromScene = StringUtils.defaultString(request.getFrom()).trim();
        String type = resolveType(request.getType(), fromScene);
        String typeLabel = resolveTypeLabel(type, request.getType());

        Date now = new Date();
        SoulmateFeedbackEntity entity = new SoulmateFeedbackEntity();
        entity.setFeedbackNo(generateFeedbackNo());
        entity.setUserId(userId);
        entity.setType(type);
        entity.setTypeLabel(typeLabel);
        entity.setFromScene(fromScene);
        entity.setDetail(request.getDetail().trim());
        entity.setContact(StringUtils.defaultString(request.getContact()).trim());
        entity.setImagesJson(serializeImages(request.getImages()));
        entity.setStatus(STATUS_PENDING);
        entity.setStatusText(resolvePendingStatusText(type, fromScene));
        entity.setCreatedAt(now);
        feedbackDao.insert(entity);
        return toVo(entity);
    }

    @Override
    public FeedbackVO getLatest(Long userId, String fromScene) {
        QueryWrapper<SoulmateFeedbackEntity> wrapper = new QueryWrapper<SoulmateFeedbackEntity>()
                .eq("user_id", userId)
                .orderByDesc("created_at");
        if (StringUtils.isNotBlank(fromScene)) {
            if (SCENE_CANCEL_ACCOUNT.equals(fromScene.trim())) {
                wrapper.eq("type", TYPE_ACCOUNT_CANCEL);
            } else {
                wrapper.eq("from_scene", fromScene.trim());
            }
        }
        wrapper.last("LIMIT 1");

        SoulmateFeedbackEntity entity = feedbackDao.selectOne(wrapper);
        if (entity == null) {
            return null;
        }
        return toVo(entity);
    }

    @Override
    public PageVo<FeedbackAdminVO> listAdminFeedbacks(int page, int limit, String feedbackNo,
                                                      String type, String fromScene, String status) {
        QueryWrapper<SoulmateFeedbackEntity> wrapper = new QueryWrapper<SoulmateFeedbackEntity>()
                .orderByDesc("created_at");
        if (StringUtils.isNotBlank(feedbackNo)) {
            wrapper.eq("feedback_no", feedbackNo.trim());
        }
        if (StringUtils.isNotBlank(type)) {
            wrapper.eq("type", type.trim().toLowerCase());
        }
        if (StringUtils.isNotBlank(fromScene)) {
            wrapper.eq("from_scene", fromScene.trim());
        }
        if (StringUtils.isNotBlank(status)) {
            wrapper.eq("status", status.trim().toLowerCase());
        }

        IPage<SoulmateFeedbackEntity> pageResult = feedbackDao.selectPage(new Page<>(page, limit), wrapper);
        List<FeedbackAdminVO> list = new ArrayList<>();
        for (SoulmateFeedbackEntity entity : pageResult.getRecords()) {
            list.add(toAdminVo(entity));
        }
        PageVo<FeedbackAdminVO> vo = new PageVo<>();
        vo.setPage(page);
        vo.setLimit(limit);
        vo.setTotal(pageResult.getTotal());
        vo.setList(list);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FeedbackAdminVO audit(String feedbackNo, ApplicationAuditRequest request) {
        if (StringUtils.isBlank(feedbackNo)) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "反馈编号不能为空");
        }
        if (request == null || StringUtils.isBlank(request.getAction())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "审核动作不能为空");
        }

        SoulmateFeedbackEntity entity = feedbackDao.selectOne(new QueryWrapper<SoulmateFeedbackEntity>()
                .eq("feedback_no", feedbackNo.trim())
                .last("LIMIT 1"));
        if (entity == null) {
            throw new SoulmateBizException(HttpStatus.SC_NOT_FOUND, "反馈记录不存在");
        }
        if (!STATUS_PENDING.equals(entity.getStatus())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "仅待处理反馈可执行审核操作");
        }

        String action = request.getAction().trim().toLowerCase();
        Date now = new Date();
        entity.setAuditRemark(StringUtils.defaultString(request.getRemark()));
        entity.setAuditTime(now);
        entity.setStatus(STATUS_DONE);

        if ("approve".equals(action)) {
            if (TYPE_ACCOUNT_CANCEL.equals(entity.getType())) {
                entity.setStatusText("注销申请已通过");
            } else {
                entity.setStatusText("已处理");
            }
        } else if ("reject".equals(action)) {
            entity.setStatusText("已驳回");
        } else {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "审核动作仅支持 approve 或 reject");
        }
        feedbackDao.updateById(entity);
        return toAdminVo(entity);
    }

    private String resolveType(String rawType, String fromScene) {
        if (SCENE_CANCEL_ACCOUNT.equals(fromScene)) {
            return TYPE_ACCOUNT_CANCEL;
        }
        if (StringUtils.isNotBlank(rawType)) {
            return rawType.trim().toLowerCase();
        }
        return "feature";
    }

    private String resolveTypeLabel(String type, String rawType) {
        if (TYPE_LABELS.containsKey(type)) {
            return TYPE_LABELS.get(type);
        }
        return StringUtils.isNotBlank(rawType) ? rawType : type;
    }

    private String resolvePendingStatusText(String type, String fromScene) {
        if (TYPE_ACCOUNT_CANCEL.equals(type) || SCENE_CANCEL_ACCOUNT.equals(fromScene)) {
            return "注销申请审核中";
        }
        return "待处理";
    }

    private void validateSubmitRequest(CreateFeedbackRequest request) {
        if (request == null) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "请求体不能为空");
        }
        if (StringUtils.isBlank(request.getDetail())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "请填写详情说明");
        }
        if (request.getDetail().trim().length() > 2000) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "详情说明不能超过 2000 字");
        }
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

    private FeedbackVO toVo(SoulmateFeedbackEntity entity) {
        FeedbackVO vo = new FeedbackVO();
        vo.setId(entity.getFeedbackNo());
        vo.setType(entity.getType());
        vo.setTypeLabel(entity.getTypeLabel());
        vo.setDetail(entity.getDetail());
        vo.setContact(entity.getContact());
        vo.setImages(parseImages(entity.getImagesJson()));
        vo.setFrom(entity.getFromScene());
        vo.setSubmittedAt(formatDateTime(entity.getCreatedAt()));
        vo.setStatus(entity.getStatus());
        vo.setStatusText(entity.getStatusText());
        return vo;
    }

    private FeedbackAdminVO toAdminVo(SoulmateFeedbackEntity entity) {
        FeedbackAdminVO vo = new FeedbackAdminVO();
        vo.setFeedbackNo(entity.getFeedbackNo());
        vo.setUserId(String.valueOf(entity.getUserId()));
        UserEntity user = userService.selectUserById(entity.getUserId());
        vo.setUserPhone(user != null ? user.getPhone() : "");
        vo.setType(entity.getType());
        vo.setTypeLabel(entity.getTypeLabel());
        vo.setFromScene(entity.getFromScene());
        vo.setDetail(entity.getDetail());
        vo.setContact(entity.getContact());
        vo.setImages(parseImages(entity.getImagesJson()));
        vo.setStatus(entity.getStatus());
        vo.setStatusText(entity.getStatusText());
        vo.setSubmittedAt(formatDateTime(entity.getCreatedAt()));
        vo.setAuditRemark(entity.getAuditRemark());
        vo.setAuditTime(formatDateTime(entity.getAuditTime()));
        return vo;
    }

    private String generateFeedbackNo() {
        String time = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        int seq = FEEDBACK_SEQ.incrementAndGet() % 10000;
        return "FB" + time + String.format("%04d", seq);
    }

    private String formatDateTime(Date date) {
        if (date == null) {
            return "";
        }
        return new SimpleDateFormat("yyyy-MM-dd HH:mm").format(date);
    }
}
