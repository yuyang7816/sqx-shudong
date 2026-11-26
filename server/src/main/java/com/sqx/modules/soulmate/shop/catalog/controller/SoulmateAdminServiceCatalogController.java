package com.sqx.modules.soulmate.shop.catalog.controller;

import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.shop.catalog.dto.SaveServiceCatalogRequest;
import com.sqx.modules.soulmate.shop.catalog.service.SoulmateServiceCatalogService;
import com.sqx.modules.soulmate.shop.catalog.vo.ServiceCatalogVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/service-catalog")
@Api(value = "Soulmate管理端服务目录", tags = {"Soulmate管理端服务目录"})
public class SoulmateAdminServiceCatalogController {

    @Autowired
    private SoulmateServiceCatalogService catalogService;

    @GetMapping
    @ApiOperation("服务目录分页")
    public SoulmateResult<PageVo<ServiceCatalogVO>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String status) {
        return SoulmateResult.ok(catalogService.listAdmin(page, limit, name, status));
    }

    @PostMapping
    @ApiOperation("新增服务")
    public SoulmateResult<ServiceCatalogVO> create(@RequestBody SaveServiceCatalogRequest request) {
        return SoulmateResult.ok(catalogService.create(request));
    }

    @PostMapping("/{id}")
    @ApiOperation("更新服务")
    public SoulmateResult<ServiceCatalogVO> update(
            @PathVariable("id") Long id,
            @RequestBody SaveServiceCatalogRequest request) {
        return SoulmateResult.ok(catalogService.update(id, request));
    }

    @PostMapping("/{id}/delete")
    @ApiOperation("停用/删除服务")
    public SoulmateResult<Void> delete(@PathVariable("id") Long id) {
        catalogService.delete(id);
        return SoulmateResult.ok();
    }
}
