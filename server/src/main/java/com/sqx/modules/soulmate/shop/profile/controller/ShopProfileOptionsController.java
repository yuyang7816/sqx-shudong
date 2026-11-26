package com.sqx.modules.soulmate.shop.profile.controller;

import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.shop.profile.service.SoulmateShopProfileOptionsService;
import com.sqx.modules.soulmate.shop.profile.vo.ShopProfileOptionsVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户端店员资料选项（标签 / 地区 / 星座）
 */
@RestController
@RequestMapping("/common")
@Api(value = "Soulmate店员资料选项", tags = {"Soulmate店员资料选项"})
public class ShopProfileOptionsController {

    @Autowired
    private SoulmateShopProfileOptionsService optionsService;

    @GetMapping("/shop-profile-options")
    @ApiOperation("店员资料可选标签/地区/星座（管理端字典配置）")
    public SoulmateResult<ShopProfileOptionsVO> options() {
        return SoulmateResult.ok(optionsService.getOptions());
    }
}
