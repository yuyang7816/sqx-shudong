package com.sqx.modules.soulmate.review.util;

/**
 * 评价等级工具（对齐 uniapp 评价中心筛选：好评 4-5 星，中评 3 星）
 */
public final class ReviewLevelUtil {

    private ReviewLevelUtil() {
    }

    public static String resolveLevel(Integer score) {
        if (score == null) {
            return "medium";
        }
        if (score >= 4) {
            return "good";
        }
        if (score == 3) {
            return "medium";
        }
        return "medium";
    }

    public static boolean isGood(Integer score) {
        return score != null && score >= 4;
    }

    public static boolean isMedium(Integer score) {
        return score != null && score == 3;
    }
}
