package com.sqx.modules.soulmate.shop.serviceitem.service;

import com.sqx.modules.soulmate.auth.entity.SoulmateStaffProfileEntity;
import com.sqx.modules.soulmate.shop.serviceitem.dto.CreateShopServiceRequest;
import com.sqx.modules.soulmate.shop.serviceitem.dto.UpdateShopServiceRequest;
import com.sqx.modules.soulmate.shop.serviceitem.vo.ShopServiceVO;

import java.util.List;

public interface SoulmateShopServiceItemService {

    List<ShopServiceVO> listServices(SoulmateStaffProfileEntity profile);

    ShopServiceVO createService(SoulmateStaffProfileEntity profile, CreateShopServiceRequest request);

    ShopServiceVO updateService(SoulmateStaffProfileEntity profile, String serviceId, UpdateShopServiceRequest request);

    void deleteService(SoulmateStaffProfileEntity profile, String serviceId);
}
