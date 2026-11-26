package com.sqx.modules.soulmate.shop.profile.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.soulmate.auth.dao.SoulmateStaffApplicationDao;
import com.sqx.modules.soulmate.auth.dao.SoulmateStaffProfileDao;
import com.sqx.modules.soulmate.auth.entity.SoulmateStaffApplicationEntity;
import com.sqx.modules.soulmate.auth.entity.SoulmateStaffProfileEntity;
import com.sqx.modules.soulmate.common.exception.SoulmateBizException;
import com.sqx.modules.soulmate.shop.profile.dto.UpdateShopProfileRequest;
import com.sqx.modules.soulmate.shop.profile.service.SoulmateShopProfileOptionsService;
import com.sqx.modules.soulmate.shop.profile.service.SoulmateShopProfileService;
import com.sqx.modules.soulmate.shop.profile.vo.ShopProfileVO;
import org.apache.commons.lang.StringUtils;
import org.apache.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Set;

@Service
public class SoulmateShopProfileServiceImpl implements SoulmateShopProfileService {

    /** 展示素材最多张数（不含上传位） */
    private static final int MAX_MEDIA_IMAGES = 6;

    @Autowired
    private SoulmateStaffProfileDao staffProfileDao;
    @Autowired
    private SoulmateStaffApplicationDao staffApplicationDao;
    @Autowired
    private UserService userService;
    @Autowired
    private SoulmateShopProfileOptionsService optionsService;

    @Override
    public ShopProfileVO getProfile(SoulmateStaffProfileEntity profile) {
        List<ShopProfileVO.ShopProfileMediaVO> media = parseMedia(profile.getMediaJson());
        if (media.isEmpty()) {
            media = backfillMediaFromApplication(profile);
            if (!media.isEmpty()) {
                profile.setMediaJson(serializeImages(media));
                SoulmateStaffProfileEntity patch = new SoulmateStaffProfileEntity();
                patch.setId(profile.getId());
                patch.setMediaJson(profile.getMediaJson());
                patch.setUpdatedAt(new Date());
                staffProfileDao.updateById(patch);
            }
        } else if (needsRewrite(profile.getMediaJson())) {
            // 兼容旧版 URL 字符串数组，读时自愈为 {id,type,url}
            profile.setMediaJson(serializeImages(media));
            SoulmateStaffProfileEntity patch = new SoulmateStaffProfileEntity();
            patch.setId(profile.getId());
            patch.setMediaJson(profile.getMediaJson());
            patch.setUpdatedAt(new Date());
            staffProfileDao.updateById(patch);
        }
        return toVo(profile, media);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ShopProfileVO updateProfile(SoulmateStaffProfileEntity profile, UpdateShopProfileRequest request) {
        if (request == null) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "请求体不能为空");
        }
        SoulmateStaffProfileEntity update = new SoulmateStaffProfileEntity();
        update.setId(profile.getId());
        boolean changed = false;

