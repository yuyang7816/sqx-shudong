package com.sqx.modules.soulmate.shop.serviceitem.controller;

import com.sqx.modules.app.annotation.Login;
import com.sqx.modules.soulmate.auth.entity.SoulmateStaffProfileEntity;
import com.sqx.modules.soulmate.common.annotation.ShopAccess;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.shop.catalog.dto.ToggleStaffServiceRequest;
import com.sqx.modules.soulmate.shop.catalog.service.SoulmateServiceCatalogService;
import com.sqx.modules.soulmate.shop.catalog.vo.ServiceCatalogVO;
import com.sqx.modules.soulmate.shop.interceptor.ShopAccessInterceptor;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 店员服务项目管理：全局目录 + 店员开关
 */
@RestController
@RequestMapping("/shop/services")
@Api(value = "Soulmate店员服务项目", tags = {"Soulmate店员服务项目"})
public class ShopServiceController {

    @Autowired
    private SoulmateServiceCatalogService catalogService;

    @GetMapping
    @Login
    @ShopAccess
    @ApiOperation("服务项目列表（管理端配置 + 本店开关）")
    public SoulmateResult<List<ServiceCatalogVO>> list(HttpServletRequest request) {
        return SoulmateResult.ok(catalogService.listForStaff(staffProfile(request)));
    }

    @PutMapping("/{serviceId}/toggle")
    @Login
    @ShopAccess
    @ApiOperation("开启/关闭服务")
    public SoulmateResult<ServiceCatalogVO> toggle(
            HttpServletRequest request,
            @PathVariable("serviceId") Long serviceId,
            @RequestBody ToggleStaffServiceRequest body) {
        Boolean enabled = body != null ? body.getEnabled() : null;
        return SoulmateResult.ok(catalogService.toggleForStaff(staffProfile(request), serviceId, enabled));
    }

    private SoulmateStaffProfileEntity staffProfile(HttpServletRequest request) {
        return (SoulmateStaffProfileEntity) request.getAttribute(ShopAccessInterceptor.STAFF_PROFILE_KEY);
    }
}
