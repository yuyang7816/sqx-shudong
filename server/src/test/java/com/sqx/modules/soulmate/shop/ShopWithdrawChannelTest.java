package com.sqx.modules.soulmate.shop;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * 店员提现渠道映射单元测试
 */
public class ShopWithdrawChannelTest {

    @Test
    public void mapWechatChannel() {
        Assertions.assertEquals(Integer.valueOf(2), ShopWithdrawChannelUtil.toClassify("wechat"));
        Assertions.assertTrue(ShopWithdrawChannelUtil.isSupported("wechat"));
    }

    @Test
    public void mapAlipayChannel() {
        Assertions.assertEquals(Integer.valueOf(1), ShopWithdrawChannelUtil.toClassify("alipay"));
        Assertions.assertTrue(ShopWithdrawChannelUtil.isSupported("alipay"));
    }

    @Test
    public void bankChannelUnsupported() {
        Assertions.assertFalse(ShopWithdrawChannelUtil.isSupported("bank"));
    }
}
