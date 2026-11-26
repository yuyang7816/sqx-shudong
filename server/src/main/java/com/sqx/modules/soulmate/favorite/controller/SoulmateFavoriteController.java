package com.sqx.modules.soulmate.favorite.controller;

import com.sqx.modules.app.annotation.Login;
import com.sqx.modules.app.annotation.LoginUser;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.favorite.dto.FavoriteToggleRequest;
import com.sqx.modules.soulmate.favorite.service.SoulmateFavoriteService;
import com.sqx.modules.soulmate.favorite.vo.FavoriteToggleResultVO;
import com.sqx.modules.soulmate.favorite.vo.FavoriteVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Soulmate 收藏门面
 */
@RestController
@RequestMapping("/favorites")
@Api(value = "Soulmate收藏", tags = {"Soulmate收藏"})
public class SoulmateFavoriteController {

    @Autowired
    private SoulmateFavoriteService favoriteService;

    @GetMapping
    @Login
    @ApiOperation("我的收藏列表")
    public SoulmateResult<PageVo<FavoriteVO>> listFavorites(
            @LoginUser UserEntity user,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer limit) {
        return SoulmateResult.ok(favoriteService.listFavorites(user.getUserId(), page, limit));
    }

    @PostMapping("/toggle")
    @Login
    @ApiOperation("收藏/取消收藏（幂等切换）")
    public SoulmateResult<FavoriteToggleResultVO> toggleFavorite(
            @LoginUser UserEntity user,
            @RequestBody FavoriteToggleRequest request) {
        return SoulmateResult.ok(favoriteService.toggleFavorite(user.getUserId(), request));
    }
}
