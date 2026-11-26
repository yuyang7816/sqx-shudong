package com.sqx.modules.soulmate.shop.profile.controller;

import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.shop.profile.dto.ShopProfileOptionRequest;
import com.sqx.modules.soulmate.shop.profile.service.SoulmateShopProfileOptionsService;
import com.sqx.modules.soulmate.shop.profile.vo.ShopProfileOptionItemVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 管理端店员资料选项（标签 / 地区 / 星座）
 */
@RestController
@RequestMapping("/admin/shop-profile-options")
@Api(value = "Soulmate管理端店员资料选项", tags = {"Soulmate管理端店员资料选项"})
public class SoulmateAdminShopProfileOptionsController {

    @Autowired
    private SoulmateShopProfileOptionsService optionsService;

    @GetMapping
    @ApiOperation("按类型列出选项 type=shop_tag|shop_region|shop_horoscope")
    public SoulmateResult<List<ShopProfileOptionItemVO>> list(@RequestParam String type) {
        return SoulmateResult.ok(optionsService.listByType(type));
    }

    @PostMapping
    @ApiOperation("新增选项")
    public SoulmateResult<ShopProfileOptionItemVO> save(@RequestBody ShopProfileOptionRequest request) {
        return SoulmateResult.ok(optionsService.save(request));
    }

    @DeleteMapping("/{id}")
    @ApiOperation("删除选项")
    public SoulmateResult<Void> delete(@PathVariable("id") Long id) {
        optionsService.delete(id);
        return SoulmateResult.ok();
    }
}
