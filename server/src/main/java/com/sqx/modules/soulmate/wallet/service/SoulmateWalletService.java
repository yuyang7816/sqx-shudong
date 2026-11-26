package com.sqx.modules.soulmate.wallet.service;

import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.wallet.dto.WalletDeductParam;
import com.sqx.modules.soulmate.wallet.dto.WalletRechargeRequest;
import com.sqx.modules.soulmate.wallet.dto.WalletRefundParam;
import com.sqx.modules.soulmate.wallet.vo.RechargeOptionVO;
import com.sqx.modules.soulmate.wallet.vo.WalletRechargeVO;
import com.sqx.modules.soulmate.wallet.vo.WalletTransactionVO;
import com.sqx.modules.soulmate.wallet.vo.WalletVO;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.List;

public interface SoulmateWalletService {

    WalletVO getWallet(Long userId);

    PageVo<WalletTransactionVO> listTransactions(Long userId, int page, int limit, String direction);

    WalletRechargeVO createRecharge(Long userId, WalletRechargeRequest request, HttpServletRequest httpRequest);

    /**
     * 幂等扣减金币，同 userId+bizType+bizId 重复调用不重复扣款
     */
    void deduct(Long userId, WalletDeductParam param);

    /**
     * 幂等退款，同 userId+bizType+bizId 重复调用不重复入账
     */
    void refund(Long userId, WalletRefundParam param);

    List<RechargeOptionVO> listRechargeConfig();

    void saveRechargeConfig(RechargeOptionVO config);
}
