package com.sqx.modules.soulmate.shop.catalog.controller;

import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.shop.catalog.service.SoulmateServiceCatalogService;
import com.sqx.modules.soulmate.shop.catalog.vo.ServiceCatalogVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/common")
@Api(value = "Soulmate公共服务目录", tags = {"Soulmate公共服务目录"})
public class ServiceCatalogCommonController {

    @Autowired
    private SoulmateServiceCatalogService catalogService;

    @GetMapping("/service-catalog")
    @ApiOperation("服务目录（可按店员过滤已开启）")
    public SoulmateResult<List<ServiceCatalogVO>> list(@RequestParam(required = false) String staffNo) {
        return SoulmateResult.ok(catalogService.listPublic(staffNo));
    }
}
