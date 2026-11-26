package com.sqx.modules.soulmate.tip.service;

import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.tip.dto.SaveTipAmountRequest;
import com.sqx.modules.soulmate.tip.vo.TipAmountVO;

import java.util.List;

public interface SoulmateTipAmountService {

    /** 用户端：已上架金额档位（按排序） */
    List<Integer> listActiveCoins();

    /** 管理端分页 */
    PageVo<TipAmountVO> listAdmin(int page, int limit, Integer status);

    TipAmountVO create(SaveTipAmountRequest request);

    TipAmountVO update(Long id, SaveTipAmountRequest request);

    void delete(Long id);

    /** 校验金额是否为已配置上架档位（无配置时仅要求 >0） */
    boolean isAllowedAmount(int coins);
}
