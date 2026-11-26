package com.sqx.modules.soulmate.pay.impl;

import com.sqx.modules.orders.dao.PayOrderDao;
import com.sqx.modules.orders.entity.PayOrder;
import com.sqx.modules.soulmate.common.exception.SoulmateBizException;
import com.sqx.modules.soulmate.confession.service.SoulmateConfessionService;
import com.sqx.modules.soulmate.order.service.SoulmateOrderService;
import com.sqx.modules.soulmate.pay.SoulmateCashPayService;
import com.sqx.modules.soulmate.pay.SoulmatePayChannelService;
import com.sqx.modules.utils.AliPayOrderUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class SoulmateCashPayServiceImpl implements SoulmateCashPayService {

    @Autowired
    private PayOrderDao payOrderDao;
    @Autowired
    private SoulmatePayChannelService payChannelService;
    @Lazy
    @Autowired
    private SoulmateOrderService orderService;
    @Lazy
    @Autowired
    private SoulmateConfessionService confessionService;

    @Override
    public Map<String, Object> startCashPay(Long userId, String payType, String client,
                                            BigDecimal payMoneyYuan, String bizType, String bizId,
                                            HttpServletRequest httpRequest) {
        if (userId == null) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "用户无效");
        }
        if (!"wechat".equals(payType) && !"alipay".equals(payType)) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "支付方式仅支持 wechat 或 alipay");
        }
        if (payMoneyYuan == null || payMoneyYuan.compareTo(BigDecimal.ZERO) <= 0) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "支付金额必须大于 0");
        }
        if (StringUtils.isBlank(bizType) || StringUtils.isBlank(bizId)) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "业务单号不能为空");
        }

        String normalizedClient = payChannelService.normalizeClient(client, payType);
        PayOrder payOrder = new PayOrder();
        payOrder.setOrdersNo(AliPayOrderUtil.createOrderId());
        payOrder.setPayMoney(payMoneyYuan.setScale(2, RoundingMode.HALF_UP));
        // money=0：回调不走钱包充值入账，由 handlePaySuccess 履约业务
        payOrder.setMoney(BigDecimal.ZERO);
        payOrder.setGiveMoney(BigDecimal.ZERO);
        payOrder.setState(0);
        payOrder.setUserId(userId);
        payOrder.setRefundContent(BIZ_PREFIX + bizType + "|" + bizId.trim());
        payOrder.setCreateTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        payOrderDao.insert(payOrder);

        try {
            Map<String, Object> payParams = payChannelService.invokePayChannel(
                    payType, normalizedClient, payOrder.getId(), httpRequest);
            if (payParams == null) {
                payParams = new HashMap<>();
            }
            payParams.put("payOrderId", payOrder.getId());
            payParams.put("payOrderNo", payOrder.getOrdersNo());
            payParams.put("client", normalizedClient);
            return payParams;
        } catch (SoulmateBizException e) {
            throw e;
        } catch (Exception e) {
            log.error("业务支付拉起失败 userId={} biz={}|{} err={}", userId, bizType, bizId, e.getMessage(), e);
            throw new SoulmateBizException(HttpStatus.SC_INTERNAL_SERVER_ERROR, "拉起支付失败：" + e.getMessage());
        }
    }

    @Override
    public boolean handlePaySuccess(PayOrder payOrder) {
        if (payOrder == null) {
            return false;
        }
        String tag = StringUtils.defaultString(payOrder.getRefundContent());
        if (!tag.startsWith(BIZ_PREFIX)) {
            return false;
        }
        String body = tag.substring(BIZ_PREFIX.length());
        int idx = body.indexOf('|');
        if (idx <= 0 || idx >= body.length() - 1) {
            log.warn("非法 Soulmate 支付标记 refund_content={}", tag);
            return true;
        }
        String bizType = body.substring(0, idx);
        String bizId = body.substring(idx + 1);
        try {
            if (BIZ_ORDER.equals(bizType)) {
                orderService.onCashPaySuccess(bizId);
            } else if (BIZ_CONFESSION.equals(bizType)) {
                confessionService.onCashPaySuccess(bizId);
            } else {
                log.warn("未知 Soulmate 业务类型 bizType={} bizId={}", bizType, bizId);
            }
        } catch (Exception e) {
            log.error("Soulmate 支付履约失败 bizType={} bizId={} err={}", bizType, bizId, e.getMessage(), e);
            throw e instanceof RuntimeException ? (RuntimeException) e : new RuntimeException(e);
        }
        return true;
    }
}
