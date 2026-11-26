package com.sqx.modules.soulmate.pay;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * Soulmate 第三方支付通道（与钱包充值共用 wx / alipay 拉起逻辑）
 */
public interface SoulmatePayChannelService {

    String normalizeClient(String client, String payType);

    Map<String, Object> invokePayChannel(String payType, String client, Long payOrderId,
                                         HttpServletRequest httpRequest) throws Exception;
}
