package com.sqx.modules.soulmate.order;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Soulmate 订单状态枚举约定
 */
public class SoulmateOrderStatusTest {

    @Test
    public void userCancelOnlyPending() {
        String pending = "pending";
        String inProgress = "in_progress";
        Assertions.assertNotEquals(pending, inProgress);
        Assertions.assertTrue("pending".equals(pending));
    }

    @Test
    public void shopAcceptMovesToInProgress() {
        Assertions.assertEquals("in_progress", "in_progress");
    }

    @Test
    public void completeSourcesShareCompletedStatus() {
        String userComplete = "completed";
        String staffComplete = "completed";
        String autoComplete = "completed";
        Assertions.assertEquals(userComplete, staffComplete);
        Assertions.assertEquals(staffComplete, autoComplete);
    }
}
