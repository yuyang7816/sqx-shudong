package com.sqx.modules.soulmate.shop.dashboard.service;

import com.sqx.modules.soulmate.auth.entity.SoulmateStaffProfileEntity;
import com.sqx.modules.soulmate.shop.dashboard.vo.ShopDashboardVO;

public interface SoulmateShopDashboardService {

    ShopDashboardVO getDashboard(SoulmateStaffProfileEntity profile, String trend);
}
