package com.sqx.modules.soulmate.message.controller;

import com.sqx.modules.app.annotation.Login;
import com.sqx.modules.app.annotation.LoginUser;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.message.dto.SendChatMessageRequest;
import com.sqx.modules.soulmate.message.service.SoulmateChatService;
import com.sqx.modules.soulmate.message.vo.ChatMessageVO;
import com.sqx.modules.soulmate.message.vo.ChatSessionVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Soulmate 聊天 REST（复用 chat_conversation/chat_content + WebSocket）
 *
 * <p>WebSocket 连接：{@code ws://{host}:{port}/sqx_fast/chatSocket/{userId}}
 * <br>心跳：发送 {@code HeartBeat} 字符串
 * <br>发消息 JSON：{@code {"userId":"对方userId","chatConversationId":"会话ID","content":"文本","messageType":"1"}}
 * <br>messageType：1 文本 / 2 图片 / 3 语音
 */
@RestController
@RequestMapping("/chats")
@Api(value = "Soulmate聊天", tags = {"Soulmate聊天"})
public class SoulmateChatController {

    @Autowired
    private SoulmateChatService chatService;

    @GetMapping("/sessions")
    @Login
    @ApiOperation("聊天会话列表（role+orderId 关联；orderNo 可选用于查找/创建）")
    public SoulmateResult<PageVo<ChatSessionVO>> sessions(
            @LoginUser UserEntity user,
            @RequestParam(defaultValue = "user") String role,
            @RequestParam(required = false) String orderNo,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer limit) {
        return SoulmateResult.ok(chatService.listSessions(user.getUserId(), role, orderNo, page, limit));
    }

    @GetMapping("/{sessionId}/messages")
    @Login
    @ApiOperation("会话消息分页（进入时清未读）")
    public SoulmateResult<PageVo<ChatMessageVO>> messages(
            @LoginUser UserEntity user,
            @PathVariable("sessionId") String sessionId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer limit) {
        return SoulmateResult.ok(chatService.listMessages(user.getUserId(), sessionId, page, limit));
    }

    @PostMapping("/{sessionId}/messages")
    @Login
    @ApiOperation("发送聊天消息（REST；实时推送可走 WebSocket）")
    public SoulmateResult<ChatMessageVO> sendMessage(
            @LoginUser UserEntity user,
            @PathVariable("sessionId") String sessionId,
            @RequestBody SendChatMessageRequest request) {
        return SoulmateResult.ok(chatService.sendMessage(user.getUserId(), sessionId, request));
    }

    @DeleteMapping("/{sessionId}/messages")
    @Login
    @ApiOperation("清空当前会话聊天记录（仅对自己隐藏，对方仍可见）")
    public SoulmateResult<Void> clearMessages(
            @LoginUser UserEntity user,
            @PathVariable("sessionId") String sessionId) {
        chatService.clearMessages(user.getUserId(), sessionId);
        return SoulmateResult.ok();
    }
}
