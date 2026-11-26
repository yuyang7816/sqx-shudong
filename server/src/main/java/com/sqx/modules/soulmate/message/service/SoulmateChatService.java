package com.sqx.modules.soulmate.message.service;

import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.message.dto.SendChatMessageRequest;
import com.sqx.modules.soulmate.message.vo.ChatMessageVO;
import com.sqx.modules.soulmate.message.vo.ChatSessionVO;

public interface SoulmateChatService {

    PageVo<ChatSessionVO> listSessions(Long userId, String role, String orderNo, int page, int limit);

    PageVo<ChatMessageVO> listMessages(Long userId, String sessionId, int page, int limit);

    ChatMessageVO sendMessage(Long userId, String sessionId, SendChatMessageRequest request);

    /** 清空会话聊天记录（仅对当前用户隐藏，不删对方可见数据） */
    void clearMessages(Long userId, String sessionId);
}
