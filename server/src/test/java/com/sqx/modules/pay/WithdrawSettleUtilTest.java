package com.sqx.modules.pay;

import com.sqx.modules.pay.util.WithdrawSettleUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

public class WithdrawSettleUtilTest {

    @Test
    public void withdraw20KeepsWalletDeduct20AndPays18() {
        BigDecimal amount = new BigDecimal("20.00");
        BigDecimal fee = WithdrawSettleUtil.calcFee(amount, new BigDecimal("0.1"));
        BigDecimal actual = WithdrawSettleUtil.calcActual(amount, fee);
        Assertions.assertEquals(new BigDecimal("2.00"), fee);
        Assertions.assertEquals(new BigDecimal("18.00"), actual);
    }

    @Test
    public void withdraw10KeepsWalletDeduct10AndPays9() {
        BigDecimal amount = new BigDecimal("10.00");
        BigDecimal fee = WithdrawSettleUtil.calcFee(amount, new BigDecimal("0.1"));
        BigDecimal actual = WithdrawSettleUtil.calcActual(amount, fee);
        Assertions.assertEquals(new BigDecimal("1.00"), fee);
        Assertions.assertEquals(new BigDecimal("9.00"), actual);
    }

    @Test
    public void tinyAmountUsesMinFee() {
        BigDecimal amount = new BigDecimal("0.05");
        BigDecimal fee = WithdrawSettleUtil.calcFee(amount, new BigDecimal("0.1"));
        Assertions.assertEquals(new BigDecimal("0.01"), fee);
        Assertions.assertEquals(new BigDecimal("0.04"), WithdrawSettleUtil.calcActual(amount, fee));
    }
}
