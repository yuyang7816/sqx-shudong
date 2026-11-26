package com.sqx.modules.soulmate.favorite.service;

import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.favorite.dto.FavoriteToggleRequest;
import com.sqx.modules.soulmate.favorite.vo.FavoriteToggleResultVO;
import com.sqx.modules.soulmate.favorite.vo.FavoriteVO;

public interface SoulmateFavoriteService {

    PageVo<FavoriteVO> listFavorites(Long userId, int page, int limit);

    FavoriteToggleResultVO toggleFavorite(Long userId, FavoriteToggleRequest request);
}