        if (StringUtils.isNotBlank(request.getAvatar())) {
            update.setAvatar(request.getAvatar().trim());
            profile.setAvatar(update.getAvatar());
            syncUserAvatar(profile.getUserId(), update.getAvatar());
            changed = true;
        }
        if (StringUtils.isNotBlank(request.getNickname())) {
            String nickname = request.getNickname().trim();
            if (nickname.length() > 20) {
                throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "昵称不能超过 20 字");
            }
            update.setDisplayName(nickname);
            profile.setDisplayName(nickname);
            syncUserName(profile.getUserId(), nickname);
            changed = true;
        }
        if (request.getSignature() != null) {
            String signature = request.getSignature().trim();
            if (signature.length() > 120) {
                throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "个性签名不能超过 120 字");
            }
            update.setSignature(signature);
            profile.setSignature(signature);
            changed = true;
        }
        if (request.getTags() != null) {
            List<String> tags = sanitizeTags(request.getTags());
            Set<String> allowed = optionsService.optionValues(SoulmateShopProfileOptionsService.TYPE_TAG);
            for (String tag : tags) {
                if (!allowed.contains(tag)) {
                    throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "标签不在可选范围：" + tag);
                }
            }
            update.setTags(JSON.toJSONString(tags));
            profile.setTags(update.getTags());
            changed = true;
        }
        if (StringUtils.isNotBlank(request.getRegion())) {
            String region = request.getRegion().trim();
            Set<String> allowed = optionsService.optionValues(SoulmateShopProfileOptionsService.TYPE_REGION);
            if (!allowed.contains(region)) {
                throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "地区不在可选范围");
            }
            update.setRegion(region);
            profile.setRegion(region);
            changed = true;
        }
        if (StringUtils.isNotBlank(request.getHoroscope())) {
            String horoscope = request.getHoroscope().trim();
            Set<String> allowed = optionsService.optionValues(SoulmateShopProfileOptionsService.TYPE_HOROSCOPE);
            if (!allowed.contains(horoscope)) {
                throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "星座不在可选范围");
            }
            update.setHoroscope(horoscope);
            profile.setHoroscope(horoscope);
            changed = true;
        }
        if (request.getMedia() != null) {
            List<ShopProfileVO.ShopProfileMediaVO> images = sanitizeMedia(request.getMedia());
            update.setMediaJson(serializeImages(images));
            profile.setMediaJson(update.getMediaJson());
            changed = true;
        }
        if (!changed) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "没有可更新的字段");
        }
        update.setUpdatedAt(new Date());
        staffProfileDao.updateById(update);
        return toVo(profile, parseMedia(profile.getMediaJson()));
    }

    private ShopProfileVO toVo(SoulmateStaffProfileEntity profile, List<ShopProfileVO.ShopProfileMediaVO> images) {
        ShopProfileVO vo = new ShopProfileVO();
        vo.setAvatar(StringUtils.defaultString(profile.getAvatar()));
        vo.setNickname(StringUtils.defaultIfBlank(profile.getDisplayName(), "店员"));
        vo.setSignature(StringUtils.defaultString(profile.getSignature()));
        vo.setTags(parseTags(profile.getTags()));
        vo.setRegion(StringUtils.defaultIfBlank(profile.getRegion(), ""));
        vo.setHoroscope(StringUtils.defaultIfBlank(profile.getHoroscope(), ""));
        vo.setMedia(padMediaForUi(images));
        return vo;
    }

    private List<String> parseTags(String json) {
        if (StringUtils.isBlank(json)) {
            return Collections.emptyList();
        }
        try {
            return JSONArray.parseArray(json, String.class);
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    private List<String> sanitizeTags(List<String> tags) {
        List<String> result = new ArrayList<>();
        if (tags == null) {
            return result;
        }
        for (String tag : tags) {
            if (StringUtils.isNotBlank(tag)) {
                String trimmed = tag.trim();
                if (!result.contains(trimmed)) {
                    result.add(trimmed);
                }
            }
        }
        return result;
    }

    /**
     * 解析 media_json：兼容旧版 URL 字符串数组与新版 {id,type,url}。
     * 仅返回有效 image 项（不含 add/placeholder）。
     */
    private List<ShopProfileVO.ShopProfileMediaVO> parseMedia(String json) {
        if (StringUtils.isBlank(json) || "[]".equals(json.trim())) {
            return new ArrayList<>();
        }
        try {
            JSONArray arr = JSON.parseArray(json);
            if (arr == null || arr.isEmpty()) {
                return new ArrayList<>();
            }
            List<ShopProfileVO.ShopProfileMediaVO> images = new ArrayList<>();
            for (int i = 0; i < arr.size(); i++) {
                Object el = arr.get(i);
                if (el instanceof String) {
                    String url = ((String) el).trim();
                    if (StringUtils.isNotBlank(url)) {
                        images.add(imageItem("media" + (images.size() + 1), url));
                    }
                    continue;
                }
                if (el instanceof JSONObject) {
                    JSONObject obj = (JSONObject) el;
                    String type = StringUtils.trimToEmpty(obj.getString("type"));
                    String url = StringUtils.trimToEmpty(obj.getString("url"));
                    if (("image".equals(type) || StringUtils.isBlank(type)) && StringUtils.isNotBlank(url)) {
                        String id = StringUtils.defaultIfBlank(obj.getString("id"), "media" + (images.size() + 1));
                        images.add(imageItem(id, url));
                    }
                }
            }
            return images;
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private boolean needsRewrite(String json) {
        if (StringUtils.isBlank(json)) {
            return false;
        }
        try {
            JSONArray arr = JSON.parseArray(json);
            if (arr == null || arr.isEmpty()) {
                return false;
            }
            for (int i = 0; i < arr.size(); i++) {
                if (arr.get(i) instanceof String) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    private List<ShopProfileVO.ShopProfileMediaVO> backfillMediaFromApplication(SoulmateStaffProfileEntity profile) {
        if (profile.getUserId() == null) {
            return new ArrayList<>();
        }
        SoulmateStaffApplicationEntity application = staffApplicationDao.selectOne(
                new QueryWrapper<SoulmateStaffApplicationEntity>()
                        .eq("user_id", profile.getUserId())
                        .eq("status", "approved")
                        .orderByDesc("audit_time")
                        .last("LIMIT 1"));
        if (application == null) {
            return new ArrayList<>();
        }
        List<ShopProfileVO.ShopProfileMediaVO> images = new ArrayList<>();
        if (StringUtils.isNotBlank(application.getMainPhoto())) {
            images.add(imageItem("media1", application.getMainPhoto().trim()));
        }
        List<String> extras = parsePhotoList(application.getExtraPhotos());
        for (String url : extras) {
            if (StringUtils.isBlank(url)) {
                continue;
            }
            images.add(imageItem("media" + (images.size() + 1), url.trim()));
            if (images.size() >= MAX_MEDIA_IMAGES) {
                break;
            }
        }
        return images;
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

    private List<ShopProfileVO.ShopProfileMediaVO> sanitizeMedia(List<ShopProfileVO.ShopProfileMediaVO> media) {
        List<ShopProfileVO.ShopProfileMediaVO> images = new ArrayList<>();
        if (media == null) {
            return images;
        }
        for (ShopProfileVO.ShopProfileMediaVO item : media) {
            if (item == null) {
                continue;
            }
            String type = StringUtils.trimToEmpty(item.getType());
            String url = StringUtils.trimToEmpty(item.getUrl());
            if (!"image".equals(type) || StringUtils.isBlank(url)) {
                continue;
            }
            images.add(imageItem(
                    StringUtils.defaultIfBlank(item.getId(), "media" + (images.size() + 1)),
                    url));
            if (images.size() >= MAX_MEDIA_IMAGES) {
                break;
            }
        }
        return images;
    }

    private String serializeImages(List<ShopProfileVO.ShopProfileMediaVO> images) {
        return JSON.toJSONString(images == null ? Collections.emptyList() : images);
    }

    /** 用户端 UI：图片 + 未满时追加一个 add 上传位 */
    private List<ShopProfileVO.ShopProfileMediaVO> padMediaForUi(List<ShopProfileVO.ShopProfileMediaVO> images) {
        List<ShopProfileVO.ShopProfileMediaVO> list = new ArrayList<>();
        if (images != null) {
            list.addAll(images);
        }
        if (list.size() < MAX_MEDIA_IMAGES) {
            ShopProfileVO.ShopProfileMediaVO add = new ShopProfileVO.ShopProfileMediaVO();
            add.setId("media-add");
            add.setType("add");
            add.setUrl("");
            list.add(add);
        }
        return list;
    }

    private ShopProfileVO.ShopProfileMediaVO imageItem(String id, String url) {
        ShopProfileVO.ShopProfileMediaVO item = new ShopProfileVO.ShopProfileMediaVO();
        item.setId(id);
        item.setType("image");
        item.setUrl(url);
        return item;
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
