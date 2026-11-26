package com.sqx.modules.soulmate.common.util;

/**
 * Soulmate 用户字段解析工具
 */
public final class SoulmateUserHelper {

    private SoulmateUserHelper() {
    }

    /** 解析用户金币余额（tb_user 扩展字段可能为空） */
    public static int parseCoinBalance(String money) {
        if (money == null || money.trim().isEmpty()) {
            return 0;
        }
        try {
            return (int) Math.floor(Double.parseDouble(money.trim()));
        } catch (NumberFormatException ex) {
            return 0;
        }
    }
}
