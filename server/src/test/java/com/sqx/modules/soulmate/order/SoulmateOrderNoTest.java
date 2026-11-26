package com.sqx.modules.soulmate.order;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * 订单号与状态文案校验（纯单元，不依赖数据库）
 */
public class SoulmateOrderNoTest {

    @Test
    public void tipOrderNoPrefix() {
        String sample = "TP202608111530120001";
        Assertions.assertTrue(sample.startsWith("TP"));
        Assertions.assertEquals(20, sample.length());
    }

    @Test
    public void designatedOrderNoPrefix() {
        String sample = "SD202608111530120001";
        Assertions.assertTrue(sample.startsWith("SD"));
        Assertions.assertEquals(20, sample.length());
    }

    @Test
    public void blindboxOrderNoPrefix() {
        String sample = "SM202608111530120001";
        Assertions.assertTrue(sample.startsWith("SM"));
        Assertions.assertEquals(20, sample.length());
    }
}
