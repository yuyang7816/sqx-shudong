package com.sqx.modules.soulmate.order.job;

import com.sqx.modules.soulmate.order.service.SoulmateOrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 盲盒待接单池：定时尝试自动接单（开了自动接单且满足时段/上限/关键词的店员）。
 */
@Slf4j
@Component
public class SoulmateBlindboxAutoAcceptJob {

    @Autowired
    private SoulmateOrderService orderService;

    @Scheduled(cron = "0 */1 * * * ?")
    public void autoAcceptPendingBlindbox() {
        try {
            int count = orderService.autoAcceptPendingBlindboxOrders();
            if (count > 0) {
                log.info("盲盒自动接单 {} 笔", count);
            }
        } catch (Exception e) {
            log.error("盲盒自动接单任务异常", e);
        }
    }
}
