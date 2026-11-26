package com.sqx.modules.soulmate.order.job;

import com.sqx.modules.soulmate.order.service.SoulmateOrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 服务时长到期后自动完成进行中订单（与用户/店员手动完成同一套 completed 逻辑）。
 */
@Slf4j
@Component
public class SoulmateOrderAutoCompleteJob {

    @Autowired
    private SoulmateOrderService orderService;

    @Scheduled(cron = "0 */1 * * * ?")
    public void autoCompleteExpiredOrders() {
        try {
            int count = orderService.autoCompleteExpiredOrders();
            if (count > 0) {
                log.info("自动完成订单 {} 笔", count);
            }
        } catch (Exception e) {
            log.error("自动完成订单任务异常", e);
        }
    }
}
