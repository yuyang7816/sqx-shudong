package com.sqx.modules.soulmate.pay;

import com.sqx.modules.orders.entity.PayOrder;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.Map;

/**
 * 业务场景（表白/下单/盲盒/打赏）现金支付：创建 pay_order + 拉起 + 回调履约
 */
public interface SoulmateCashPayService {

    String BIZ_PREFIX = "SOULMATE|";
    String BIZ_ORDER = "order";
    String BIZ_CONFESSION = "confession";

    /**
     * 创建待支付 pay_order 并拉起第三方支付参数
     *
     * @param bizType order|confession
     * @param bizId   soulmate 业务编号
     */
    Map<String, Object> startCashPay(Long userId, String payType, String client,
                                     BigDecimal payMoneyYuan, String bizType, String bizId,
                                     HttpServletRequest httpRequest);

    /**
     * 支付成功回调：若为 Soulmate 业务单则履约并返回 true（调用方跳过钱包充值入账）
     */
    boolean handlePaySuccess(PayOrder payOrder);
}
