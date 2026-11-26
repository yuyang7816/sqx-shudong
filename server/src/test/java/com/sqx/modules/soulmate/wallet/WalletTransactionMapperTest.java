package com.sqx.modules.soulmate.wallet;

import com.sqx.modules.app.entity.UserMoneyDetails;
import com.sqx.modules.soulmate.wallet.constant.WalletBizType;
import com.sqx.modules.soulmate.wallet.util.WalletTransactionMapper;
import com.sqx.modules.soulmate.wallet.vo.WalletTransactionVO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

public class WalletTransactionMapperTest {

    @Test
    public void mapsSoulmateConsumeDetail() {
        UserMoneyDetails detail = new UserMoneyDetails();
        detail.setId(100L);
        detail.setTitle("盲盒下单·树洞");
        detail.setType(2);
        detail.setClassify(WalletBizType.CLASSIFY_CONSUME);
        detail.setMoney(new BigDecimal("48"));
        detail.setCreateTime("2026-06-05 21:08:00");
        detail.setContent("{\"link\":\"order\",\"orderId\":\"SD202606090001\",\"sub\":\"SD202606090001\"}");

        WalletTransactionVO vo = WalletTransactionMapper.toVo(detail);
        Assertions.assertEquals("consume", vo.getType());
        Assertions.assertEquals(-48, vo.getCoins());
        Assertions.assertEquals("order", vo.getLink());
        Assertions.assertEquals("SD202606090001", vo.getOrderId());
    }

    @Test
    public void mapsLegacyRechargeAsIncome() {
        UserMoneyDetails detail = new UserMoneyDetails();
        detail.setId(1L);
        detail.setTitle("微信充值");
        detail.setType(1);
        detail.setMoney(new BigDecimal("100"));
        detail.setCreateTime("2026-06-01 09:15:00");

        WalletTransactionVO vo = WalletTransactionMapper.toVo(detail);
        Assertions.assertEquals("recharge", vo.getType());
        Assertions.assertEquals(100, vo.getCoins());
        Assertions.assertEquals("recharge", vo.getLink());
    }
}
