package com.sqx.modules.soulmate.pay.impl;

import com.alibaba.fastjson.JSON;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.orders.dao.PayOrderDao;
import com.sqx.modules.orders.entity.PayOrder;
import com.sqx.modules.pay.controller.app.AliPayController;
import com.sqx.modules.pay.service.WxService;
import com.sqx.modules.soulmate.pay.SoulmatePayChannelService;
import com.sqx.modules.soulmate.wallet.exception.SoulmateWalletException;
import org.apache.commons.lang.StringUtils;
import org.apache.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@Service
public class SoulmatePayChannelServiceImpl implements SoulmatePayChannelService {

    @Autowired
    private WxService wxService;
    @Autowired
    private AliPayController aliPayController;
    @Autowired
    private PayOrderDao payOrderDao;
    @Autowired
    private UserService userService;

    @Override
    public String normalizeClient(String client, String payType) {
        String value = StringUtils.defaultIfBlank(client, "").trim().toLowerCase();
        if ("mp".equals(value) || "app".equals(value) || "h5_wechat".equals(value) || "h5".equals(value)) {
            return value;
        }
        return "alipay".equals(payType) ? "app" : "mp";
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Object> invokePayChannel(String payType, String client, Long payOrderId,
                                                HttpServletRequest httpRequest) throws Exception {
        if ("wechat".equals(payType)) {
            int wxType = resolveWechatPayType(client);
            ensureWechatOpenId(payOrderId, wxType);
            Result wxResult = wxService.payOrder(payOrderId, wxType, httpRequest);
            Map<String, Object> params = extractPayParams(wxResult, "微信");
            params.put("client", client);
            params.put("channelMode", resolveChannelMode(payType, client));
            return params;
        }
        Result aliResult = "app".equals(client)
                ? aliPayController.payApp(payOrderId)
                : aliPayController.payOrder(payOrderId);
        Map<String, Object> params = extractPayParams(aliResult, "支付宝");
        params.put("client", client);
        params.put("channelMode", resolveChannelMode(payType, client));
        return params;
    }

    private int resolveWechatPayType(String client) {
        if ("app".equals(client)) {
            return 1;
        }
        if ("h5_wechat".equals(client)) {
            return 2;
        }
        if ("h5".equals(client)) {
            return 4;
        }
        return 3;
    }

    private String resolveChannelMode(String payType, String client) {
        if ("wechat".equals(payType)) {
            if ("app".equals(client)) return "wx_app";
            if ("h5_wechat".equals(client)) return "wx_jsapi_mp";
            if ("h5".equals(client)) return "wx_mweb";
            return "wx_jsapi_mini";
        }
        return "app".equals(client) ? "ali_app" : "ali_h5";
    }

    private void ensureWechatOpenId(Long orderId, int wxType) {
        if (wxType != 2 && wxType != 3) {
            return;
        }
        PayOrder order = payOrderDao.selectById(orderId);
        if (order == null || order.getUserId() == null) {
            throw new SoulmateWalletException(HttpStatus.SC_BAD_REQUEST, "支付订单不存在");
        }
        UserEntity user = userService.queryByUserId(order.getUserId());
        if (user == null) {
            throw new SoulmateWalletException(HttpStatus.SC_BAD_REQUEST, "用户不存在");
        }
        if (wxType == 3 && StringUtils.isBlank(user.getOpenId())) {
            throw new SoulmateWalletException(HttpStatus.SC_BAD_REQUEST, "请先使用微信小程序登录后再支付");
        }
        if (wxType == 2 && StringUtils.isBlank(user.getWxOpenId())) {
            throw new SoulmateWalletException(HttpStatus.SC_BAD_REQUEST, "请先绑定微信公众号后再支付");
        }
        // 历史数据：小程序 openId 误写入 wxOpenId，无法用于公众号 JSAPI
        if (wxType == 2 && StringUtils.isNotBlank(user.getOpenId())
                && StringUtils.equals(user.getWxOpenId(), user.getOpenId())) {
            throw new SoulmateWalletException(HttpStatus.SC_BAD_REQUEST, "请先绑定微信公众号后再支付");
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> extractPayParams(Result result, String channel) {
        if (result == null || !Integer.valueOf(0).equals(result.get("code"))) {
            String msg = result != null && result.get("msg") != null
                    ? String.valueOf(result.get("msg"))
                    : channel + "支付参数获取失败";
            throw new SoulmateWalletException(HttpStatus.SC_BAD_REQUEST, msg);
        }
        Object data = result.get("data");
        if (data instanceof Map) {
            return new HashMap<>((Map<String, Object>) data);
        }
        if (data instanceof String) {
            Map<String, Object> map = new HashMap<>();
            map.put("orderString", data);
            return map;
        }
        if (data != null) {
            return JSON.parseObject(JSON.toJSONString(data), Map.class);
        }
        throw new SoulmateWalletException(HttpStatus.SC_INTERNAL_SERVER_ERROR, channel + "支付参数为空");
    }
}
