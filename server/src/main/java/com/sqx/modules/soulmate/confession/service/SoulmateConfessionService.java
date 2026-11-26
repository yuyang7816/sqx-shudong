package com.sqx.modules.soulmate.confession.service;

import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.confession.dto.ConfessionAuditRequest;
import com.sqx.modules.soulmate.confession.dto.CreateConfessionRequest;
import com.sqx.modules.soulmate.confession.vo.ConfessionAdminVO;
import com.sqx.modules.soulmate.confession.vo.ConfessionCardVO;
import com.sqx.modules.soulmate.confession.vo.ConfessionCreateResultVO;

public interface SoulmateConfessionService {

    PageVo<ConfessionCardVO> listApprovedConfessions(int page, int limit, String toStaffNo, String giftName);

    /** 用户发出的表白 */
    PageVo<ConfessionCardVO> listMine(Long userId, int page, int limit);

    /** 店员收到的表白 */
    PageVo<ConfessionCardVO> listReceived(String staffNo, int page, int limit);

    ConfessionCreateResultVO createConfession(Long userId, CreateConfessionRequest request,
                                              javax.servlet.http.HttpServletRequest httpRequest);

    PageVo<ConfessionAdminVO> listAdminConfessions(int page, int limit, String confessionNo,
                                                   String toStaffNo, String fromName, String status);

    ConfessionAdminVO auditConfession(String confessionNo, ConfessionAuditRequest request);

    /** 管理端退款：退回金币、扣回店员收益、表白下墙 */
    ConfessionAdminVO refundConfession(String confessionNo);

    /** 第三方支付成功：待支付表白上墙并结算 */
    void onCashPaySuccess(String confessionNo);

    /** 取消现金支付草稿（未落库表白） */
    void abandonCashConfession(Long userId, String confessionNo);
}
