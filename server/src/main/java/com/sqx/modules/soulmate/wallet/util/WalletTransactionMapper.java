package com.sqx.modules.soulmate.wallet.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sqx.modules.app.entity.UserMoneyDetails;
import com.sqx.modules.soulmate.wallet.constant.WalletBizType;
import com.sqx.modules.soulmate.wallet.vo.WalletTransactionVO;
import org.apache.commons.lang.StringUtils;

import java.math.BigDecimal;
import java.util.Map;

/**
 * user_money_details → uniapp 流水 VO 映射
 */
public final class WalletTransactionMapper {

    private WalletTransactionMapper() {
    }

    public static WalletTransactionVO toVo(UserMoneyDetails detail) {
        WalletTransactionVO vo = new WalletTransactionVO();
        vo.setId(String.valueOf(detail.getId()));

        JSONObject meta = parseMeta(detail.getContent());
        String bizType = WalletBizType.bizTypeOfClassify(detail.getClassify());
        if (bizType == null) {
            bizType = inferLegacyType(detail);
        }
        vo.setType(bizType);

        vo.setTitle(detail.getTitle() != null ? detail.getTitle() : defaultTitle(bizType));
        vo.setDesc(formatDesc(detail.getCreateTime()));

        int coins = toSignedCoins(detail);
        vo.setCoins(coins);
        vo.setAmount((coins > 0 ? "+" : "") + coins);

        vo.setLink(meta.getString("link"));
        if (StringUtils.isBlank(vo.getLink())) {
            vo.setLink(defaultLink(bizType));
        }
        vo.setSub(meta.getString("sub"));
        vo.setOrderId(meta.getString("orderId"));
        vo.setStaffId(meta.getString("staffId"));
        vo.setStaffName(meta.getString("staffName"));

        if (StringUtils.isBlank(vo.getSub()) && StringUtils.isNotBlank(vo.getOrderId())) {
            vo.setSub(vo.getOrderId());
        }
        return vo;
    }

    public static String buildContentMeta(Map<String, String> fields) {
        JSONObject json = new JSONObject();
        if (fields != null) {
            fields.forEach((k, v) -> {
                if (StringUtils.isNotBlank(v)) {
                    json.put(k, v);
                }
            });
        }
        return json.isEmpty() ? "" : json.toJSONString();
    }

    private static JSONObject parseMeta(String content) {
        if (StringUtils.isBlank(content)) {
            return new JSONObject();
        }
        if (content.trim().startsWith("{")) {
            try {
                return JSON.parseObject(content);
            } catch (Exception ignored) {
                return new JSONObject();
            }
        }
        return new JSONObject();
    }

    private static String inferLegacyType(UserMoneyDetails detail) {
        if (detail.getType() != null && detail.getType() == 1) {
            return WalletBizType.RECHARGE;
        }
        String title = detail.getTitle() != null ? detail.getTitle() : "";
        if (title.contains("充值")) {
            return WalletBizType.RECHARGE;
        }
        if (title.contains("退款")) {
            return WalletBizType.REFUND;
        }
        if (title.contains("打赏")) {
            return WalletBizType.TIP;
        }
        if (title.contains("表白")) {
            return WalletBizType.CONFESSION;
        }
        return WalletBizType.CONSUME;
    }

    private static int toSignedCoins(UserMoneyDetails detail) {
        BigDecimal money = detail.getMoney() != null ? detail.getMoney() : BigDecimal.ZERO;
        int abs = money.abs().intValue();
        if (detail.getType() != null && detail.getType() == 1) {
            return abs;
        }
        if (detail.getType() != null && detail.getType() == 2) {
            return -abs;
        }
        String bizType = WalletBizType.bizTypeOfClassify(detail.getClassify());
        if (WalletBizType.RECHARGE.equals(bizType) || WalletBizType.REFUND.equals(bizType)) {
            return abs;
        }
        return -abs;
    }

    private static String defaultTitle(String bizType) {
        if (WalletBizType.RECHARGE.equals(bizType)) {
            return "充值";
        }
        if (WalletBizType.TIP.equals(bizType)) {
            return "打赏";
        }
        if (WalletBizType.CONFESSION.equals(bizType)) {
            return "表白消费";
        }
        if (WalletBizType.REFUND.equals(bizType)) {
            return "退款";
        }
        return "消费";
    }

    private static String defaultLink(String bizType) {
        if (WalletBizType.RECHARGE.equals(bizType)) {
            return "recharge";
        }
        if (WalletBizType.TIP.equals(bizType)) {
            return "tip";
        }
        if (WalletBizType.CONFESSION.equals(bizType)) {
            return "confession";
        }
        if (WalletBizType.CONSUME.equals(bizType)) {
            return "order";
        }
        return "";
    }

    private static String formatDesc(String createTime) {
        if (StringUtils.isBlank(createTime)) {
            return "";
        }
        if (createTime.length() >= 16) {
            return createTime.substring(0, 16);
        }
        return createTime;
    }
}
