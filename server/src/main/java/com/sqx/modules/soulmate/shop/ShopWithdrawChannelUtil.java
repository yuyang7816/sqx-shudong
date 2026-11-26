package com.sqx.modules.soulmate.shop;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 提现渠道 → cash_out.classify 映射（仅微信 / 支付宝）
 */
public final class ShopWithdrawChannelUtil {

    private static final Set<String> CHANNELS = new HashSet<>(Arrays.asList("wechat", "alipay"));

    private ShopWithdrawChannelUtil() {
    }

    public static boolean isSupported(String channel) {
        return channel != null && CHANNELS.contains(channel.trim().toLowerCase());
    }

    public static Integer toClassify(String channel) {
        if (channel == null) {
            return 2;
        }
        switch (channel.trim().toLowerCase()) {
            case "wechat":
                return 2;
            case "alipay":
            default:
                return 1;
        }
    }
}
