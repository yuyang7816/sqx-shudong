package com.sqx.modules.soulmate.application;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.regex.Pattern;

/**
 * 申请/反馈业务编号格式校验
 */
public class ApplicationNoFormatTest {

    private static final Pattern STAFF_APPLY_NO = Pattern.compile("^SA\\d{14}\\d{4}$");
    private static final Pattern PARTNER_APPLY_NO = Pattern.compile("^PA\\d{14}\\d{4}$");
    private static final Pattern FEEDBACK_NO = Pattern.compile("^FB\\d{14}\\d{4}$");

    @Test
    public void staffApplyNoMatchesExpectedPattern() {
        Assertions.assertTrue(STAFF_APPLY_NO.matcher("SA202608111430000001").matches());
        Assertions.assertFalse(STAFF_APPLY_NO.matcher("PA202608111430000001").matches());
    }

    @Test
    public void partnerApplyNoMatchesExpectedPattern() {
        Assertions.assertTrue(PARTNER_APPLY_NO.matcher("PA202608111430000001").matches());
    }

    @Test
    public void feedbackNoMatchesExpectedPattern() {
        Assertions.assertTrue(FEEDBACK_NO.matcher("FB202608111430000001").matches());
    }
}
