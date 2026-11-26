package com.sqx.modules.soulmate.review;

import com.sqx.modules.soulmate.review.util.ReviewLevelUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * 评价等级规则（对齐 uniapp 评价中心筛选）
 */
public class ReviewLevelUtilTest {

    @Test
    public void goodLevelForFourAndFiveStars() {
        Assertions.assertEquals("good", ReviewLevelUtil.resolveLevel(4));
        Assertions.assertEquals("good", ReviewLevelUtil.resolveLevel(5));
        Assertions.assertTrue(ReviewLevelUtil.isGood(5));
    }

    @Test
    public void mediumLevelForThreeStars() {
        Assertions.assertEquals("medium", ReviewLevelUtil.resolveLevel(3));
        Assertions.assertTrue(ReviewLevelUtil.isMedium(3));
        Assertions.assertFalse(ReviewLevelUtil.isGood(3));
    }

    @Test
    public void lowScoreStillMarkedMediumForFilter() {
        Assertions.assertEquals("medium", ReviewLevelUtil.resolveLevel(1));
        Assertions.assertEquals("medium", ReviewLevelUtil.resolveLevel(2));
    }
}
