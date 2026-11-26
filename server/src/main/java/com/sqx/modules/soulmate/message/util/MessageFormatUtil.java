package com.sqx.modules.soulmate.message.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang.StringUtils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 消息展示文案工具。
 * 日期格式化使用 ThreadLocal&lt;SimpleDateFormat&gt;，避免并发 parse 损坏导致 NumberFormatException。
 */
public final class MessageFormatUtil {

    private static final ThreadLocal<SimpleDateFormat> FULL = ThreadLocal.withInitial(
            () -> new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));
    private static final ThreadLocal<SimpleDateFormat> TIME_ONLY = ThreadLocal.withInitial(
            () -> new SimpleDateFormat("HH:mm"));

    private MessageFormatUtil() {
    }

    public static String nextSessionNo() {
        return "CS" + System.currentTimeMillis() + ThreadLocalRandom.current().nextInt(100, 999);
    }

    public static String nextNotifyNo(String prefix) {
        return prefix + System.currentTimeMillis();
    }

    public static String formatDisplayTime(Date date) {
        if (date == null) {
            return "";
        }
        Calendar now = Calendar.getInstance();
        Calendar target = Calendar.getInstance();
        target.setTime(date);
        if (isSameDay(now, target)) {
            return TIME_ONLY.get().format(date);
        }
        now.add(Calendar.DAY_OF_YEAR, -1);
        if (isSameDay(now, target)) {
            return "昨天";
        }
        now = Calendar.getInstance();
        now.add(Calendar.DAY_OF_YEAR, -2);
        if (isSameDay(now, target)) {
            return "前天";
        }
        now = Calendar.getInstance();
        long days = (now.getTimeInMillis() - target.getTimeInMillis()) / 86400000L;
        if (days >= 3 && days < 7) {
            return days + "天前";
        }
        return new SimpleDateFormat("MM-dd").format(date);
    }

    /**
     * 将 create_time（yyyy-MM-dd HH:mm:ss）格式化为聊天气泡/列表时间。
     * 捕获所有异常（含并发损坏时的 NumberFormatException），避免拖垮 listMessages。
     */
    public static String formatDisplayTime(String createTime) {
        if (StringUtils.isBlank(createTime)) {
            return "";
        }
        String raw = createTime.trim();
        try {
            // 截断毫秒等多余后缀，只取标准 19 位
            String normalized = raw.length() >= 19 ? raw.substring(0, 19) : raw;
            Date date = FULL.get().parse(normalized);
            return formatDisplayTime(date);
        } catch (Exception e) {
            if (raw.length() >= 16) {
                return raw.substring(11, 16);
            }
            return raw;
        }
    }

    /** 解析 create_time 为毫秒时间戳，失败返回 0 */
    public static long parseToMillis(String createTime) {
        if (StringUtils.isBlank(createTime)) {
            return 0L;
        }
        String raw = createTime.trim();
        try {
            String normalized = raw.length() >= 19 ? raw.substring(0, 19) : raw;
            Date date = FULL.get().parse(normalized);
            return date != null ? date.getTime() : 0L;
        } catch (Exception e) {
            return 0L;
        }
    }

    public static String formatFullNow() {
        return FULL.get().format(new Date());
    }

    public static String formatFull(Date date) {
        if (date == null) {
            return "";
        }
        return FULL.get().format(date);
    }

    public static String mapMessageTypeToUi(String legacyType) {
        if (StringUtils.isBlank(legacyType)) {
            return "text";
        }
        switch (legacyType) {
            case "2":
                return "image";
            case "3":
                return "voice";
            case "4":
                return "card";
            default:
                return "text";
        }
    }

    public static String mapUiTypeToLegacy(String uiType) {
        if (StringUtils.isBlank(uiType)) {
            return "1";
        }
        switch (uiType) {
            case "image":
                return "2";
            case "voice":
                return "3";
            case "card":
                return "4";
            default:
                return "1";
        }
    }

    public static String previewFromLegacyType(String legacyType, String content) {
        String ui = mapMessageTypeToUi(legacyType);
        if ("image".equals(ui)) {
            return "[图片]";
        }
        if ("voice".equals(ui)) {
            return "[语音]";
        }
        if ("card".equals(ui)) {
            return "[预约卡片]";
        }
        return humanizePreview(content);
    }

    public static String humanizePreview(String raw) {
        if (StringUtils.isBlank(raw)) {
            return "";
        }
        String text = raw.trim();
        if (!text.startsWith("{")) {
            return text;
        }
        try {
            JSONObject obj = JSON.parseObject(text);
            if (obj == null || obj.isEmpty()) {
                return "您有一条新的系统通知";
            }
            String bizType = StringUtils.defaultString(obj.getString("bizType"));
            String sub = StringUtils.defaultString(obj.getString("sub"));
            String staffName = StringUtils.defaultString(obj.getString("staffName"));

            if ("tip".equalsIgnoreCase(bizType)) {
                if (StringUtils.isNotBlank(staffName) && StringUtils.isNotBlank(sub)) {
                    if (sub.endsWith("金币") || sub.matches("^\\d+金币$")) {
                        return "您已成功打赏「" + staffName + "」" + sub;
                    }
                    return "您已成功送出「" + sub + "」给「" + staffName + "」";
                }
                if (StringUtils.isNotBlank(sub)) {
                    return "您已成功打赏「" + sub + "」";
                }
                return "您有一条打赏通知";
            }
            if ("confession".equalsIgnoreCase(bizType)) {
                return StringUtils.isNotBlank(sub) ? "表白墙消费：" + sub : "表白墙相关通知";
            }
            if ("recharge".equalsIgnoreCase(bizType)) {
                return StringUtils.isNotBlank(sub) ? "充值成功：" + sub : "充值成功";
            }
            if ("refund".equalsIgnoreCase(bizType)) {
                return StringUtils.isNotBlank(sub) ? "退款到账：" + sub : "退款到账";
            }
            if (StringUtils.isNotBlank(sub)) {
                return sub;
            }
            String orderId = obj.getString("orderId");
            if (StringUtils.isNotBlank(orderId)) {
                return "订单" + orderId;
            }
            return "您有一条新的系统通知";
        } catch (Exception e) {
            return text;
        }
    }

    private static boolean isSameDay(Calendar a, Calendar b) {
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR)
                && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR);
    }
}
