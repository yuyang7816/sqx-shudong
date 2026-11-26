package com.sqx.modules.soulmate.message.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.common.utils.PageUtils;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.chat.controller.app.AppChatSocket;
import com.sqx.modules.chat.entity.ChatContent;
import com.sqx.modules.chat.entity.ChatConversation;
import com.sqx.modules.chat.service.ChatContentService;
import com.sqx.modules.chat.service.ChatConversationService;
import com.sqx.modules.soulmate.auth.dao.SoulmateStaffProfileDao;
import com.sqx.modules.soulmate.auth.entity.SoulmateStaffProfileEntity;
import com.sqx.modules.soulmate.common.exception.SoulmateBizException;
import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.message.dao.SoulmateChatSessionDao;
import com.sqx.modules.soulmate.message.dto.ChatSessionRow;
import com.sqx.modules.soulmate.message.dto.SendChatMessageRequest;
import com.sqx.modules.soulmate.message.entity.SoulmateChatSessionEntity;
import com.sqx.modules.soulmate.message.service.SoulmateChatService;
import com.sqx.modules.soulmate.message.util.MessageFormatUtil;
import com.sqx.modules.soulmate.message.vo.ChatMessageVO;
import com.sqx.modules.soulmate.message.vo.ChatSessionVO;
import com.sqx.modules.soulmate.order.dao.SoulmateOrderDao;
import com.sqx.modules.soulmate.order.entity.SoulmateOrderEntity;
import com.sqx.modules.soulmate.shop.support.SoulmateShopAccessService;
import org.apache.commons.lang.StringUtils;
import org.apache.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SoulmateChatServiceImpl implements SoulmateChatService {

    private static final String ROLE_SHOP = "shop";

    @Autowired
    private SoulmateChatSessionDao chatSessionDao;
    @Autowired
    private SoulmateOrderDao orderDao;
    @Autowired
    private SoulmateStaffProfileDao staffProfileDao;
    @Autowired
    private ChatConversationService chatConversationService;
    @Autowired
    private ChatContentService chatContentService;
    @Autowired
    private UserService userService;
    @Autowired
    private SoulmateShopAccessService shopAccessService;

    @Override
    public PageVo<ChatSessionVO> listSessions(Long userId, String role, String orderNo, int page, int limit) {
        String normalizedRole = ROLE_SHOP.equalsIgnoreCase(role) ? ROLE_SHOP : "user";
        if (StringUtils.isNotBlank(orderNo)) {
            ensureSessionForOrder(userId, normalizedRole, orderNo.trim());
        }
        int safePage = Math.max(page, 1);
        int safeLimit = Math.max(limit, 1);
        int offset = (safePage - 1) * safeLimit;
        List<ChatSessionRow> rows = chatSessionDao.selectSessionPage(userId, normalizedRole, orderNo, offset, safeLimit);
        PageVo<ChatSessionVO> pageVo = new PageVo<>();
        pageVo.setPage(safePage);
        pageVo.setLimit(safeLimit);
        pageVo.setTotal(chatSessionDao.countSessions(userId, normalizedRole, orderNo));
        pageVo.setList(rows.stream().map(row -> toSessionVo(row, normalizedRole)).collect(Collectors.toList()));
        return pageVo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PageVo<ChatMessageVO> listMessages(Long userId, String sessionId, int page, int limit) {
        SoulmateChatSessionEntity session = requireSession(userId, sessionId);

        int safePage = Math.max(page, 1);
        int safeLimit = Math.max(limit, 1);
        String afterTime = resolveClearedAfterTime(userId, session);
        PageUtils pageUtils = chatContentService.selectChatContentPage(
                safePage, safeLimit, session.getChatConversationId(), null, null, null, afterTime);

        PageVo<ChatMessageVO> pageVo = new PageVo<>();
        pageVo.setPage(safePage);
        pageVo.setLimit(safeLimit);
        pageVo.setTotal(pageUtils.getTotalCount());
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> records = (List<Map<String, Object>>) pageUtils.getList();
        if (records == null) {
            pageVo.setList(Collections.emptyList());
            return pageVo;
        }
        List<ChatMessageVO> messages = new ArrayList<>();
        for (Map<String, Object> row : records) {
            messages.add(toMessageVo(row, userId));
        }
        Collections.reverse(messages);
        pageVo.setList(messages);

        // 成功拉到消息后再清未读，避免接口异常时角标闪一下消失
        chatContentService.updateChatContentStatusByUserIdAndChatId(userId, session.getChatConversationId());
        clearConversationFlag(userId, session.getChatConversationId());
        return pageVo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChatMessageVO sendMessage(Long userId, String sessionId, SendChatMessageRequest request) {
        if (request == null || StringUtils.isBlank(request.getContent())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "消息内容不能为空");
        }
        SoulmateChatSessionEntity session = requireSession(userId, sessionId);
        assertSessionMember(userId, session);

        Long peerUserId = userId.equals(session.getUserId()) ? session.getStaffUserId() : session.getUserId();
        if (peerUserId == null) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "会话对方无效");
        }

        String now = MessageFormatUtil.formatFullNow();
        String legacyType = MessageFormatUtil.mapUiTypeToLegacy(request.getType());
        String contentText = request.getContent().trim();

        ChatContent content = new ChatContent();
        content.setChatConversationId(session.getChatConversationId());
        content.setUserId(userId);
        content.setContent(contentText);
        content.setMessageType(legacyType);
        content.setCreateTime(now);
        content.setWidth(request.getWidth());
        content.setHeight(request.getHeight());
        if (request.getDuration() != null) {
            content.setVoiceLength(String.valueOf(request.getDuration()));
        }

        JSONObject pushPayload = new JSONObject();
        pushPayload.put("userId", String.valueOf(peerUserId));
        pushPayload.put("chatConversationId", String.valueOf(session.getChatConversationId()));
        pushPayload.put("content", contentText);
        pushPayload.put("messageType", legacyType);
        pushPayload.put("width", request.getWidth());
        pushPayload.put("height", request.getHeight());
        if (request.getDuration() != null) {
            pushPayload.put("voiceLength", String.valueOf(request.getDuration()));
        }
        pushPayload.put("createTime", now);
        pushPayload.put("fromUserId", String.valueOf(userId));
        pushPayload.put("sessionNo", session.getSessionNo());
        pushPayload.put("orderNo", session.getOrderNo());

        // 先落库（事务内）；WebSocket 必须在 afterCommit 后再推，否则对方立刻拉列表会查不到
        content.setStatus(0);
        chatContentService.save(content);
        pushPayload.put("chatContentId", content.getChatContentId());

        UserEntity sender = userService.selectUserById(userId);
        pushPayload.put("avatar", sender != null ? sender.getAvatar() : "");
        pushPayload.put("userName", sender != null ? sender.getUserName() : "");

        final Long contentId = content.getChatContentId();
        final Long pushPeerUserId = peerUserId;
        final String pushJson = pushPayload.toJSONString();
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    boolean online = AppChatSocket.pushToOnlineUser(String.valueOf(pushPeerUserId), pushJson);
                    if (online && contentId != null) {
                        ChatContent patch = new ChatContent();
                        patch.setChatContentId(contentId);
                        patch.setStatus(1);
                        chatContentService.updateById(patch);
                    }
                }
            });
        } else {
            boolean online = AppChatSocket.pushToOnlineUser(String.valueOf(pushPeerUserId), pushJson);
            if (online) {
                content.setStatus(1);
                chatContentService.updateById(content);
            }
        }

        session.setUpdatedAt(new Date());
        chatSessionDao.updateById(session);
        markPeerConversationUnread(session.getChatConversationId(), peerUserId);
        notifyPeerNewMessage(userId, peerUserId, contentText, legacyType);

        ChatMessageVO vo = new ChatMessageVO();
        vo.setId(String.valueOf(content.getChatContentId()));
        vo.setSender(sender != null ? sender.getUserName() : "我");
        vo.setContent(content.getContent());
        vo.setAvatar(sender != null ? sender.getAvatar() : null);
        vo.setCreateTime(now);
        vo.setTime(MessageFormatUtil.formatDisplayTime(now));
        vo.setType(MessageFormatUtil.mapMessageTypeToUi(content.getMessageType()));
        vo.setSelf(true);
        vo.setRead(true);
        vo.setDuration(request.getDuration());
        vo.setWidth(request.getWidth());
        vo.setHeight(request.getHeight());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clearMessages(Long userId, String sessionId) {
        SoulmateChatSessionEntity session = requireSession(userId, sessionId);
        Long conversationId = session.getChatConversationId();
        if (conversationId == null) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "会话无效");
        }
        // 仅对自己隐藏：写清空水位，不物理删除，对方仍可见
        Date now = new Date();
        if (userId.equals(session.getUserId())) {
            session.setUserClearedAt(now);
        } else if (userId.equals(session.getStaffUserId())) {
            session.setStaffClearedAt(now);
        } else {
            throw new SoulmateBizException(HttpStatus.SC_FORBIDDEN, "无权清空该会话");
        }
        session.setUpdatedAt(now);
        chatSessionDao.updateById(session);
        chatContentService.updateChatContentStatusByUserIdAndChatId(userId, conversationId);
        clearConversationFlag(userId, conversationId);
    }

    private String resolveClearedAfterTime(Long userId, SoulmateChatSessionEntity session) {
        if (userId == null || session == null) {
            return null;
        }
        Date clearedAt = null;
        if (userId.equals(session.getUserId())) {
            clearedAt = session.getUserClearedAt();
        } else if (userId.equals(session.getStaffUserId())) {
            clearedAt = session.getStaffClearedAt();
        }
        if (clearedAt == null) {
            return null;
        }
        String formatted = MessageFormatUtil.formatFull(clearedAt);
        return StringUtils.isBlank(formatted) ? null : formatted;
    }

    /** 标记会话对端有未读（对齐旧版 is_wx_msg / is_send_msg） */
    private void markPeerConversationUnread(Long chatConversationId, Long peerUserId) {
        if (chatConversationId == null || peerUserId == null) {
            return;
        }
        ChatConversation conversation = chatConversationService.getById(chatConversationId);
        if (conversation == null) {
            return;
        }
        conversation.setIsWxMsg(peerUserId.intValue());
        conversation.setIsSendMsg(peerUserId.intValue());
        chatConversationService.updateById(conversation);
    }

    /** App 推送：对方不在聊天页时也能收到提醒 */
    private void notifyPeerNewMessage(Long senderUserId, Long peerUserId, String content, String messageType) {
        UserEntity peer = userService.selectUserById(peerUserId);
        if (peer == null || StringUtils.isBlank(peer.getClientid())) {
            return;
        }
        UserEntity sender = userService.selectUserById(senderUserId);
        String preview = content;
        if ("2".equals(messageType)) {
            preview = "[图片]";
        } else if ("3".equals(messageType)) {
            preview = "[语音]";
        }
        String title = "新消息提醒";
        String body = (sender != null ? sender.getUserName() : "对方") + ":" + preview;
        userService.pushToSingle(title, body, peer.getClientid());
    }

    /**
     * 按订单号查找或创建会话（user/shop 角色 + orderId 关联）
     */
    private SoulmateChatSessionEntity ensureSessionForOrder(Long userId, String role, String orderNo) {
        SoulmateChatSessionEntity existing = chatSessionDao.selectOne(new QueryWrapper<SoulmateChatSessionEntity>()
                .eq("order_no", orderNo)
                .last("LIMIT 1"));
        if (existing != null) {
            assertSessionMember(userId, existing);
            return existing;
        }
        SoulmateOrderEntity order = orderDao.selectOne(new QueryWrapper<SoulmateOrderEntity>()
                .eq("order_no", orderNo)
                .last("LIMIT 1"));
        if (order == null) {
            throw new SoulmateBizException(HttpStatus.SC_NOT_FOUND, "订单不存在");
        }
        SoulmateStaffProfileEntity staff = staffProfileDao.selectOne(new QueryWrapper<SoulmateStaffProfileEntity>()
                .eq("staff_no", order.getStaffNo())
                .last("LIMIT 1"));
        if (staff == null) {
            throw new SoulmateBizException(HttpStatus.SC_NOT_FOUND, "店员不存在");
        }
        Long customerUserId = order.getUserId();
        Long staffUserId = staff.getUserId();
        if (ROLE_SHOP.equals(role)) {
            shopAccessService.requireStaffProfile(userId);
            if (!userId.equals(staffUserId)) {
                throw new SoulmateBizException(HttpStatus.SC_FORBIDDEN, "无权访问该订单会话");
            }
        } else if (!userId.equals(customerUserId)) {
            throw new SoulmateBizException(HttpStatus.SC_FORBIDDEN, "无权访问该订单会话");
        }

        ChatConversation conversation = chatConversationService.selectChatConversation(customerUserId, staffUserId);
        if (conversation == null) {
            conversation = new ChatConversation();
            conversation.setUserId(customerUserId);
            conversation.setFocusedUserId(staffUserId);
            chatConversationService.insertChatConversations(conversation);
            conversation = chatConversationService.selectChatConversation(customerUserId, staffUserId);
        }

        SoulmateChatSessionEntity session = new SoulmateChatSessionEntity();
        session.setSessionNo(MessageFormatUtil.nextSessionNo());
        session.setChatConversationId(conversation.getChatConversationId());
        session.setOrderNo(orderNo);
        session.setStaffNo(order.getStaffNo());
        session.setUserId(customerUserId);
        session.setStaffUserId(staffUserId);
        session.setCreatedAt(new Date());
        session.setUpdatedAt(new Date());
        chatSessionDao.insert(session);
        return session;
    }

    private SoulmateChatSessionEntity requireSession(Long userId, String sessionId) {
        SoulmateChatSessionEntity session = chatSessionDao.selectOne(new QueryWrapper<SoulmateChatSessionEntity>()
                .eq("session_no", sessionId)
                .last("LIMIT 1"));
        if (session == null) {
            throw new SoulmateBizException(HttpStatus.SC_NOT_FOUND, "会话不存在");
        }
        assertSessionMember(userId, session);
        return session;
    }

    private void assertSessionMember(Long userId, SoulmateChatSessionEntity session) {
        if (!userId.equals(session.getUserId()) && !userId.equals(session.getStaffUserId())) {
            throw new SoulmateBizException(HttpStatus.SC_FORBIDDEN, "无权访问该会话");
        }
    }

    private void clearConversationFlag(Long userId, Long chatConversationId) {
        ChatConversation byId = chatConversationService.getById(chatConversationId);
        if (byId == null) {
            return;
        }
        boolean changed = false;
        if (String.valueOf(byId.getIsWxMsg()).equals(String.valueOf(userId))) {
            byId.setIsWxMsg(0);
            changed = true;
        }
        if (String.valueOf(byId.getIsSendMsg()).equals(String.valueOf(userId))) {
            byId.setIsSendMsg(0);
            changed = true;
        }
        if (changed) {
            chatConversationService.updateById(byId);
        }
    }

    private ChatSessionVO toSessionVo(ChatSessionRow row, String role) {
        ChatSessionVO vo = new ChatSessionVO();
        vo.setSessionId(row.getSessionNo());
        vo.setOrderId(row.getOrderNo());
        vo.setStaffId(row.getStaffNo());
        vo.setPeerName(row.getPeerName());
        vo.setPeerAvatar(row.getPeerAvatar());
        vo.setPreview(MessageFormatUtil.previewFromLegacyType(row.getLastMessageType(), row.getLastContent()));
        vo.setTime(MessageFormatUtil.formatDisplayTime(row.getLastMessageTime()));
        vo.setSortAt(MessageFormatUtil.parseToMillis(row.getLastMessageTime()));
        vo.setUnread(row.getUnreadCount());
        vo.setRole(role);
        vo.setChatConversationId(row.getChatConversationId());
        if (ROLE_SHOP.equals(role)) {
            vo.setPeerUserId(row.getUserId() != null ? String.valueOf(row.getUserId()) : null);
        } else {
            vo.setPeerUserId(row.getStaffUserId() != null ? String.valueOf(row.getStaffUserId()) : null);
        }
        return vo;
    }

    private ChatMessageVO toMessageVo(Map<String, Object> row, Long viewerUserId) {
        ChatMessageVO vo = new ChatMessageVO();
        vo.setId(String.valueOf(row.get("chatContentId")));
        Long senderId = parseLong(row.get("userId"));
        vo.setSender(stringVal(row.get("userName")));
        vo.setContent(stringVal(row.get("content")));
        vo.setAvatar(stringVal(row.get("avatar")));
        String createTime = stringVal(row.get("createTime"));
        vo.setCreateTime(createTime);
        vo.setTime(MessageFormatUtil.formatDisplayTime(createTime));
        String legacyType = stringVal(row.get("messageType"));
        vo.setType(MessageFormatUtil.mapMessageTypeToUi(legacyType));
        vo.setSelf(senderId != null && senderId.equals(viewerUserId));
        vo.setRead(Boolean.TRUE.equals(vo.getSelf()) || "1".equals(stringVal(row.get("status"))));
        vo.setWidth(stringVal(row.get("width")));
        vo.setHeight(stringVal(row.get("height")));
        String voiceLength = stringVal(row.get("voiceLength"));
        if (StringUtils.isNotBlank(voiceLength)) {
            try {
                vo.setDuration(Integer.parseInt(voiceLength));
            } catch (NumberFormatException ignored) {
                // ignore
            }
        }
        return vo;
    }

    private Long parseLong(Object val) {
        try {
            return Long.parseLong(stringVal(val));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String stringVal(Object val) {
        return val == null ? "" : String.valueOf(val);
    }
}
