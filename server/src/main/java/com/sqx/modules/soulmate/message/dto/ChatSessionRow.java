package com.sqx.modules.soulmate.message.dto;

import lombok.Data;

/**
 * 聊天会话列表查询行
 */
@Data
public class ChatSessionRow {

    private String sessionNo;
    private String orderNo;
    private String staffNo;
    private Long chatConversationId;
    private Long userId;
    private Long staffUserId;
    private String peerName;
    private String peerAvatar;
    private String lastContent;
    private String lastMessageType;
    private String lastMessageTime;
    private Integer unreadCount;
}
