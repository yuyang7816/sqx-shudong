package com.sqx.modules.orders.service;

import com.sqx.common.utils.Result;
import org.springframework.web.bind.annotation.RequestAttribute;

import java.math.BigDecimal;

public interface PayOrderService {
    /**
     * 生成充值订单
     * @param userId
     * @param money
     * @return
     */
    Result insertOrder( Long userId, BigDecimal money,Long payClassifyId);
}
