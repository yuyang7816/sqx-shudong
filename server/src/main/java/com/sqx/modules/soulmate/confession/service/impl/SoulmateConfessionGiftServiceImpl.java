package com.sqx.modules.soulmate.confession.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sqx.modules.gift.dao.GiftDao;
import com.sqx.modules.gift.entity.Gift;
import com.sqx.modules.soulmate.confession.service.SoulmateConfessionGiftService;
import com.sqx.modules.soulmate.staff.vo.StaffGiftVO;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SoulmateConfessionGiftServiceImpl implements SoulmateConfessionGiftService {

    @Autowired
    private GiftDao giftDao;

    @Override
    public List<StaffGiftVO> listConfessionGifts() {
        List<Gift> gifts = giftDao.selectList(new QueryWrapper<Gift>()
                .eq("status", 1)
                .orderByAsc("sort"));
        List<StaffGiftVO> list = new ArrayList<>();
        for (Gift gift : gifts) {
            StaffGiftVO vo = new StaffGiftVO();
            vo.setId(String.valueOf(gift.getGiftId()));
            vo.setName(gift.getGiftName());
            if (gift.getGiftMoney() != null) {
                vo.setCoins(gift.getGiftMoney().intValue());
                vo.setPrice(gift.getGiftMoney().toPlainString());
            }
            vo.setCat(StringUtils.defaultString(gift.getGiftCat()));
            vo.setImage(gift.getGiftImg());
            list.add(vo);
        }
        return list;
    }
}
