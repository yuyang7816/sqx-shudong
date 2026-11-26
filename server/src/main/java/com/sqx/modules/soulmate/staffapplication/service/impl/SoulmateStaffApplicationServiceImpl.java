package com.sqx.modules.soulmate.staffapplication.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.modules.app.dao.MsgDao;
import com.sqx.modules.app.entity.Msg;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.soulmate.application.dto.ApplicationAuditRequest;
import com.sqx.modules.soulmate.auth.dao.SoulmateStaffApplicationDao;
import com.sqx.modules.soulmate.auth.dao.SoulmateStaffProfileDao;
import com.sqx.modules.soulmate.auth.entity.SoulmateStaffApplicationEntity;
import com.sqx.modules.soulmate.auth.entity.SoulmateStaffProfileEntity;
import com.sqx.modules.soulmate.common.exception.SoulmateBizException;
import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.message.service.SoulmateNotifyPublisher;
import com.sqx.modules.soulmate.staffapplication.dto.CreateStaffApplicationRequest;
import com.sqx.modules.soulmate.staffapplication.service.SoulmateStaffApplicationService;
import com.sqx.modules.soulmate.staffapplication.vo.StaffApplicationAdminVO;
import com.sqx.modules.soulmate.staffapplication.vo.StaffApplicationVO;
import com.sqx.modules.soulmate.stafflevel.service.SoulmateStaffLevelService;
import org.apache.commons.lang.StringUtils;
import org.apache.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 成为店员申请：提交、查询、审核通过后写入店员资料
 */
@Service
public class SoulmateStaffApplicationServiceImpl implements SoulmateStaffApplicationService {

    private static final String STATUS_PENDING = "pending";
    private static final String STATUS_APPROVED = "approved";
    private static final String STATUS_REJECTED = "rejected";
    private static final String STAFF_STATUS_ACTIVE = "active";
    private static final AtomicInteger APPLY_SEQ = new AtomicInteger(0);
    private static final AtomicInteger STAFF_SEQ = new AtomicInteger(0);

