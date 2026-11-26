package com.sqx.modules.soulmate.shop.profile.service;

import com.sqx.modules.soulmate.shop.profile.dto.ShopProfileOptionRequest;
import com.sqx.modules.soulmate.shop.profile.vo.ShopProfileOptionItemVO;
import com.sqx.modules.soulmate.shop.profile.vo.ShopProfileOptionsVO;

import java.util.List;
import java.util.Set;

public interface SoulmateShopProfileOptionsService {

    String TYPE_TAG = "shop_tag";
    String TYPE_REGION = "shop_region";
    String TYPE_HOROSCOPE = "shop_horoscope";

    ShopProfileOptionsVO getOptions();

    List<ShopProfileOptionItemVO> listByType(String type);

    ShopProfileOptionItemVO save(ShopProfileOptionRequest request);

    void delete(Long id);

    Set<String> optionValues(String type);
}
