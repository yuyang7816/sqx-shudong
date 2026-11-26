package com.sqx.modules.soulmate.message.service;

import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.message.dto.MarkMessageReadRequest;
import com.sqx.modules.soulmate.message.vo.AgreementVO;
import com.sqx.modules.soulmate.message.vo.MessageCenterVO;
import com.sqx.modules.soulmate.message.vo.MessageItemVO;
import com.sqx.modules.soulmate.message.vo.MessageUnreadVO;

public interface SoulmateMessageService {

    MessageCenterVO getCenter(Long userId, String role);

    /** 轻量未读汇总（角标轮询，不含预览列表） */
    MessageUnreadVO getUnread(Long userId, String role);

    /** 消息中心混合动态流（私聊+通知），按时间分页 */
    PageVo<MessageItemVO> listFeed(Long userId, String role, int page, int limit);

    PageVo<MessageItemVO> listCategory(Long userId, String role, String category, int page, int limit);

    void markRead(Long userId, MarkMessageReadRequest request);

    /** 全部已读：系统/打赏/评价通知 + 私聊未读 */
    void markAllRead(Long userId);

    AgreementVO getAgreement(String type);
}