    @Autowired
    private SoulmateStaffApplicationDao applicationDao;
    @Autowired
    private SoulmateStaffProfileDao staffProfileDao;
    @Autowired
    private MsgDao msgDao;
    @Autowired
    private UserService userService;
    @Autowired
    private SoulmateNotifyPublisher notifyPublisher;
    @Autowired
    private SoulmateStaffLevelService staffLevelService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StaffApplicationVO submit(Long userId, CreateStaffApplicationRequest request) {
        validateSubmitRequest(request);
        consumeSmsCode(request.getPhone().trim(), request.getSmsCode());
        if (hasActiveStaffProfile(userId)) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "您已是店员，无需重复申请");
        }
        if (hasPendingApplication(userId)) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "已有审核中的申请，请耐心等待");
        }

        Date now = new Date();
        SoulmateStaffApplicationEntity entity = new SoulmateStaffApplicationEntity();
        entity.setApplyNo(generateApplyNo("SA"));
        entity.setUserId(userId);
        entity.setNickname(request.getNickname().trim());
        entity.setGender(StringUtils.defaultString(request.getGender()).trim());
        entity.setAge(parseAge(request.getAge()));
        entity.setSignature(StringUtils.defaultString(request.getSignature()).trim());
        entity.setRealName(request.getRealName().trim());
        entity.setPhone(request.getPhone().trim());
        entity.setMainPhoto(StringUtils.defaultString(request.getMainPhoto()).trim());
        entity.setExtraPhotos(serializePhotos(request.getExtraPhotos()));
        entity.setStatus(STATUS_PENDING);
        entity.setStatusText("审核中");
        entity.setSubmitTime(now);
        applicationDao.insert(entity);
        return toVo(entity);
    }

    @Override
    public StaffApplicationVO getCurrent(Long userId) {
        SoulmateStaffApplicationEntity entity = applicationDao.selectOne(new QueryWrapper<SoulmateStaffApplicationEntity>()
                .eq("user_id", userId)
                .orderByDesc("submit_time")
                .last("LIMIT 1"));
        if (entity == null) {
            return null;
        }
        return toVo(entity);
    }

    @Override
    public PageVo<StaffApplicationAdminVO> listAdminApplications(int page, int limit, String applyNo,
                                                                 String nickname, String phone, String status) {
        QueryWrapper<SoulmateStaffApplicationEntity> wrapper = new QueryWrapper<SoulmateStaffApplicationEntity>()
                .orderByDesc("submit_time");
        if (StringUtils.isNotBlank(applyNo)) {
            wrapper.eq("apply_no", applyNo.trim());
        }
        if (StringUtils.isNotBlank(nickname)) {
            wrapper.like("nickname", nickname.trim());
        }
        if (StringUtils.isNotBlank(phone)) {
            wrapper.eq("phone", phone.trim());
        }
        if (StringUtils.isNotBlank(status)) {
            wrapper.eq("status", status.trim().toLowerCase());
        }

        IPage<SoulmateStaffApplicationEntity> pageResult = applicationDao.selectPage(new Page<>(page, limit), wrapper);
        List<StaffApplicationAdminVO> list = new ArrayList<>();
        for (SoulmateStaffApplicationEntity entity : pageResult.getRecords()) {
            list.add(toAdminVo(entity));
        }
        PageVo<StaffApplicationAdminVO> vo = new PageVo<>();
        vo.setPage(page);
        vo.setLimit(limit);
        vo.setTotal(pageResult.getTotal());
        vo.setList(list);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StaffApplicationAdminVO audit(String applyNo, ApplicationAuditRequest request) {
        if (StringUtils.isBlank(applyNo)) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "申请编号不能为空");
        }
        if (request == null || StringUtils.isBlank(request.getAction())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "审核动作不能为空");
        }

        SoulmateStaffApplicationEntity entity = applicationDao.selectOne(new QueryWrapper<SoulmateStaffApplicationEntity>()
                .eq("apply_no", applyNo.trim())
                .last("LIMIT 1"));
        if (entity == null) {
            throw new SoulmateBizException(HttpStatus.SC_NOT_FOUND, "申请记录不存在");
        }
        if (!STATUS_PENDING.equals(entity.getStatus())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "仅待审核申请可执行审核操作");
        }

        String action = request.getAction().trim().toLowerCase();
        Date now = new Date();
        entity.setAuditRemark(StringUtils.defaultString(request.getRemark()));
        entity.setAuditTime(now);

        if ("approve".equals(action)) {
            entity.setStatus(STATUS_APPROVED);
            entity.setStatusText("已通过");
            applicationDao.updateById(entity);
            createStaffProfileIfAbsent(entity);
            pushAuditNotify(entity, true);
        } else if ("reject".equals(action)) {
            entity.setStatus(STATUS_REJECTED);
            entity.setStatusText("已驳回");
            applicationDao.updateById(entity);
            pushAuditNotify(entity, false);
        } else {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "审核动作仅支持 approve 或 reject");
        }
        return toAdminVo(entity);
    }

    private void pushAuditNotify(SoulmateStaffApplicationEntity entity, boolean approved) {
        if (entity == null || entity.getUserId() == null) {
            return;
        }
        String applyNo = entity.getApplyNo();
        String remark = StringUtils.trimToEmpty(entity.getAuditRemark());
        String title = approved ? "店员申请已通过" : "店员申请未通过";
        String preview;
        if (approved) {
            preview = "恭喜！您的店员申请已审核通过，可进入店员工作台开始接单。";
        } else if (StringUtils.isNotBlank(remark)) {
            preview = "很抱歉，您的店员申请未通过：" + remark;
        } else {
            preview = "很抱歉，您的店员申请未通过，请完善资料后重新提交。";
        }
        String link = approved ? "/pages/shop/workbench" : "/pages/staff/apply";
        notifyPublisher.publishSystem(
                entity.getUserId(),
                "user",
                "SYS-SA-" + applyNo,
                title,
                preview,
                link,
                applyNo);
        try {
            UserEntity user = userService.selectUserById(entity.getUserId());
            if (user != null && StringUtils.isNotBlank(user.getClientid())) {
                userService.pushToSingle(title, preview, user.getClientid());
            }
        } catch (Exception ignored) {
            // 推送失败不影响审核主流程
        }
    }

    private void createStaffProfileIfAbsent(SoulmateStaffApplicationEntity application) {
        SoulmateStaffProfileEntity existing = staffProfileDao.selectOne(new QueryWrapper<SoulmateStaffProfileEntity>()
                .eq("user_id", application.getUserId())
                .last("LIMIT 1"));
        if (existing != null) {
            if (!STAFF_STATUS_ACTIVE.equals(existing.getStatus())) {
                existing.setStatus(STAFF_STATUS_ACTIVE);
                existing.setDisplayName(application.getNickname());
                existing.setAvatar(application.getMainPhoto());
                existing.setSignature(application.getSignature());
                existing.setMediaJson(buildMediaJson(application));
                existing.setUpdatedAt(new Date());
                staffProfileDao.updateById(existing);
            }
            syncUserProfileFromApplication(application);
            return;
        }

        Date now = new Date();
        SoulmateStaffProfileEntity profile = new SoulmateStaffProfileEntity();
        profile.setStaffNo(generateStaffNo());
        profile.setUserId(application.getUserId());
        profile.setDisplayName(application.getNickname());
        profile.setAvatar(StringUtils.defaultString(application.getMainPhoto()));
        profile.setSignature(StringUtils.defaultString(application.getSignature()));
        profile.setMediaJson(buildMediaJson(application));
        profile.setOnlineStatus(1);
        profile.setAcceptOrder(1);
        profile.setBadge(staffLevelService.defaultLevelName());
        profile.setRankScore(BigDecimal.ZERO);
        profile.setFavoriteCount(0);
        profile.setStatus(STAFF_STATUS_ACTIVE);
        profile.setCreatedAt(now);
        profile.setUpdatedAt(now);
        staffProfileDao.insert(profile);
        syncUserProfileFromApplication(application);
    }

    /** 审核通过时同步性别/年龄到用户表，供列表与详情展示 */
    private void syncUserProfileFromApplication(SoulmateStaffApplicationEntity application) {
        if (application == null || application.getUserId() == null) {
            return;
        }
        UserEntity user = userService.selectUserById(application.getUserId());
        if (user == null) {
            return;
        }
        boolean changed = false;
        Integer sex = mapGenderToSex(application.getGender());
        if (sex != null) {
            user.setSex(sex);
            changed = true;
        }
        if (application.getAge() != null && application.getAge() > 0) {
            user.setAge(application.getAge());
            changed = true;
        }
        if (StringUtils.isNotBlank(application.getNickname())) {
            user.setUserName(application.getNickname().trim());
            changed = true;
        }
        if (StringUtils.isNotBlank(application.getMainPhoto())) {
            user.setAvatar(application.getMainPhoto().trim());
            changed = true;
        }
        if (changed) {
            userService.updateById(user);
        }
    }

    private Integer mapGenderToSex(String gender) {
        if (StringUtils.isBlank(gender)) {
            return null;
        }
        String g = gender.trim();
        if ("男".equals(g) || "小哥哥".equals(g) || "male".equalsIgnoreCase(g)) {
            return 1;
        }
        if ("女".equals(g) || "小姐姐".equals(g) || "female".equalsIgnoreCase(g)) {
            return 2;
        }
        return null;
    }

    /**
     * 写入资料展示素材：统一为 [{id,type,url}, ...]，与店员资料页一致。
     */
    private String buildMediaJson(SoulmateStaffApplicationEntity application) {
        List<JSONObject> media = new ArrayList<>();
        int idx = 1;
        if (StringUtils.isNotBlank(application.getMainPhoto())) {
            media.add(mediaImage("media" + idx++, application.getMainPhoto().trim()));
        }
        for (String url : parsePhotoList(application.getExtraPhotos())) {
            if (StringUtils.isBlank(url)) {
                continue;
            }
            media.add(mediaImage("media" + idx++, url.trim()));
            if (media.size() >= 6) {
                break;
            }
        }
        return JSON.toJSONString(media);
    }

    private JSONObject mediaImage(String id, String url) {
        JSONObject item = new JSONObject();
        item.put("id", id);
        item.put("type", "image");
        item.put("url", url);
        return item;
    }

    private boolean hasActiveStaffProfile(Long userId) {
        return staffProfileDao.selectOne(new QueryWrapper<SoulmateStaffProfileEntity>()
                .eq("user_id", userId)
                .eq("status", STAFF_STATUS_ACTIVE)
                .last("LIMIT 1")) != null;
    }

    private boolean hasPendingApplication(Long userId) {
        return applicationDao.selectOne(new QueryWrapper<SoulmateStaffApplicationEntity>()
                .eq("user_id", userId)
                .eq("status", STATUS_PENDING)
                .last("LIMIT 1")) != null;
    }

    private void validateSubmitRequest(CreateStaffApplicationRequest request) {
        if (request == null) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "请求体不能为空");
        }
        if (StringUtils.isBlank(request.getNickname())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "请输入店员名称");
        }
        if (StringUtils.isBlank(request.getRealName())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "请输入真实姓名");
        }
        if (StringUtils.isBlank(request.getPhone()) || !request.getPhone().trim().matches("^1\\d{10}$")) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "请输入正确手机号");
        }
        if (StringUtils.isBlank(request.getSmsCode())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "请输入验证码");
        }
        boolean hasPhoto = StringUtils.isNotBlank(request.getMainPhoto())
                || (request.getExtraPhotos() != null && !request.getExtraPhotos().isEmpty());
        if (!hasPhoto) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "请至少上传一张照片");
        }
        if (StringUtils.isNotBlank(request.getMainPhoto()) && !isHttpUrl(request.getMainPhoto())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "主图需先上传至服务器");
        }
        if (request.getExtraPhotos() != null) {
            for (String photo : request.getExtraPhotos()) {
                if (StringUtils.isNotBlank(photo) && !isHttpUrl(photo)) {
                    throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "照片需先上传至服务器");
                }
            }
        }
    }

    private void consumeSmsCode(String phone, String smsCode) {
        String code = StringUtils.trimToEmpty(smsCode);
        Msg msg = msgDao.findByPhoneAndCode(phone, code);
        if (msg == null) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "验证码不正确");
        }
        msgDao.deleteById(msg.getId());
    }

    private boolean isHttpUrl(String url) {
        String value = StringUtils.trimToEmpty(url).toLowerCase();
        return value.startsWith("http://") || value.startsWith("https://");
    }

    private Integer parseAge(String ageRaw) {
        if (StringUtils.isBlank(ageRaw)) {
            return 0;
        }
        try {
            return Integer.valueOf(ageRaw.trim());
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private String serializePhotos(List<String> photos) {
        if (photos == null || photos.isEmpty()) {
            return "[]";
        }
        return JSON.toJSONString(photos);
    }

    private List<String> parsePhotoList(String json) {
        if (StringUtils.isBlank(json)) {
            return Collections.emptyList();
        }
        try {
            return JSON.parseArray(json, String.class);
        } catch (Exception ex) {
            return Collections.emptyList();
        }
    }

    private StaffApplicationVO toVo(SoulmateStaffApplicationEntity entity) {
        StaffApplicationVO vo = new StaffApplicationVO();
        vo.setApplyNo(entity.getApplyNo());
        vo.setNickname(entity.getNickname());
        vo.setGender(entity.getGender());
        vo.setAge(entity.getAge() != null ? String.valueOf(entity.getAge()) : "");
        vo.setSignature(entity.getSignature());
        vo.setRealName(entity.getRealName());
        vo.setPhone(entity.getPhone());
        vo.setMainPhoto(entity.getMainPhoto());
        vo.setExtraPhotos(parsePhotoList(entity.getExtraPhotos()));
        vo.setStatus(entity.getStatus());
        vo.setStatusText(entity.getStatusText());
        vo.setSubmitTime(formatDateTime(entity.getSubmitTime()));
        vo.setAuditRemark(entity.getAuditRemark());
        vo.setAuditTime(formatDateTime(entity.getAuditTime()));
        return vo;
    }

    private StaffApplicationAdminVO toAdminVo(SoulmateStaffApplicationEntity entity) {
        StaffApplicationAdminVO vo = new StaffApplicationAdminVO();
        vo.setApplyNo(entity.getApplyNo());
        vo.setUserId(String.valueOf(entity.getUserId()));
        vo.setPhone(entity.getPhone());
        vo.setNickname(entity.getNickname());
        vo.setRealName(entity.getRealName());
        vo.setGender(entity.getGender());
        vo.setAge(entity.getAge() != null ? String.valueOf(entity.getAge()) : "");
        vo.setSignature(entity.getSignature());
        vo.setMainPhoto(entity.getMainPhoto());
        vo.setExtraPhotos(parsePhotoList(entity.getExtraPhotos()));
        vo.setStatus(entity.getStatus());
        vo.setStatusText(entity.getStatusText());
        vo.setSubmitTime(formatDateTime(entity.getSubmitTime()));
        vo.setAuditRemark(entity.getAuditRemark());
        vo.setAuditTime(formatDateTime(entity.getAuditTime()));
        return vo;
    }

    private String generateApplyNo(String prefix) {
        String time = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        int seq = APPLY_SEQ.incrementAndGet() % 10000;
        return prefix + time + String.format("%04d", seq);
    }

    private String generateStaffNo() {
        int seq = STAFF_SEQ.incrementAndGet() % 10000;
        return "S" + (20000 + seq);
    }

    private String formatDateTime(Date date) {
        if (date == null) {
            return "";
        }
        return new SimpleDateFormat("yyyy-MM-dd HH:mm").format(date);
    }
}
