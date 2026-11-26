package com.sqx.modules.soulmate.confession.service;

import com.sqx.modules.soulmate.staff.vo.StaffGiftVO;

import java.util.List;

/**
 * 表白礼物查询（复用打赏管理礼物管理，与 tip 共用 gift 表）
 */
public interface SoulmateConfessionGiftService {

    /**
     * 表白可选礼物列表
     */
    List<StaffGiftVO> listConfessionGifts();
}
