package com.sqx.modules.soulmate.staff.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sqx.modules.app.dao.UserFollowDao;
import com.sqx.modules.app.entity.UserFollow;
import com.sqx.modules.app.service.UserBrowseService;
import com.sqx.modules.gift.dao.GiftDao;
import com.sqx.modules.gift.entity.Gift;
import com.sqx.modules.soulmate.auth.dao.SoulmateStaffProfileDao;
import com.sqx.modules.soulmate.auth.entity.SoulmateStaffProfileEntity;
import com.sqx.modules.soulmate.common.exception.SoulmateBizException;
import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.shop.catalog.service.SoulmateServiceCatalogService;
import com.sqx.modules.soulmate.shop.catalog.vo.ServiceCatalogVO;
import com.sqx.modules.soulmate.staff.dao.SoulmateStaffQueryDao;
import com.sqx.modules.soulmate.staff.dto.StaffQueryParam;
import com.sqx.modules.soulmate.staff.dto.StaffQueryRow;
import com.sqx.modules.soulmate.staff.service.SoulmateStaffService;
import com.sqx.modules.soulmate.staff.util.StaffFilterUtil;
import com.sqx.modules.soulmate.staff.vo.StaffAccessVO;
import com.sqx.modules.soulmate.staff.vo.StaffDetailVO;
import com.sqx.modules.soulmate.staff.vo.StaffGiftVO;
import com.sqx.modules.soulmate.staff.vo.StaffListVO;
import com.sqx.modules.soulmate.staff.vo.StaffPriceItemVO;
import com.sqx.modules.soulmate.staff.vo.StaffRankItemVO;
import com.sqx.modules.soulmate.staff.vo.StaffServiceTagVO;
import com.sqx.modules.soulmate.tip.service.SoulmateTipAmountService;
import org.apache.commons.lang.StringUtils;
import org.apache.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SoulmateStaffServiceImpl implements SoulmateStaffService {

    private static final String STAFF_STATUS_ACTIVE = "active";

    private static final String[][] TAG_PRESETS = {
            {"#F0EBFF", "#7A59FF"},
            {"#FFF0F5", "#FF6B9D"},
            {"#EEF4FF", "#4A90E2"},
            {"#F5F0FF", "#9B7FFF"},
            {"#FFF4E8", "#FF9500"}
    };

    @Autowired
    private SoulmateStaffQueryDao staffQueryDao;
    @Autowired
    private SoulmateStaffProfileDao staffProfileDao;
    @Autowired
    private SoulmateServiceCatalogService serviceCatalogService;
    @Autowired
    private GiftDao giftDao;
    @Autowired
    private UserFollowDao userFollowDao;
    @Autowired
    private SoulmateTipAmountService tipAmountService;
    @Autowired
    private UserBrowseService userBrowseService;

    @Override
    public PageVo<StaffListVO> listStaff(StaffQueryParam param, Long currentUserId) {
        StaffQueryParam query = param != null ? param : new StaffQueryParam();
        int page = query.getPage() != null && query.getPage() > 0 ? query.getPage() : 1;
        int limit = query.getLimit() != null && query.getLimit() > 0 ? query.getLimit() : 20;

        List<StaffQueryRow> rows = staffQueryDao.selectActiveStaffRows();
        Set<String> favoriteStaffNos = loadFavoriteStaffNos(currentUserId);

        List<StaffListVO> filtered = new ArrayList<>();
        for (StaffQueryRow row : rows) {
            if (!passesFilter(row, query)) {
                continue;
            }
            filtered.add(toListVo(row, favoriteStaffNos.contains(row.getStaffNo())));
        }

        int from = Math.min((page - 1) * limit, filtered.size());
        int to = Math.min(from + limit, filtered.size());
        List<StaffListVO> pageList = filtered.subList(from, to);

        PageVo<StaffListVO> pageVo = new PageVo<>();
        pageVo.setPage(page);
        pageVo.setLimit(limit);
        pageVo.setTotal(filtered.size());
        pageVo.setList(pageList);
        return pageVo;
    }

    @Override
    public StaffDetailVO getStaffDetail(String staffId, Long currentUserId) {
        if (StringUtils.isBlank(staffId)) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "店员编号不能为空");
        }
        StaffQueryRow row = staffQueryDao.selectByStaffNo(staffId.trim());
        if (row == null) {
            throw new SoulmateBizException(HttpStatus.SC_NOT_FOUND, "店员不存在");
        }
        boolean favorited = isFavorited(currentUserId, row.getStaffNo(), row.getUserId());
        recordStaffVisitor(row.getUserId(), currentUserId);
        return toDetailVo(row, favorited);
    }

    private void recordStaffVisitor(Long staffUserId, Long viewerUserId) {
        if (staffUserId == null || viewerUserId == null) {
            return;
        }
        try {
            userBrowseService.addVisitor(staffUserId, viewerUserId);
        } catch (Exception ignored) {
            // 访客统计失败不影响详情返回
        }
    }

    @Override
    public List<StaffRankItemVO> rankStaff(String rankType) {
        String gender = normalizeRankType(rankType);
        List<StaffQueryRow> candidates = staffQueryDao.selectRankCandidates(gender);
        List<StaffRankItemVO> top3 = new ArrayList<>();
        for (int i = 0; i < Math.min(3, candidates.size()); i++) {
            StaffQueryRow row = candidates.get(i);
            StaffRankItemVO item = new StaffRankItemVO();
            item.setRank(i + 1);
            item.setId(row.getStaffNo());
            item.setName(StringUtils.defaultIfBlank(row.getDisplayName(), row.getUserName()));
            item.setAvatar(row.getAvatar());
            top3.add(item);
        }
        return StaffFilterUtil.toPodiumOrder(top3);
    }

    @Override
    public StaffAccessVO getStaffAccess(Long userId) {
        StaffAccessVO vo = new StaffAccessVO();
        vo.setShopAccess(false);
        if (userId == null) {
            return vo;
        }
        SoulmateStaffProfileEntity profile = staffProfileDao.selectOne(new QueryWrapper<SoulmateStaffProfileEntity>()
                .eq("user_id", userId)
                .eq("status", STAFF_STATUS_ACTIVE)
                .last("LIMIT 1"));
        vo.setShopAccess(profile != null);
        return vo;
    }

    private boolean passesFilter(StaffQueryRow row, StaffQueryParam param) {
        if (Boolean.TRUE.equals(param.getOnlineOnly()) && !isAcceptingOnline(row)) {
            return false;
        }
        if (!StaffFilterUtil.matchGender(row.getUserSex(), param.getGender())) {
            return false;
        }
        if (!StaffFilterUtil.matchZodiac(row.getHoroscope(), param.getZodiac())) {
            return false;
        }
        if (!StaffFilterUtil.matchRegion(row.getRegion(), param.getRegion())) {
            return false;
        }
        if (!matchStaffService(row, param.getService())) {
            return false;
        }
        List<String> tags = StaffFilterUtil.parseStringList(row.getTags());
        return StaffFilterUtil.matchKeyword(row.getDisplayName(), tags, param.getKeyword());
    }

    /** 服务筛选项走服务目录开启态，兼容旧 services_json */
    private boolean matchStaffService(StaffQueryRow row, String serviceFilter) {
        if (StringUtils.isBlank(serviceFilter) || "all".equalsIgnoreCase(serviceFilter)) {
            return true;
        }
        List<ServiceCatalogVO> enabled = serviceCatalogService.listPublic(row.getStaffNo());
        if (enabled != null) {
            for (ServiceCatalogVO svc : enabled) {
                if (svc != null && StaffFilterUtil.matchServiceCatalog(
                        svc.getServiceKey(), svc.getName(), svc.getId(), serviceFilter)) {
                    return true;
                }
            }
        }
        return StaffFilterUtil.matchService(
                StaffFilterUtil.parseStringList(row.getServicesJson()), serviceFilter);
    }

    private StaffListVO toListVo(StaffQueryRow row, boolean favorited) {
        StaffListVO vo = new StaffListVO();
        vo.setId(row.getStaffNo());
        vo.setName(row.getDisplayName());
        vo.setDisplayName(row.getDisplayName());
        vo.setAge(row.getUserAge());
        vo.setGender(StaffFilterUtil.genderLabel(row.getUserSex()));
        vo.setZodiac(row.getHoroscope());
        vo.setRegion(row.getRegion());
        vo.setServices(StaffFilterUtil.parseStringList(row.getServicesJson()));
        vo.setAvatar(row.getAvatar());
        vo.setBadge(StringUtils.defaultIfBlank(row.getBadge(), "金牌"));
        List<String> tags = StaffFilterUtil.parseStringList(row.getTags());
        vo.setTags(tags);
        // 风格标签与个人标签同源时不再重复下发，避免列表双行同标签
        vo.setStyleTags(Collections.emptyList());
        vo.setQuote(resolveQuote(row));
        vo.setPrice(resolveStartPrice(row.getStaffNo()));
        vo.setOnline(isAcceptingOnline(row));
        vo.setLiked(favorited);
        vo.setFavorite(favorited);
        return vo;
    }

    private StaffDetailVO toDetailVo(StaffQueryRow row, boolean favorited) {
        StaffDetailVO vo = new StaffDetailVO();
        vo.setId(row.getStaffNo());
        vo.setStaffName(row.getDisplayName());
        vo.setName(row.getDisplayName());
        vo.setDisplayName(row.getDisplayName());
        vo.setAge(row.getUserAge());
        vo.setZodiac(StaffFilterUtil.zodiacLabel(row.getHoroscope()));
        vo.setCity(row.getRegion());
        vo.setGender(row.getUserSex() != null && row.getUserSex() == 1 ? "male" : "female");
        vo.setOnline(isAcceptingOnline(row));
        vo.setAvatar(row.getAvatar());
        vo.setBadge(StringUtils.defaultIfBlank(row.getBadge(), "金牌店员"));
        List<String> gallery = parseGallery(row.getMediaJson());
        if (gallery.isEmpty() && StringUtils.isNotBlank(row.getAvatar())) {
            gallery = Collections.singletonList(row.getAvatar().trim());
        }
        vo.setGallery(gallery);
        vo.setCover(gallery.isEmpty() ? StringUtils.defaultIfBlank(row.getAvatar(), "") : gallery.get(0));
        vo.setQuote(resolveQuote(row));
        vo.setServiceTags(buildServiceTags(StaffFilterUtil.parseStringList(row.getTags())));
        vo.setPriceList(buildPriceList(row.getStaffNo()));
        vo.setTipGifts(listTipGifts());
        vo.setTipAmounts(tipAmountService.listActiveCoins());
        vo.setFavorite(favorited);
        return vo;
    }

    /**
     * 用户端「在线」以接单为准（关接单即离线）；兼容仅有 online_status 的旧数据。
     */
    private static boolean isAcceptingOnline(StaffQueryRow row) {
        if (row == null) {
            return false;
        }
        if (row.getAcceptOrder() != null) {
            return row.getAcceptOrder() == 1;
        }
        return row.getOnlineStatus() != null && row.getOnlineStatus() == 1;
    }

    /**
     * 解析 media_json：兼容 URL 字符串数组与 {id,type,url}，主图在前，最多 6 张。
     */
    private List<String> parseGallery(String mediaJson) {
        if (StringUtils.isBlank(mediaJson) || "[]".equals(mediaJson.trim())) {
            return new ArrayList<>();
        }
        try {
            JSONArray arr = JSON.parseArray(mediaJson);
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
                if (images.size() >= 6) {
                    break;
                }
            }
            return images;
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private List<StaffServiceTagVO> buildServiceTags(List<String> tags) {
        List<StaffServiceTagVO> list = new ArrayList<>();
        for (int i = 0; i < tags.size(); i++) {
            StaffServiceTagVO tag = new StaffServiceTagVO();
            tag.setLabel(tags.get(i));
            tag.setBg(TAG_PRESETS[i % TAG_PRESETS.length][0]);
            tag.setColor(TAG_PRESETS[i % TAG_PRESETS.length][1]);
            list.add(tag);
        }
        return list;
    }

    private List<StaffPriceItemVO> buildPriceList(String staffNo) {
        if (StringUtils.isBlank(staffNo)) {
            return Collections.emptyList();
        }
        List<ServiceCatalogVO> services = serviceCatalogService.listPublic(staffNo);
        List<StaffPriceItemVO> list = new ArrayList<>();
        for (ServiceCatalogVO svc : services) {
            StaffPriceItemVO item = new StaffPriceItemVO();
            item.setId(String.valueOf(svc.getId()));
            item.setName(svc.getName());
            item.setIconUrl(StringUtils.defaultString(svc.getIconUrl()));
            item.setDesc("");
            item.setPrice(svc.getStartPrice() != null ? svc.getStartPrice().intValue() : 0);
            list.add(item);
        }
        return list;
    }

    private List<StaffGiftVO> listTipGifts() {
        List<Gift> gifts = giftDao.selectList(new QueryWrapper<Gift>()
                .eq("status", 1)
                .orderByAsc("sort"));
        List<StaffGiftVO> list = new ArrayList<>();
        if (gifts == null || gifts.isEmpty()) {
            return list;
        }
        for (Gift gift : gifts) {
            StaffGiftVO vo = new StaffGiftVO();
            vo.setId(String.valueOf(gift.getGiftId()));
            vo.setName(gift.getGiftName());
            if (gift.getGiftMoney() != null) {
                vo.setCoins(gift.getGiftMoney().intValue());
                vo.setPrice(gift.getGiftMoney().toPlainString());
            }
            vo.setCat(StringUtils.defaultString(gift.getGiftCat()));
            vo.setImage(gift.getGiftImg());
            list.add(vo);
        }
        return list;
    }

    private String resolveStartPrice(String staffNo) {
        List<StaffPriceItemVO> prices = buildPriceList(staffNo);
        if (prices.isEmpty()) {
            return "0";
        }
        int min = prices.stream().map(StaffPriceItemVO::getPrice).min(Integer::compareTo).orElse(0);
        return String.valueOf(min);
    }

    private String resolveQuote(StaffQueryRow row) {
        if (StringUtils.isNotBlank(row.getQuote())) {
            return row.getQuote();
        }
        return StringUtils.defaultString(row.getSignature());
    }

    private String normalizeRankType(String rankType) {
        if ("male".equalsIgnoreCase(rankType)) {
            return "male";
        }
        return "female";
    }

    private Set<String> loadFavoriteStaffNos(Long userId) {
        if (userId == null) {
            return Collections.emptySet();
        }
        List<UserFollow> follows = userFollowDao.selectList(new QueryWrapper<UserFollow>()
                .eq("user_id", userId));
        if (follows == null || follows.isEmpty()) {
            return Collections.emptySet();
        }
        return follows.stream()
                .map(UserFollow::getStaffNo)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toCollection(HashSet::new));
    }

    private boolean isFavorited(Long userId, String staffNo, Long staffUserId) {
        if (userId == null) {
            return false;
        }
        if (staffUserId != null) {
            UserFollow byUser = userFollowDao.selectOne(new QueryWrapper<UserFollow>()
                    .eq("user_id", userId)
                    .eq("follow_user_id", staffUserId)
                    .last("LIMIT 1"));
            if (byUser != null) {
                return true;
            }
        }
        if (StringUtils.isNotBlank(staffNo)) {
            UserFollow byStaffNo = userFollowDao.selectOne(new QueryWrapper<UserFollow>()
                    .eq("user_id", userId)
                    .eq("staff_no", staffNo.trim())
                    .last("LIMIT 1"));
            return byStaffNo != null;
        }
        return false;
    }
}
