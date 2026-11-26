package com.sqx.modules.soulmate.staff.util;

import com.alibaba.fastjson.JSON;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 店员筛选与星座映射工具
 */
public final class StaffFilterUtil {

    private static final Map<String, String> ZODIAC_LABELS = new HashMap<>();

    static {
        ZODIAC_LABELS.put("aries", "白羊座");
        ZODIAC_LABELS.put("taurus", "金牛座");
        ZODIAC_LABELS.put("gemini", "双子座");
        ZODIAC_LABELS.put("cancer", "巨蟹座");
        ZODIAC_LABELS.put("leo", "狮子座");
        ZODIAC_LABELS.put("virgo", "处女座");
        ZODIAC_LABELS.put("libra", "天秤座");
        ZODIAC_LABELS.put("scorpio", "天蝎座");
        ZODIAC_LABELS.put("sagittarius", "射手座");
        ZODIAC_LABELS.put("capricorn", "摩羯座");
        ZODIAC_LABELS.put("aquarius", "水瓶座");
        ZODIAC_LABELS.put("pisces", "双鱼座");
    }

    private StaffFilterUtil() {
    }

    public static String zodiacLabel(String key) {
        if (StringUtils.isBlank(key)) {
            return "";
        }
        return ZODIAC_LABELS.getOrDefault(key.trim().toLowerCase(), key);
    }

    public static String genderLabel(Integer sex) {
        if (sex == null) {
            return "";
        }
        if (sex == 1) {
            return "男";
        }
        if (sex == 2) {
            return "女";
        }
        return "";
    }

    public static boolean matchGender(Integer sex, String genderFilter) {
        if (StringUtils.isBlank(genderFilter) || "all".equalsIgnoreCase(genderFilter)) {
            return true;
        }
        if (sex == null) {
            return false;
        }
        if ("male".equalsIgnoreCase(genderFilter)) {
            return sex == 1;
        }
        if ("female".equalsIgnoreCase(genderFilter)) {
            return sex == 2;
        }
        return true;
    }

    public static boolean matchZodiac(String horoscope, String zodiacFilter) {
        if (StringUtils.isBlank(zodiacFilter) || "all".equalsIgnoreCase(zodiacFilter)) {
            return true;
        }
        String stored = StringUtils.defaultString(horoscope).trim();
        if (StringUtils.isBlank(stored)) {
            return false;
        }
        String filter = zodiacFilter.trim();
        if (filter.equalsIgnoreCase(stored)) {
            return true;
        }
        // 兼容英文 key（aries）与中文文案（白羊座）
        String filterLabel = zodiacLabel(filter);
        String storedLabel = zodiacLabel(stored);
        return filterLabel.equalsIgnoreCase(stored)
                || filter.equalsIgnoreCase(storedLabel)
                || filterLabel.equalsIgnoreCase(storedLabel);
    }

    public static boolean matchRegion(String region, String regionFilter) {
        if (StringUtils.isBlank(regionFilter) || "all".equalsIgnoreCase(regionFilter)) {
            return true;
        }
        return regionFilter.equalsIgnoreCase(StringUtils.defaultString(region));
    }

    public static boolean matchService(List<String> services, String serviceFilter) {
        if (StringUtils.isBlank(serviceFilter) || "all".equalsIgnoreCase(serviceFilter)) {
            return true;
        }
        if (services == null || services.isEmpty()) {
            return false;
        }
        String filter = serviceFilter.trim();
        for (String item : services) {
            if (item != null && filter.equalsIgnoreCase(item.trim())) {
                return true;
            }
        }
        return false;
    }

    /** 是否匹配服务目录项（key / 名称 / id） */
    public static boolean matchServiceCatalog(String serviceKey, String serviceName, Long serviceId, String serviceFilter) {
        if (StringUtils.isBlank(serviceFilter) || "all".equalsIgnoreCase(serviceFilter)) {
            return true;
        }
        String filter = serviceFilter.trim();
        if (StringUtils.isNotBlank(serviceKey) && filter.equalsIgnoreCase(serviceKey.trim())) {
            return true;
        }
        if (StringUtils.isNotBlank(serviceName) && filter.equalsIgnoreCase(serviceName.trim())) {
            return true;
        }
        return serviceId != null && filter.equals(String.valueOf(serviceId));
    }

    public static boolean matchKeyword(String displayName, List<String> tags, String keyword) {
        if (StringUtils.isBlank(keyword)) {
            return true;
        }
        String kw = keyword.trim();
        if (StringUtils.isNotBlank(displayName) && displayName.contains(kw)) {
            return true;
        }
        if (tags != null) {
            for (String tag : tags) {
                if (tag != null && tag.contains(kw)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static List<String> parseStringList(String json) {
        if (StringUtils.isBlank(json)) {
            return Collections.emptyList();
        }
        try {
            List<String> list = JSON.parseArray(json, String.class);
            return list != null ? list : Collections.emptyList();
        } catch (Exception ex) {
            return Collections.emptyList();
        }
    }

    /**
     * 排行榜 podium 顺序：2-1-3
     */
    public static <T> List<T> toPodiumOrder(List<T> rankedTop3) {
        if (rankedTop3 == null || rankedTop3.isEmpty()) {
            return Collections.emptyList();
        }
        List<T> copy = new ArrayList<>(rankedTop3);
        if (copy.size() == 1) {
            return copy;
        }
        if (copy.size() == 2) {
            return copy;
        }
        List<T> podium = new ArrayList<>(3);
        podium.add(copy.get(1));
        podium.add(copy.get(0));
        podium.add(copy.get(2));
        return podium;
    }
}
