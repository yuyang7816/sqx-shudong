package com.sqx.modules.soulmate.tip.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sqx.modules.gift.dao.GiftDao;
import com.sqx.modules.gift.entity.Gift;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.staff.vo.StaffGiftVO;
import com.sqx.modules.soulmate.tip.service.SoulmateTipAmountService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * 用户端打赏配置：礼物（与礼物管理同源）与金额档位
 */
@RestController
@RequestMapping("/tips")
@Api(value = "Soulmate打赏配置", tags = {"Soulmate打赏配置"})
public class SoulmateTipController {

    @Autowired
    private GiftDao giftDao;
    @Autowired
    private SoulmateTipAmountService tipAmountService;

    @GetMapping("/gifts")
    @ApiOperation("打赏礼物列表（与打赏管理礼物管理同源）")
    public SoulmateResult<List<StaffGiftVO>> listTipGifts() {
        List<Gift> gifts = giftDao.selectList(new QueryWrapper<Gift>()
                .eq("status", 1)
                .orderByAsc("sort"));
        List<StaffGiftVO> list = new ArrayList<>();
        if (gifts == null) {
            return SoulmateResult.ok(list);
        }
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
        return SoulmateResult.ok(list);
    }

    @GetMapping("/amounts")
    @ApiOperation("金额打赏快捷档位（金币列表）")
    public SoulmateResult<List<Integer>> listTipAmounts() {
        return SoulmateResult.ok(tipAmountService.listActiveCoins());
    }
}
