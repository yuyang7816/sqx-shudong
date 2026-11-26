package com.sqx.modules.soulmate.pay;

import com.alibaba.fastjson.JSON;
import com.sqx.common.utils.RedisUtils;
import com.sqx.modules.soulmate.confession.entity.SoulmateConfessionEntity;
import com.sqx.modules.soulmate.order.entity.SoulmateOrderEntity;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 现金支付草稿：拉起微信/支付宝时不落业务单，成功回调后再落库，取消则丢弃。
 */
@Component
public class SoulmateCashDraftStore {

    private static final String ORDER_KEY = "soulmate:cash_draft:order:";
    private static final String CONFESSION_KEY = "soulmate:cash_draft:confession:";
    /** 2 小时，与常见支付单超时对齐 */
    private static final long EXPIRE_SECONDS = 2 * 3600L;

    @Autowired
    private RedisUtils redisUtils;

    public void saveOrderDraft(SoulmateOrderEntity entity) {
        if (entity == null || StringUtils.isBlank(entity.getOrderNo())) {
            return;
        }
        redisUtils.set(ORDER_KEY + entity.getOrderNo().trim(), JSON.toJSONString(entity), EXPIRE_SECONDS);
    }

    public SoulmateOrderEntity loadOrderDraft(String orderNo) {
        if (StringUtils.isBlank(orderNo)) {
            return null;
        }
        String json = redisUtils.get(ORDER_KEY + orderNo.trim());
        if (StringUtils.isBlank(json)) {
            return null;
        }
        return JSON.parseObject(json, SoulmateOrderEntity.class);
    }

    public void deleteOrderDraft(String orderNo) {
        if (StringUtils.isBlank(orderNo)) {
            return;
        }
        redisUtils.delete(ORDER_KEY + orderNo.trim());
    }

    public void saveConfessionDraft(SoulmateConfessionEntity entity) {
        if (entity == null || StringUtils.isBlank(entity.getConfessionNo())) {
            return;
        }
        redisUtils.set(CONFESSION_KEY + entity.getConfessionNo().trim(), JSON.toJSONString(entity), EXPIRE_SECONDS);
    }

    public SoulmateConfessionEntity loadConfessionDraft(String confessionNo) {
        if (StringUtils.isBlank(confessionNo)) {
            return null;
        }
        String json = redisUtils.get(CONFESSION_KEY + confessionNo.trim());
        if (StringUtils.isBlank(json)) {
            return null;
        }
        return JSON.parseObject(json, SoulmateConfessionEntity.class);
    }

    public void deleteConfessionDraft(String confessionNo) {
        if (StringUtils.isBlank(confessionNo)) {
            return;
        }
        redisUtils.delete(CONFESSION_KEY + confessionNo.trim());
    }
}
