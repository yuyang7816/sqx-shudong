package com.sqx.modules.soulmate.shop.ordersettings.service;

import com.sqx.modules.soulmate.auth.entity.SoulmateStaffProfileEntity;
import com.sqx.modules.soulmate.order.entity.SoulmateOrderEntity;
import com.sqx.modules.soulmate.shop.ordersettings.dto.UpdateShopOrderSettingsRequest;
import com.sqx.modules.soulmate.shop.ordersettings.entity.SoulmateShopOrderSettingsEntity;
import com.sqx.modules.soulmate.shop.ordersettings.vo.ShopOrderSettingsVO;

import java.util.List;

public interface SoulmateShopOrderSettingsService {

    ShopOrderSettingsVO getSettings(SoulmateStaffProfileEntity profile);

    ShopOrderSettingsVO updateSettings(SoulmateStaffProfileEntity profile, UpdateShopOrderSettingsRequest request);

    /** 管理端配置的接单上限可选项 */
    List<Integer> resolveOrderLimitOptions();

    /** 兼容旧接口：时段由店员自设，固定返回空列表 */
    List<String> resolveTimeSlotOptions();

    SoulmateShopOrderSettingsEntity loadOrCreate(SoulmateStaffProfileEntity profile);

    /** 手动/自动接单前校验：接单开关、时段、日上限 */
    void assertCanAccept(SoulmateStaffProfileEntity profile, SoulmateShopOrderSettingsEntity settings);

    int countTodayAccepted(String staffNo);

    boolean isWithinTimeSlot(String timeSlot);

    /** 留言是否命中拒单关键词（命中则不应自动接单） */
    boolean hitRejectKeywords(String keywords, String message);

    /**
     * 盲盒待接单自动匹配一位符合条件的店员并接单。
     * @return 是否已自动接单
     */
    boolean tryAutoAcceptBlindbox(SoulmateOrderEntity order);
}
