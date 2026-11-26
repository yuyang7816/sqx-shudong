package com.sqx.modules.soulmate.shop.ordersettings.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sqx.modules.common.entity.CommonInfo;
import com.sqx.modules.common.service.CommonInfoService;
import com.sqx.modules.soulmate.auth.dao.SoulmateStaffProfileDao;
import com.sqx.modules.soulmate.auth.entity.SoulmateStaffProfileEntity;
import com.sqx.modules.soulmate.common.exception.SoulmateBizException;
import com.sqx.modules.soulmate.order.dao.SoulmateOrderDao;
import com.sqx.modules.soulmate.order.entity.SoulmateOrderEntity;
import com.sqx.modules.soulmate.shop.ordersettings.dao.SoulmateShopOrderSettingsDao;
import com.sqx.modules.soulmate.shop.ordersettings.dto.UpdateShopOrderSettingsRequest;
import com.sqx.modules.soulmate.shop.ordersettings.entity.SoulmateShopOrderSettingsEntity;
import com.sqx.modules.soulmate.shop.ordersettings.service.SoulmateShopOrderSettingsService;
import com.sqx.modules.soulmate.shop.ordersettings.vo.ShopOrderSettingsVO;
import com.sqx.modules.soulmate.staff.dao.SoulmateStaffQueryDao;
import com.sqx.modules.soulmate.staff.dto.StaffQueryRow;
import com.sqx.modules.soulmate.staff.util.StaffFilterUtil;
import org.apache.commons.lang.StringUtils;
import org.apache.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SoulmateShopOrderSettingsServiceImpl implements SoulmateShopOrderSettingsService {

    private static final Logger log = LoggerFactory.getLogger(SoulmateShopOrderSettingsServiceImpl.class);

    private static final String DEFAULT_TIME_SLOT = "10:00 - 22:00";
    private static final List<Integer> DEFAULT_ORDER_LIMIT_OPTIONS = Arrays.asList(3, 5, 8, 10, 15, 20);

    /** common_info：接单数量上限选项 */
    private static final int COMMON_TYPE_ORDER_LIMIT_OPTIONS = 904;

    private static final String STAFF_STATUS_ACTIVE = "active";
    private static final String TYPE_BLINDBOX = "blindbox";
    private static final String STATUS_PENDING = "pending";
    private static final String STATUS_IN_PROGRESS = "in_progress";

    @Autowired
    private SoulmateShopOrderSettingsDao settingsDao;
    @Autowired
    private SoulmateStaffProfileDao staffProfileDao;
    @Autowired
    private CommonInfoService commonInfoService;
    @Autowired
    private SoulmateOrderDao orderDao;
    @Autowired
    private SoulmateStaffQueryDao staffQueryDao;

    @Override
    public ShopOrderSettingsVO getSettings(SoulmateStaffProfileEntity profile) {
        SoulmateShopOrderSettingsEntity entity = loadOrCreate(profile);
        return toVo(profile, entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ShopOrderSettingsVO updateSettings(SoulmateStaffProfileEntity profile, UpdateShopOrderSettingsRequest request) {
        if (request == null) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "请求体不能为空");
        }
        SoulmateShopOrderSettingsEntity entity = loadOrCreate(profile);
        Set<Integer> limitOptions = new HashSet<>(resolveOrderLimitOptions());

        if (request.getAcceptOrder() != null) {
            int accept = Boolean.TRUE.equals(request.getAcceptOrder()) ? 1 : 0;
            SoulmateStaffProfileEntity profileUpdate = new SoulmateStaffProfileEntity();
            profileUpdate.setId(profile.getId());
            profileUpdate.setAcceptOrder(accept);
            profileUpdate.setOnlineStatus(accept);
            profileUpdate.setUpdatedAt(new Date());
            staffProfileDao.updateById(profileUpdate);
            profile.setAcceptOrder(accept);
            profile.setOnlineStatus(accept);
        }
        if (request.getAutoAccept() != null) {
            entity.setAutoAccept(Boolean.TRUE.equals(request.getAutoAccept()) ? 1 : 0);
        }
        if (request.getOrderLimit() != null) {
            if (!limitOptions.contains(request.getOrderLimit())) {
                throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "接单数量上限不在可选范围，请联系管理员配置");
            }
            entity.setOrderLimit(request.getOrderLimit());
        }
        if (StringUtils.isNotBlank(request.getTimeSlot())) {
            entity.setTimeSlot(normalizeTimeSlot(request.getTimeSlot()));
        }
        if (request.getKeywords() != null) {
            String keywords = request.getKeywords().trim();
            if (keywords.length() > 120) {
                throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "拒单关键词不能超过 120 字");
            }
            entity.setKeywords(keywords);
        }
        if (request.getSoundNotify() != null) {
            entity.setSoundNotify(Boolean.TRUE.equals(request.getSoundNotify()) ? 1 : 0);
        }
        if (request.getVibrateNotify() != null) {
            entity.setVibrateNotify(Boolean.TRUE.equals(request.getVibrateNotify()) ? 1 : 0);
        }
        entity.setUpdatedAt(new Date());
        settingsDao.updateById(entity);
        return toVo(profile, entity);
    }

    @Override
    public List<Integer> resolveOrderLimitOptions() {
        CommonInfo info = commonInfoService.findOne(COMMON_TYPE_ORDER_LIMIT_OPTIONS);
        if (info == null || StringUtils.isBlank(info.getValue())) {
            return new ArrayList<>(DEFAULT_ORDER_LIMIT_OPTIONS);
        }
        List<Integer> list = new ArrayList<>();
        for (String part : info.getValue().split("[,，\\s]+")) {
            if (StringUtils.isBlank(part)) {
                continue;
            }
            try {
                int n = Integer.parseInt(part.trim());
                if (n > 0 && !list.contains(n)) {
                    list.add(n);
                }
            } catch (NumberFormatException ignored) {
                // skip invalid
            }
        }
        if (list.isEmpty()) {
            return new ArrayList<>(DEFAULT_ORDER_LIMIT_OPTIONS);
        }
        Collections.sort(list);
        return list;
    }

    @Override
    public List<String> resolveTimeSlotOptions() {
        // 时段由店员自行设置，不再提供管理端预设选项
        return Collections.emptyList();
    }

    @Override
    public SoulmateShopOrderSettingsEntity loadOrCreate(SoulmateStaffProfileEntity profile) {
        SoulmateShopOrderSettingsEntity entity = settingsDao.selectOne(new QueryWrapper<SoulmateShopOrderSettingsEntity>()
                .eq("staff_no", profile.getStaffNo())
                .last("LIMIT 1"));
        if (entity != null) {
            return entity;
        }
        entity = new SoulmateShopOrderSettingsEntity();
        entity.setStaffNo(profile.getStaffNo());
        entity.setUserId(profile.getUserId());
        entity.setAutoAccept(1);
        List<Integer> limits = resolveOrderLimitOptions();
        entity.setOrderLimit(limits.contains(5) ? 5 : limits.get(0));
        entity.setTimeSlot(DEFAULT_TIME_SLOT);
        entity.setKeywords("");
        entity.setSoundNotify(1);
        entity.setVibrateNotify(0);
        entity.setUpdatedAt(new Date());
        settingsDao.insert(entity);
        return entity;
    }

    @Override
    public void assertCanAccept(SoulmateStaffProfileEntity profile, SoulmateShopOrderSettingsEntity settings) {
        if (profile == null || profile.getAcceptOrder() == null || profile.getAcceptOrder() != 1) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "请先开启接单开关");
        }
        String slot = settings != null ? settings.getTimeSlot() : DEFAULT_TIME_SLOT;
        if (!isWithinTimeSlot(slot)) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "当前不在接单时段（" + slot + "）");
        }
        int limit = settings != null && settings.getOrderLimit() != null ? settings.getOrderLimit() : 5;
        int today = countTodayAccepted(profile.getStaffNo());
        if (today >= limit) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "今日接单已达上限（" + limit + "单）");
        }
    }

    @Override
    public int countTodayAccepted(String staffNo) {
        if (StringUtils.isBlank(staffNo)) {
            return 0;
        }
        Date start = startOfToday();
        Date end = endOfToday();
        Integer count = orderDao.selectCount(new QueryWrapper<SoulmateOrderEntity>()
                .eq("staff_no", staffNo)
                .isNotNull("accepted_at")
                .ge("accepted_at", start)
                .lt("accepted_at", end));
        return count == null ? 0 : count;
    }

    @Override
    public boolean isWithinTimeSlot(String timeSlot) {
        String slot = StringUtils.defaultIfBlank(timeSlot, DEFAULT_TIME_SLOT).trim();
        String[] parts = slot.split("-");
        if (parts.length != 2) {
            return true;
        }
        String startText = parts[0].trim();
        String endText = parts[1].trim();
        int now = currentMinutesOfDay();
        int start = parseMinutesOfDay(startText);
        int end = parseMinutesOfDay(endText);
        if (start < 0 || end < 0) {
            return true;
        }
        // 00:00 - 24:00 全天
        if (end >= 24 * 60) {
            end = 24 * 60;
        }
        if (start == end) {
            return true;
        }
        if (start < end) {
            return now >= start && now < end;
        }
        // 跨午夜：如 22:00 - 06:00
        return now >= start || now < end;
    }

    @Override
    public boolean hitRejectKeywords(String keywords, String message) {
        if (StringUtils.isBlank(keywords) || StringUtils.isBlank(message)) {
            return false;
        }
        String text = message.toLowerCase(Locale.ROOT);
        for (String raw : keywords.split("[,，、\\s]+")) {
            String word = StringUtils.trimToEmpty(raw).toLowerCase(Locale.ROOT);
            if (word.length() > 0 && text.contains(word)) {
                return true;
            }
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean tryAutoAcceptBlindbox(SoulmateOrderEntity order) {
        if (order == null || !TYPE_BLINDBOX.equals(order.getOrderType())) {
            return false;
        }
        if (!STATUS_PENDING.equals(order.getStatus()) || StringUtils.isNotBlank(order.getStaffNo())) {
            return false;
        }
        // 重新加锁读取，避免并发双接
        SoulmateOrderEntity locked = orderDao.selectById(order.getId());
        if (locked == null || !STATUS_PENDING.equals(locked.getStatus()) || StringUtils.isNotBlank(locked.getStaffNo())) {
            return false;
        }

        List<SoulmateStaffProfileEntity> profiles = staffProfileDao.selectList(new QueryWrapper<SoulmateStaffProfileEntity>()
                .eq("status", STAFF_STATUS_ACTIVE)
                .eq("accept_order", 1));
        if (profiles == null || profiles.isEmpty()) {
            return false;
        }

        List<Candidate> candidates = new ArrayList<>();
        for (SoulmateStaffProfileEntity profile : profiles) {
            SoulmateShopOrderSettingsEntity settings = loadOrCreate(profile);
            if (settings.getAutoAccept() == null || settings.getAutoAccept() != 1) {
                continue;
            }
            try {
                assertCanAccept(profile, settings);
            } catch (SoulmateBizException e) {
                continue;
            }
            if (hitRejectKeywords(settings.getKeywords(), locked.getMessage())) {
                continue;
            }
            if (!matchBlindboxPreference(profile, locked)) {
                continue;
            }
            int today = countTodayAccepted(profile.getStaffNo());
            candidates.add(new Candidate(profile, today));
        }
        if (candidates.isEmpty()) {
            return false;
        }
        // 优先今日接单少的，同量随机
        candidates.sort(Comparator.comparingInt(c -> c.todayCount));
        int min = candidates.get(0).todayCount;
        List<Candidate> top = candidates.stream().filter(c -> c.todayCount == min).collect(Collectors.toList());
        Candidate pick = top.get(new Random().nextInt(top.size()));

        Date now = new Date();
        locked.setStaffNo(pick.profile.getStaffNo());
        locked.setStaffName(StringUtils.defaultIfBlank(pick.profile.getDisplayName(), pick.profile.getStaffNo()));
        locked.setStatus(STATUS_IN_PROGRESS);
        locked.setAcceptedAt(now);
        locked.setUpdatedAt(now);
        orderDao.updateById(locked);
        order.setStaffNo(locked.getStaffNo());
        order.setStaffName(locked.getStaffName());
        order.setStatus(locked.getStatus());
        order.setAcceptedAt(locked.getAcceptedAt());
        order.setUpdatedAt(locked.getUpdatedAt());
        log.info("盲盒自动接单 orderNo={} staffNo={}", locked.getOrderNo(), locked.getStaffNo());
        return true;
    }

    private boolean matchBlindboxPreference(SoulmateStaffProfileEntity profile, SoulmateOrderEntity order) {
        StaffQueryRow row = staffQueryDao.selectByStaffNo(profile.getStaffNo());
        if (row == null) {
            return false;
        }
        String gender = StringUtils.defaultString(order.getGender());
        // 兼容 gender 存 label（男/女）或 key（1/2/male/female）
        String genderFilter = normalizeGenderFilter(gender);
        if (!StaffFilterUtil.matchGender(row.getUserSex(), genderFilter)) {
            return false;
        }
        String level = StringUtils.trimToEmpty(order.getLevel());
        if (StringUtils.isNotBlank(level) && !"不限".equals(level) && !"all".equalsIgnoreCase(level)) {
            String badge = StringUtils.defaultString(row.getBadge());
            if (!badge.contains(level) && !level.equals(badge)) {
                return false;
            }
        }
        // excludeStaff=1 表示排除最近服务过该用户的店员（前端约定）
        if ("1".equals(StringUtils.trimToEmpty(order.getExcludeStaff())) && order.getUserId() != null) {
            Integer recent = orderDao.selectCount(new QueryWrapper<SoulmateOrderEntity>()
                    .eq("user_id", order.getUserId())
                    .eq("staff_no", profile.getStaffNo())
                    .in("status", STATUS_IN_PROGRESS, "completed")
                    .last("LIMIT 1"));
            if (recent != null && recent > 0) {
                return false;
            }
        }
        return true;
    }

    private String normalizeGenderFilter(String gender) {
        if (StringUtils.isBlank(gender) || "不限".equals(gender) || "all".equalsIgnoreCase(gender)) {
            return "all";
        }
        String g = gender.trim();
        if ("1".equals(g) || "男".equals(g) || "male".equalsIgnoreCase(g)) {
            return "male";
        }
        if ("2".equals(g) || "女".equals(g) || "female".equalsIgnoreCase(g)) {
            return "female";
        }
        return g;
    }

    private ShopOrderSettingsVO toVo(SoulmateStaffProfileEntity profile, SoulmateShopOrderSettingsEntity entity) {
        ShopOrderSettingsVO vo = new ShopOrderSettingsVO();
        vo.setAcceptOrder(profile.getAcceptOrder() != null && profile.getAcceptOrder() == 1);
        vo.setAutoAccept(entity.getAutoAccept() != null && entity.getAutoAccept() == 1);
        vo.setOrderLimit(entity.getOrderLimit() != null ? entity.getOrderLimit() : 5);
        vo.setTimeSlot(StringUtils.defaultIfBlank(entity.getTimeSlot(), DEFAULT_TIME_SLOT));
        vo.setKeywords(StringUtils.defaultString(entity.getKeywords()));
        vo.setSoundNotify(entity.getSoundNotify() != null && entity.getSoundNotify() == 1);
        vo.setVibrateNotify(entity.getVibrateNotify() != null && entity.getVibrateNotify() == 1);
        vo.setOrderLimitOptions(resolveOrderLimitOptions());
        vo.setTimeSlotOptions(Collections.emptyList());
        return vo;
    }

    /** 规范化并校验接单时段，格式：HH:mm - HH:mm（结束可为 24:00） */
    private static String normalizeTimeSlot(String raw) {
        String slot = StringUtils.trimToEmpty(raw);
        String[] parts = slot.split("-");
        if (parts.length != 2) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "接单时段格式错误，请使用「HH:mm - HH:mm」");
        }
        String startText = parts[0].trim();
        String endText = parts[1].trim();
        int start = parseMinutesOfDay(startText);
        int end = parseMinutesOfDay(endText);
        if (start < 0 || end < 0) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "接单时段时间无效，请使用「HH:mm - HH:mm」");
        }
        if (end > 24 * 60) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "接单时段结束时间不能超过 24:00");
        }
        return formatMinutesOfDay(start) + " - " + formatMinutesOfDay(end);
    }

    private static String formatMinutesOfDay(int minutes) {
        if (minutes >= 24 * 60) {
            return "24:00";
        }
        int h = minutes / 60;
        int m = minutes % 60;
        return String.format("%02d:%02d", h, m);
    }

    private static Date startOfToday() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    private static Date endOfToday() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.DAY_OF_MONTH, 1);
        return cal.getTime();
    }

    private static int currentMinutesOfDay() {
        Calendar cal = Calendar.getInstance();
        return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE);
    }

    private static int parseMinutesOfDay(String text) {
        if (StringUtils.isBlank(text)) {
            return -1;
        }
        String t = text.trim();
        if ("24:00".equals(t)) {
            return 24 * 60;
        }
        try {
            Date d = new SimpleDateFormat("HH:mm").parse(t);
            Calendar cal = Calendar.getInstance();
            cal.setTime(d);
            return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE);
        } catch (ParseException e) {
            return -1;
        }
    }

    private static class Candidate {
        private final SoulmateStaffProfileEntity profile;
        private final int todayCount;

        private Candidate(SoulmateStaffProfileEntity profile, int todayCount) {
            this.profile = profile;
            this.todayCount = todayCount;
        }
    }
}
