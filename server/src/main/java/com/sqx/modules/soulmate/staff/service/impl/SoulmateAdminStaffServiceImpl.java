package com.sqx.modules.soulmate.staff.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.soulmate.auth.dao.SoulmateStaffApplicationDao;
import com.sqx.modules.soulmate.auth.dao.SoulmateStaffProfileDao;
import com.sqx.modules.soulmate.auth.entity.SoulmateStaffApplicationEntity;
import com.sqx.modules.soulmate.auth.entity.SoulmateStaffProfileEntity;
import com.sqx.modules.soulmate.common.exception.SoulmateBizException;
import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.staff.dto.UpdateStaffAdminRequest;
import com.sqx.modules.soulmate.staff.service.SoulmateAdminStaffService;
import com.sqx.modules.soulmate.staff.util.StaffFilterUtil;
import com.sqx.modules.soulmate.staff.vo.StaffAdminVO;
import com.sqx.modules.soulmate.stafflevel.service.SoulmateStaffLevelService;
import org.apache.commons.lang.StringUtils;
import org.apache.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class SoulmateAdminStaffServiceImpl implements SoulmateAdminStaffService {

    private static final int MAX_MEDIA = 6;

    private static final Set<String> ALLOWED_STATUS = new HashSet<>(Arrays.asList("active", "inactive"));

    @Autowired
    private SoulmateStaffProfileDao staffProfileDao;
    @Autowired
    private SoulmateStaffApplicationDao staffApplicationDao;
    @Autowired
    private UserService userService;
    @Autowired
    private SoulmateStaffLevelService staffLevelService;

    @Override
    public PageVo<StaffAdminVO> list(int page, int limit, String staffNo, String displayName, String phone,
                                     String badge, String status) {
        int safePage = page < 1 ? 1 : page;
        int safeLimit = limit < 1 ? 10 : Math.min(limit, 100);

        Set<Long> phoneUserIds = null;
        if (StringUtils.isNotBlank(phone)) {
            List<UserEntity> users = userService.list(new QueryWrapper<UserEntity>()
                    .like("phone", phone.trim())
                    .last("LIMIT 200"));
            phoneUserIds = new HashSet<>();
            if (users != null) {
                for (UserEntity user : users) {
                    if (user.getUserId() != null) {
                        phoneUserIds.add(user.getUserId());
                    }
                }
            }
            if (phoneUserIds.isEmpty()) {
                return PageVo.empty(safePage, safeLimit);
            }
        }

        QueryWrapper<SoulmateStaffProfileEntity> wrapper = new QueryWrapper<>();
        if (StringUtils.isNotBlank(staffNo)) {
            wrapper.like("staff_no", staffNo.trim());
        }
        if (StringUtils.isNotBlank(displayName)) {
            wrapper.like("display_name", displayName.trim());
        }
        if (StringUtils.isNotBlank(badge)) {
            wrapper.eq("badge", badge.trim());
        }
        if (StringUtils.isNotBlank(status)) {
            wrapper.eq("status", status.trim());
        }
        if (phoneUserIds != null) {
            wrapper.in("user_id", phoneUserIds);
        }
        wrapper.orderByDesc("updated_at").orderByDesc("id");

        IPage<SoulmateStaffProfileEntity> result = staffProfileDao.selectPage(new Page<>(safePage, safeLimit), wrapper);
        PageVo<StaffAdminVO> pageVo = new PageVo<>();
        pageVo.setPage(safePage);
        pageVo.setLimit(safeLimit);
        pageVo.setTotal(result.getTotal());
        List<StaffAdminVO> list = new ArrayList<>();
        for (SoulmateStaffProfileEntity profile : result.getRecords()) {
            list.add(toVo(profile));
        }
        pageVo.setList(list);
        return pageVo;
    }

    @Override
    public StaffAdminVO getByStaffNo(String staffNo) {
        return toVo(requireProfile(staffNo));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StaffAdminVO update(String staffNo, UpdateStaffAdminRequest request) {
        if (request == null) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "请求体不能为空");
        }
        SoulmateStaffProfileEntity profile = requireProfile(staffNo);
        SoulmateStaffProfileEntity update = new SoulmateStaffProfileEntity();
        update.setId(profile.getId());
        boolean changed = false;

        if (StringUtils.isNotBlank(request.getDisplayName())) {
            String name = request.getDisplayName().trim();
            if (name.length() > 20) {
                throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "昵称不能超过 20 字");
            }
            update.setDisplayName(name);
            profile.setDisplayName(name);
            syncUserName(profile.getUserId(), name);
            changed = true;
        }
        if (request.getAvatar() != null) {
            String avatar = request.getAvatar().trim();
            update.setAvatar(avatar);
            profile.setAvatar(avatar);
            if (StringUtils.isNotBlank(avatar)) {
                syncUserAvatar(profile.getUserId(), avatar);
            }
            changed = true;
        }
        if (request.getSignature() != null) {
            String signature = request.getSignature().trim();
            if (signature.length() > 120) {
                throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "个性签名不能超过 120 字");
            }
            update.setSignature(signature);
            profile.setSignature(signature);
            // 用户端语录优先 quote，空则回退 signature；管理端只维护签名
            update.setQuote(signature);
            profile.setQuote(signature);
            changed = true;
        }
        if (request.getTags() != null) {
            List<String> tags = sanitizeTags(request.getTags());
            update.setTags(JSON.toJSONString(tags));
            profile.setTags(update.getTags());
            changed = true;
        }
        if (request.getMedia() != null) {
            List<String> media = sanitizeMedia(request.getMedia());
            update.setMediaJson(serializeMedia(media));
            profile.setMediaJson(update.getMediaJson());
            changed = true;
        }
        if (request.getRegion() != null) {
            update.setRegion(request.getRegion().trim());
            profile.setRegion(update.getRegion());
            changed = true;
        }
        if (request.getHoroscope() != null) {
            update.setHoroscope(request.getHoroscope().trim());
            profile.setHoroscope(update.getHoroscope());
            changed = true;
        }
        if (StringUtils.isNotBlank(request.getBadge())) {
            String badge = request.getBadge().trim();
            if (!staffLevelService.isActiveLevelName(badge)) {
                throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "不支持的店员等级：" + badge);
            }
            update.setBadge(badge);
            profile.setBadge(badge);
            changed = true;
        }
        if (StringUtils.isNotBlank(request.getStatus())) {
            String st = request.getStatus().trim();
            if (!ALLOWED_STATUS.contains(st)) {
                throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "状态仅支持 active/inactive");
            }
            update.setStatus(st);
            profile.setStatus(st);
            changed = true;
        }
        if (request.getAcceptOrder() != null) {
            int accept = request.getAcceptOrder() ? 1 : 0;
            update.setAcceptOrder(accept);
            update.setOnlineStatus(accept);
            profile.setAcceptOrder(accept);
            profile.setOnlineStatus(accept);
            changed = true;
        } else if (request.getOnline() != null) {
            // 单独改在线时与接单保持一致，避免用户端/店员端再次分叉
            int online = request.getOnline() ? 1 : 0;
            update.setOnlineStatus(online);
            update.setAcceptOrder(online);
            profile.setOnlineStatus(online);
            profile.setAcceptOrder(online);
            changed = true;
        }
        if (request.getRankScore() != null) {
            update.setRankScore(request.getRankScore());
            profile.setRankScore(request.getRankScore());
            changed = true;
        }
        if (request.getGender() != null || request.getAge() != null) {
            syncUserGenderAge(profile.getUserId(), request.getGender(), request.getAge());
            changed = true;
        }

        if (!changed) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "没有可更新的字段");
        }
        update.setUpdatedAt(new Date());
        profile.setUpdatedAt(update.getUpdatedAt());
        staffProfileDao.updateById(update);
        return toVo(profile);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StaffAdminVO revoke(String staffNo) {
        SoulmateStaffProfileEntity profile = requireProfile(staffNo);
        if ("inactive".equals(profile.getStatus())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "该店员已取消");
        }
        SoulmateStaffProfileEntity update = new SoulmateStaffProfileEntity();
        update.setId(profile.getId());
        update.setStatus("inactive");
        update.setOnlineStatus(0);
        update.setAcceptOrder(0);
        update.setUpdatedAt(new Date());
        staffProfileDao.updateById(update);
        profile.setStatus("inactive");
        profile.setOnlineStatus(0);
        profile.setAcceptOrder(0);
        profile.setUpdatedAt(update.getUpdatedAt());
        return toVo(profile);
    }

    private SoulmateStaffProfileEntity requireProfile(String staffNo) {
        if (StringUtils.isBlank(staffNo)) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "店员编号不能为空");
        }
        SoulmateStaffProfileEntity profile = staffProfileDao.selectOne(new QueryWrapper<SoulmateStaffProfileEntity>()
                .eq("staff_no", staffNo.trim())
                .last("LIMIT 1"));
        if (profile == null) {
            throw new SoulmateBizException(HttpStatus.SC_NOT_FOUND, "店员不存在");
        }
        return profile;
    }

    private StaffAdminVO toVo(SoulmateStaffProfileEntity profile) {
        StaffAdminVO vo = new StaffAdminVO();
        vo.setStaffNo(profile.getStaffNo());
        vo.setUserId(profile.getUserId());
        vo.setDisplayName(profile.getDisplayName());
        vo.setAvatar(profile.getAvatar());
        vo.setSignature(StringUtils.defaultString(profile.getSignature()));
        vo.setQuote(StringUtils.defaultString(profile.getQuote()));
        vo.setMedia(parseMedia(profile.getMediaJson()));
        vo.setTags(StaffFilterUtil.parseStringList(profile.getTags()));
        vo.setRegion(StringUtils.defaultString(profile.getRegion()));
        vo.setHoroscope(StringUtils.defaultString(profile.getHoroscope()));
        vo.setBadge(StringUtils.defaultIfBlank(profile.getBadge(), "金牌"));
        vo.setStatus(StringUtils.defaultIfBlank(profile.getStatus(), "active"));
        vo.setOnline(profile.getOnlineStatus() != null && profile.getOnlineStatus() == 1);
        vo.setAcceptOrder(profile.getAcceptOrder() == null || profile.getAcceptOrder() == 1);
        vo.setRankScore(profile.getRankScore());
        vo.setFavoriteCount(profile.getFavoriteCount() != null ? profile.getFavoriteCount() : 0);
        vo.setCreatedAt(formatDate(profile.getCreatedAt()));
        vo.setUpdatedAt(formatDate(profile.getUpdatedAt()));

        if (profile.getUserId() != null) {
            UserEntity user = userService.selectUserById(profile.getUserId());
            if (user != null) {
                vo.setPhone(StringUtils.defaultString(user.getPhone()));
                Integer age = user.getAge();
                Integer sex = user.getSex();
                // 用户表缺省时，回退到最近一次已通过申请
                if ((age == null || age <= 0) || (sex == null || (sex != 1 && sex != 2))) {
                    SoulmateStaffApplicationEntity app = latestApprovedApplication(profile.getUserId());
                    if (app != null) {
                        if (age == null || age <= 0) {
                            age = app.getAge();
                        }
                        if (sex == null || (sex != 1 && sex != 2)) {
                            sex = mapGenderToSex(app.getGender());
                        }
                    }
                }
                vo.setAge(age);
                vo.setGender(StaffFilterUtil.genderLabel(sex));
            } else {
                fillGenderAgeFromApplication(vo, profile.getUserId());
            }
        }
        return vo;
    }

    private void fillGenderAgeFromApplication(StaffAdminVO vo, Long userId) {
        SoulmateStaffApplicationEntity app = latestApprovedApplication(userId);
        if (app == null) {
            return;
        }
        vo.setAge(app.getAge());
        vo.setGender(StaffFilterUtil.genderLabel(mapGenderToSex(app.getGender())));
    }

    private SoulmateStaffApplicationEntity latestApprovedApplication(Long userId) {
        if (userId == null) {
            return null;
        }
        return staffApplicationDao.selectOne(new QueryWrapper<SoulmateStaffApplicationEntity>()
                .eq("user_id", userId)
                .eq("status", "approved")
                .orderByDesc("id")
                .last("LIMIT 1"));
    }

    private List<String> sanitizeTags(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return Collections.emptyList();
        }
        List<String> result = new ArrayList<>();
        for (String tag : tags) {
            if (StringUtils.isBlank(tag)) {
                continue;
            }
            String trimmed = tag.trim();
            if (!result.contains(trimmed)) {
                result.add(trimmed);
            }
            if (result.size() >= 6) {
                break;
            }
        }
        return result;
    }

    private List<String> sanitizeMedia(List<String> media) {
        List<String> result = new ArrayList<>();
        if (media == null) {
            return result;
        }
        for (String url : media) {
            if (StringUtils.isBlank(url)) {
                continue;
            }
            result.add(url.trim());
            if (result.size() >= MAX_MEDIA) {
                break;
            }
        }
        return result;
    }

    private String serializeMedia(List<String> urls) {
        List<JSONObject> list = new ArrayList<>();
        int idx = 1;
        for (String url : urls) {
            JSONObject item = new JSONObject();
            item.put("id", "media" + idx++);
            item.put("type", "image");
            item.put("url", url);
            list.add(item);
        }
        return JSON.toJSONString(list);
    }

    private List<String> parseMedia(String json) {
        if (StringUtils.isBlank(json) || "[]".equals(json.trim())) {
            return new ArrayList<>();
        }
        try {
            JSONArray arr = JSON.parseArray(json);
            if (arr == null || arr.isEmpty()) {
                return new ArrayList<>();
            }
            List<String> images = new ArrayList<>();
            for (int i = 0; i < arr.size(); i++) {
                Object el = arr.get(i);
                if (el instanceof String) {
                    String url = ((String) el).trim();
                    if (StringUtils.isNotBlank(url)) {
                        images.add(url);
                    }
                } else if (el instanceof JSONObject) {
                    JSONObject obj = (JSONObject) el;
                    String type = StringUtils.trimToEmpty(obj.getString("type"));
                    String url = StringUtils.trimToEmpty(obj.getString("url"));
                    if (("image".equals(type) || StringUtils.isBlank(type)) && StringUtils.isNotBlank(url)) {
                        images.add(url);
                    }
                }
                if (images.size() >= MAX_MEDIA) {
                    break;
                }
            }
            return images;
        } catch (Exception e) {
            return new ArrayList<>();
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

    private void syncUserGenderAge(Long userId, String gender, Integer age) {
        if (userId == null) {
            return;
        }
        UserEntity user = userService.selectUserById(userId);
        if (user == null) {
            return;
        }
        boolean changed = false;
        if (gender != null) {
            Integer sex = mapGenderToSex(gender);
            if (sex == null && StringUtils.isNotBlank(gender)) {
                throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "性别仅支持 男/女");
            }
            if (sex != null) {
                user.setSex(sex);
                changed = true;
            }
        }
        if (age != null) {
            if (age < 1 || age > 100) {
                throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "年龄需在 1-100 之间");
            }
            user.setAge(age);
            changed = true;
        }
        if (changed) {
            userService.updateById(user);
        }
    }

    private String formatDate(Date date) {
        if (date == null) {
            return "";
        }
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(date);
    }

    private void syncUserAvatar(Long userId, String avatar) {
        UserEntity user = userService.selectUserById(userId);
        if (user != null) {
            user.setAvatar(avatar);
            userService.updateById(user);
        }
    }

    private void syncUserName(Long userId, String name) {
        UserEntity user = userService.selectUserById(userId);
        if (user != null) {
            user.setUserName(name);
            userService.updateById(user);
        }
    }
}
