package com.sqx.modules.chat.controller.app;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.chat.entity.ChatContent;
import com.sqx.modules.chat.service.ChatContentService;
import com.sqx.modules.common.service.CommonInfoService;
import com.sqx.modules.utils.SenInfoCheckUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.websocket.OnClose;
import javax.websocket.OnError;
import javax.websocket.OnMessage;
import javax.websocket.OnOpen;
import javax.websocket.Session;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Component
@ServerEndpoint("/chatSocket/{userId}")
public class AppChatSocket {

    /** 空闲超时：超过该时间无任何帧（含心跳）则由容器关闭；客户端应 ≤20s 心跳 */
    private static final long MAX_IDLE_TIMEOUT_MS = 90_000L;

    private static final AtomicInteger ONLINE_NUMBER = new AtomicInteger(0);
    private static final Map<String, AppChatSocket> CLIENTS = new ConcurrentHashMap<>();
    private static final ThreadLocal<SimpleDateFormat> SDF = ThreadLocal.withInitial(
            () -> new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));

    private Session session;
    private String userId;
    private volatile long lastHeartbeatAt;

    private static ChatContentService chatContentService;
    private static UserService userService;
    private static CommonInfoService commonInfoService;

    @Autowired
    public void setWxChatContentService(ChatContentService chatContentService, UserService userService,
                                        CommonInfoService commonInfoService) {
        AppChatSocket.chatContentService = chatContentService;
        AppChatSocket.userService = userService;
        AppChatSocket.commonInfoService = commonInfoService;
    }

    @OnOpen
    public void onOpen(@PathParam("userId") String userId, Session session) {
        this.userId = userId;
        this.session = session;
        this.lastHeartbeatAt = System.currentTimeMillis();
        try {
            session.setMaxIdleTimeout(MAX_IDLE_TIMEOUT_MS);
        } catch (Exception e) {
            log.warn("设置 WebSocket 空闲超时失败 userId={}", userId, e);
        }

        AppChatSocket previous = CLIENTS.put(userId, this);
        if (previous != null && previous != this) {
            try {
                if (previous.session != null && previous.session.isOpen()) {
                    previous.session.close();
                }
            } catch (Exception e) {
                log.warn("关闭旧聊天连接失败 userId={}", userId, e);
            }
        } else {
            ONLINE_NUMBER.incrementAndGet();
        }
        log.info("聊天 WebSocket 连接 userId={} 当前在线人数={}", userId, ONLINE_NUMBER.get());
    }

    @OnError
    public void onError(Session session, Throwable error) {
        String msg = error == null ? "" : String.valueOf(error.getMessage());
        if (msg.contains("Connection reset") || msg.contains("Broken pipe") || msg.contains("closed")) {
            log.warn("聊天 WebSocket 连接中断 userId={} msg={}", userId, msg);
            return;
        }
        log.error("聊天 WebSocket 异常 userId={}", userId, error);
    }

    @OnClose
    public void onClose() {
        AppChatSocket current = CLIENTS.get(userId);
        if (current == this) {
            CLIENTS.remove(userId);
            ONLINE_NUMBER.updateAndGet(n -> Math.max(0, n - 1));
        }
        log.info("聊天 WebSocket 关闭 userId={} 当前在线人数={}", userId, ONLINE_NUMBER.get());
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        try {
            if (isHeartbeat(message)) {
                lastHeartbeatAt = System.currentTimeMillis();
                replyText(message);
                return;
            }

            JSONObject jsonObject = JSON.parseObject(message);
            String textMessage = jsonObject.getString("content");
            String messageType = jsonObject.getString("messageType");
            String width = jsonObject.getString("width");
            String height = jsonObject.getString("height");
            String voiceLength = jsonObject.getString("voiceLength");
            String targetUserId = jsonObject.getString("userId");
            String chatConversationId = jsonObject.getString("chatConversationId");
            chatContentService.updateChatContentStatusByUserIdAndChatId(
                    Long.parseLong(this.userId), Long.parseLong(chatConversationId));

            ChatContent wxChatContent = new ChatContent();
            wxChatContent.setChatConversationId(Long.parseLong(chatConversationId));
            wxChatContent.setUserId(Long.parseLong(this.userId));
            wxChatContent.setWidth(width);
            wxChatContent.setHeight(height);
            wxChatContent.setVoiceLength(voiceLength);
            wxChatContent.setContent(textMessage);
            wxChatContent.setMessageType(messageType);
            String createTime = formatNow();
            wxChatContent.setCreateTime(createTime);
            wxChatContent.setStatus(0);
            chatContentService.save(wxChatContent);

            JSONObject push = jsonObject == null ? new JSONObject() : new JSONObject(jsonObject);
            push.put("chatContentId", wxChatContent.getChatContentId());
            push.put("createTime", createTime);
            push.put("fromUserId", this.userId);
            boolean delivered = pushToOnlineUser(targetUserId, push.toJSONString());
            if (delivered) {
                wxChatContent.setStatus(1);
                chatContentService.updateById(wxChatContent);
            }

            UserEntity userEntity = userService.selectUserById(Long.parseLong(targetUserId));
            if (userEntity != null && StringUtils.isNotBlank(userEntity.getClientid())) {
                UserEntity user = userService.selectUserById(Long.parseLong(this.userId));
                String pushText = textMessage;
                if ("2".equals(messageType)) {
                    pushText = "[图片]";
                } else if ("3".equals(messageType)) {
                    pushText = "[语音]";
                }
                userService.pushToSingle("新消息提醒", user.getUserName() + ":" + pushText, userEntity.getClientid());
            }

            if (userEntity != null && !delivered) {
                String value = commonInfoService.findOne(240).getValue();
                List<String> msgList = new ArrayList<>();
                msgList.add("未读消息通知");
                msgList.add("您有未读消息，赶快上线查看吧！");
                SenInfoCheckUtil.sendMsg(userEntity.getOpenId(), value, msgList, 3);
            }
        } catch (Exception e) {
            log.error("处理聊天 WebSocket 消息失败 userId={}", userId, e);
        }
    }

    private boolean isHeartbeat(String message) {
        if (StringUtils.isBlank(message)) {
            return false;
        }
        String trimmed = message.trim();
        return "HeartBeat".equals(trimmed) || "ping".equalsIgnoreCase(trimmed) || "pong".equalsIgnoreCase(trimmed);
    }

    private static String formatNow() {
        return SDF.get().format(new Date());
    }

    private void replyText(String text) {
        if (session == null || !session.isOpen()) {
            return;
        }
        try {
            session.getAsyncRemote().sendText(text);
        } catch (Exception e) {
            log.warn("回写心跳失败 userId={}", userId, e);
        }
    }

    public void sendMessageTo(String message, String toUserName) throws IOException {
        AppChatSocket item = CLIENTS.get(toUserName);
        if (item != null && item.session != null && item.session.isOpen()) {
            item.session.getAsyncRemote().sendText(message);
        }
    }

    public void sendMessageAll(String message, String fromUserName) throws IOException {
        for (AppChatSocket item : CLIENTS.values()) {
            if (item.session != null && item.session.isOpen()) {
                item.session.getAsyncRemote().sendText(message);
            }
        }
    }

    /**
     * 服务端主动推送给在线用户（REST 发消息等场景）
     */
    public static boolean pushToOnlineUser(String toUserId, String messageJson) {
        if (StringUtils.isBlank(toUserId) || StringUtils.isBlank(messageJson)) {
            return false;
        }
        AppChatSocket chatSocket = CLIENTS.get(toUserId);
        if (chatSocket == null || chatSocket.session == null || !chatSocket.session.isOpen()) {
            return false;
        }
        try {
            chatSocket.session.getAsyncRemote().sendText(messageJson);
            return true;
        } catch (Exception e) {
            log.error("推送聊天消息失败 toUserId={}", toUserId, e);
            if (CLIENTS.get(toUserId) == chatSocket) {
                CLIENTS.remove(toUserId);
                ONLINE_NUMBER.updateAndGet(n -> Math.max(0, n - 1));
            }
            return false;
        }
    }

    public static boolean isUserOnline(String userId) {
        if (StringUtils.isBlank(userId)) {
            return false;
        }
        AppChatSocket socket = CLIENTS.get(userId);
        return socket != null && socket.session != null && socket.session.isOpen();
    }

    public static synchronized int getOnlineCount() {
        return ONLINE_NUMBER.get();
    }
}
