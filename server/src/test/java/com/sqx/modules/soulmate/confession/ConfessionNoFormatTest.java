package com.sqx.modules.soulmate.confession;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.regex.Pattern;

/**
 * 表白业务编号格式校验
 */
public class ConfessionNoFormatTest {

    private static final Pattern CONFESSION_NO = Pattern.compile("^CF\\d{14}\\d{4}$");

    @Test
    public void confessionNoMatchesExpectedPattern() {
        Assertions.assertTrue(CONFESSION_NO.matcher("CF202608111430000001").matches());
        Assertions.assertFalse(CONFESSION_NO.matcher("SD202608111430000001").matches());
    }
}
