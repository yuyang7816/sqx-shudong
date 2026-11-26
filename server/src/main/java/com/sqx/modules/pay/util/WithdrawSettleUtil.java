package com.sqx.modules.pay.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 提现结算：实际到账 = 提现金额 − 手续费。
 */
public final class WithdrawSettleUtil {

    private static final BigDecimal MIN_FEE = new BigDecimal("0.01");

    private WithdrawSettleUtil() {
    }

    public static BigDecimal calcFee(BigDecimal amount, BigDecimal feeRate) {
        BigDecimal apply = amount != null ? amount : BigDecimal.ZERO;
        if (apply.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal rate = feeRate != null ? feeRate : BigDecimal.ZERO;
        if (rate.compareTo(BigDecimal.ZERO) < 0) {
            rate = BigDecimal.ZERO;
        }
        BigDecimal fee = apply.multiply(rate).setScale(2, RoundingMode.HALF_UP);
        if (fee.compareTo(MIN_FEE) < 0) {
            return MIN_FEE;
        }
        return fee;
    }

    public static BigDecimal calcActual(BigDecimal amount, BigDecimal fee) {
        BigDecimal apply = amount != null ? amount : BigDecimal.ZERO;
        BigDecimal charge = fee != null ? fee : BigDecimal.ZERO;
        return apply.subtract(charge).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
    }
}
