package com.sqx.modules.soulmate.wallet.constant;

/**
 * Soulmate 钱包流水业务类型（对齐 uniapp mock transactions.type）
 */
public final class WalletBizType {

    public static final String RECHARGE = "recharge";
    public static final String CONSUME = "consume";
    public static final String TIP = "tip";
    public static final String CONFESSION = "confession";
    public static final String REFUND = "refund";

    /** user_money_details.classify 映射：30 起为 Soulmate 专用 */
    public static final int CLASSIFY_RECHARGE = 30;
    public static final int CLASSIFY_CONSUME = 31;
    public static final int CLASSIFY_TIP = 32;
    public static final int CLASSIFY_CONFESSION = 33;
    public static final int CLASSIFY_REFUND = 34;

    private WalletBizType() {
    }

    public static int classifyOf(String bizType) {
        if (TIP.equals(bizType)) {
            return CLASSIFY_TIP;
        }
        if (CONFESSION.equals(bizType)) {
            return CLASSIFY_CONFESSION;
        }
        if (REFUND.equals(bizType)) {
            return CLASSIFY_REFUND;
        }
        return CLASSIFY_CONSUME;
    }

    public static String bizTypeOfClassify(Integer classify) {
        if (classify == null) {
            return null;
        }
        switch (classify) {
            case CLASSIFY_RECHARGE:
                return RECHARGE;
            case CLASSIFY_TIP:
                return TIP;
            case CLASSIFY_CONFESSION:
                return CONFESSION;
            case CLASSIFY_REFUND:
                return REFUND;
            case CLASSIFY_CONSUME:
                return CONSUME;
            default:
                return null;
        }
    }
}
