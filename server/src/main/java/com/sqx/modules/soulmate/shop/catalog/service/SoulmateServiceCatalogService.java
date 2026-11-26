package com.sqx.modules.soulmate.shop.catalog.service;

import com.sqx.modules.soulmate.auth.entity.SoulmateStaffProfileEntity;
import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.shop.catalog.dto.SaveServiceCatalogRequest;
import com.sqx.modules.soulmate.shop.catalog.vo.ServiceCatalogVO;

import java.util.List;

public interface SoulmateServiceCatalogService {

    PageVo<ServiceCatalogVO> listAdmin(int page, int limit, String name, String status);

    ServiceCatalogVO create(SaveServiceCatalogRequest request);

    ServiceCatalogVO update(Long id, SaveServiceCatalogRequest request);

    void delete(Long id);

    /** 店员端：全部 active 模板 + 当前店员开关（无记录默认开启） */
    List<ServiceCatalogVO> listForStaff(SoulmateStaffProfileEntity profile);

    ServiceCatalogVO toggleForStaff(SoulmateStaffProfileEntity profile, Long serviceId, Boolean enabled);

    /** 公共：下单/详情；staffNo 有值时只返回该店员已开启服务 */
    List<ServiceCatalogVO> listPublic(String staffNo);
}
