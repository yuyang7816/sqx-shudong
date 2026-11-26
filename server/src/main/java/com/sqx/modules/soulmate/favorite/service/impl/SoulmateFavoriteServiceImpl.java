package com.sqx.modules.soulmate.favorite.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.modules.app.dao.UserFollowDao;
import com.sqx.modules.app.entity.UserFollow;
import com.sqx.modules.soulmate.auth.dao.SoulmateStaffProfileDao;
import com.sqx.modules.soulmate.auth.entity.SoulmateStaffProfileEntity;
import com.sqx.modules.soulmate.common.exception.SoulmateBizException;
import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.favorite.dto.FavoriteToggleRequest;
import com.sqx.modules.soulmate.favorite.service.SoulmateFavoriteService;
import com.sqx.modules.soulmate.favorite.vo.FavoriteTagVO;
import com.sqx.modules.soulmate.favorite.vo.FavoriteToggleResultVO;
import com.sqx.modules.soulmate.favorite.vo.FavoriteVO;
import com.sqx.modules.soulmate.staff.dao.SoulmateStaffQueryDao;
import com.sqx.modules.soulmate.staff.dto.StaffQueryRow;
import com.sqx.modules.soulmate.staff.util.StaffFilterUtil;
import org.apache.commons.lang.StringUtils;
import org.apache.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class SoulmateFavoriteServiceImpl implements SoulmateFavoriteService {

    private static final String[] TAG_TYPES = {"purple", "blue", "tan", "purple"};

    @Autowired
    private UserFollowDao userFollowDao;
    @Autowired
    private SoulmateStaffQueryDao staffQueryDao;
    @Autowired
    private SoulmateStaffProfileDao staffProfileDao;

    @Override
    public PageVo<FavoriteVO> listFavorites(Long userId, int page, int limit) {
        Page<UserFollow> pages = new Page<>(page, limit);
        IPage<UserFollow> result = userFollowDao.selectPage(pages, new QueryWrapper<UserFollow>()
                .eq("user_id", userId)
                .isNotNull("staff_no")
                .ne("staff_no", "")
                .orderByDesc("create_time"));

        PageVo<FavoriteVO> pageVo = new PageVo<>();
        pageVo.setPage(page);
        pageVo.setLimit(limit);
        pageVo.setTotal(result.getTotal());
        List<FavoriteVO> list = new ArrayList<>();
        for (UserFollow follow : result.getRecords()) {
            list.add(toFavoriteVo(follow));
        }
        pageVo.setList(list);
        return pageVo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FavoriteToggleResultVO toggleFavorite(Long userId, FavoriteToggleRequest request) {
        if (request == null || StringUtils.isBlank(request.getStaffId())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "店员编号不能为空");
        }
        String staffNo = request.getStaffId().trim();
        StaffQueryRow staff = staffQueryDao.selectByStaffNo(staffNo);
        if (staff == null) {
            throw new SoulmateBizException(HttpStatus.SC_NOT_FOUND, "店员不存在");
        }

        UserFollow existing = userFollowDao.selectOne(new QueryWrapper<UserFollow>()
                .eq("user_id", userId)
                .eq("follow_user_id", staff.getUserId())
                .last("LIMIT 1"));

        FavoriteToggleResultVO result = new FavoriteToggleResultVO();
        result.setStaffId(staffNo);

        if (existing != null) {
            userFollowDao.deleteById(existing.getFollowId());
            adjustFavoriteCount(staffNo, -1);
            result.setFavorited(false);
            return result;
        }

        UserFollow follow = new UserFollow();
        follow.setUserId(userId);
        follow.setFollowUserId(staff.getUserId());
        follow.setStaffNo(staffNo);
        follow.setStaffName(staff.getDisplayName());
        follow.setStaffAvatar(staff.getAvatar());
        follow.setStaffQuote(resolveQuote(staff));
        follow.setStaffTagsJson(staff.getTags());
        follow.setStaffOnline(staff.getOnlineStatus());
        follow.setCreateTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        userFollowDao.insert(follow);
        adjustFavoriteCount(staffNo, 1);
        result.setFavorited(true);
        return result;
    }

    private void adjustFavoriteCount(String staffNo, int delta) {
        SoulmateStaffProfileEntity profile = staffProfileDao.selectOne(new QueryWrapper<SoulmateStaffProfileEntity>()
                .eq("staff_no", staffNo)
                .last("LIMIT 1"));
        if (profile == null) {
            return;
        }
        int count = profile.getFavoriteCount() != null ? profile.getFavoriteCount() : 0;
        profile.setFavoriteCount(Math.max(0, count + delta));
        staffProfileDao.updateById(profile);
    }

    private FavoriteVO toFavoriteVo(UserFollow follow) {
        StaffQueryRow live = null;
        if (StringUtils.isNotBlank(follow.getStaffNo())) {
            live = staffQueryDao.selectByStaffNo(follow.getStaffNo().trim());
        }

        FavoriteVO vo = new FavoriteVO();
        vo.setId(follow.getFollowId());
        vo.setStaffId(StringUtils.defaultIfBlank(follow.getStaffNo(), ""));

        String name = live != null
                ? StringUtils.defaultIfBlank(live.getDisplayName(), follow.getStaffName())
                : follow.getStaffName();
        vo.setStaffName(StringUtils.defaultIfBlank(name, "店员"));
        vo.setName(vo.getStaffName());

        String avatar = live != null && StringUtils.isNotBlank(live.getAvatar())
                ? live.getAvatar()
                : follow.getStaffAvatar();
        vo.setAvatar(StringUtils.defaultString(avatar));

        Integer acceptOrder = live != null ? live.getAcceptOrder() : null;
        Integer onlineStatus = live != null ? live.getOnlineStatus() : follow.getStaffOnline();
        boolean online = acceptOrder != null
                ? acceptOrder == 1
                : (onlineStatus != null && onlineStatus == 1);
        vo.setOnline(online);
        vo.setStatusText(online ? "在线" : "离线");

        String badge = resolveBadge(follow.getStaffNo(), live);
        vo.setLevel(badge);
        vo.setLevelType(resolveLevelType(badge));

        String quote = live != null ? resolveQuote(live) : follow.getStaffQuote();
        vo.setQuote(StringUtils.defaultString(quote));

        String tagsJson = live != null && StringUtils.isNotBlank(live.getTags())
                ? live.getTags()
                : follow.getStaffTagsJson();
        vo.setTags(parseFavoriteTags(tagsJson));
        vo.setVariant(StringUtils.isNotBlank(vo.getQuote()) ? "featured" : "normal");
        return vo;
    }

    private String resolveBadge(String staffNo, StaffQueryRow live) {
        if (live != null && StringUtils.isNotBlank(live.getBadge())) {
            return live.getBadge().trim();
        }
        return resolveBadge(staffNo);
    }

    private String resolveBadge(String staffNo) {
        if (StringUtils.isBlank(staffNo)) {
            return "金牌店员";
        }
        SoulmateStaffProfileEntity profile = staffProfileDao.selectOne(new QueryWrapper<SoulmateStaffProfileEntity>()
                .eq("staff_no", staffNo)
                .last("LIMIT 1"));
        if (profile == null || StringUtils.isBlank(profile.getBadge())) {
            return "金牌店员";
        }
        return profile.getBadge().trim();
    }

    private String resolveLevelType(String badge) {
        if (StringUtils.isBlank(badge)) {
            return "gold";
        }
        if (badge.contains("银")) {
            return "silver";
        }
        if (badge.contains("钻石")) {
            return "diamond";
        }
        if (badge.contains("灵动") || badge.contains("新星")) {
            return "vibrant";
        }
        return "gold";
    }

    private List<FavoriteTagVO> parseFavoriteTags(String tagsJson) {
        List<String> tags = StaffFilterUtil.parseStringList(tagsJson);
        List<FavoriteTagVO> list = new ArrayList<>();
        for (int i = 0; i < tags.size() && i < 4; i++) {
            FavoriteTagVO tag = new FavoriteTagVO();
            tag.setLabel(tags.get(i));
            tag.setType(TAG_TYPES[i % TAG_TYPES.length]);
            list.add(tag);
        }
        return list;
    }

    private String resolveQuote(StaffQueryRow staff) {
        if (StringUtils.isNotBlank(staff.getQuote())) {
            return staff.getQuote();
        }
        return StringUtils.defaultString(staff.getSignature());
    }
}
