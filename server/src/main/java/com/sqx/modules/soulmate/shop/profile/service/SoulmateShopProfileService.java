package com.sqx.modules.soulmate.shop.profile.service;

import com.sqx.modules.soulmate.auth.entity.SoulmateStaffProfileEntity;
import com.sqx.modules.soulmate.shop.profile.dto.UpdateShopProfileRequest;
import com.sqx.modules.soulmate.shop.profile.vo.ShopProfileVO;

public interface SoulmateShopProfileService {

    ShopProfileVO getProfile(SoulmateStaffProfileEntity profile);

    ShopProfileVO updateProfile(SoulmateStaffProfileEntity profile, UpdateShopProfileRequest request);
}
