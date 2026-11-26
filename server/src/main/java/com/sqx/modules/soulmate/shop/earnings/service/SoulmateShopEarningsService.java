package com.sqx.modules.soulmate.shop.earnings.service;

import com.sqx.modules.soulmate.auth.entity.SoulmateStaffProfileEntity;
import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.shop.earnings.dto.ShopWithdrawAlipayAccountRequest;
import com.sqx.modules.soulmate.shop.earnings.dto.ShopWithdrawRequest;
import com.sqx.modules.soulmate.shop.earnings.dto.ShopWithdrawWechatAccountRequest;
import com.sqx.modules.soulmate.shop.earnings.vo.ShopEarningTransactionVO;
import com.sqx.modules.soulmate.shop.earnings.vo.ShopEarningsVO;
import com.sqx.modules.soulmate.shop.earnings.vo.ShopWithdrawMetaVO;
import com.sqx.modules.soulmate.shop.earnings.vo.ShopWithdrawResultVO;
import com.sqx.modules.soulmate.shop.earnings.vo.StaffEarningsRankVO;

public interface SoulmateShopEarningsService {

    ShopEarningsVO getEarnings(SoulmateStaffProfileEntity profile);

    PageVo<ShopEarningTransactionVO> listTransactions(SoulmateStaffProfileEntity profile, int page, int limit);

    ShopWithdrawMetaVO getWithdrawMeta(SoulmateStaffProfileEntity profile);

    ShopWithdrawMetaVO saveWechatAccount(SoulmateStaffProfileEntity profile, ShopWithdrawWechatAccountRequest request);

    ShopWithdrawMetaVO saveAlipayAccount(SoulmateStaffProfileEntity profile, ShopWithdrawAlipayAccountRequest request);

    ShopWithdrawResultVO withdraw(SoulmateStaffProfileEntity profile, ShopWithdrawRequest request);

    /**
     * 店员收益排行榜
     *
     * @param periodType day/month/year
     * @param date       日 yyyy-MM-dd / 月 yyyy-MM / 年 yyyy，可空则取当前
     * @param limit      返回条数上限
     * @param viewer     当前店员（店员端传入，用于标记 isMe / mine）
     */
    StaffEarningsRankVO listEarningsRank(String periodType, String date, int limit, SoulmateStaffProfileEntity viewer);
}
