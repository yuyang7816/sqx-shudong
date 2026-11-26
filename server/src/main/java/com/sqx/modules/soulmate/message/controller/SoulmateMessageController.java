package com.sqx.modules.soulmate.message.controller;

import com.sqx.modules.app.annotation.Login;
import com.sqx.modules.app.annotation.LoginUser;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.message.dto.MarkMessageReadRequest;
import com.sqx.modules.soulmate.message.service.SoulmateMessageService;
import com.sqx.modules.soulmate.message.vo.MessageCenterVO;
import com.sqx.modules.soulmate.message.vo.MessageItemVO;
import com.sqx.modules.soulmate.message.vo.MessageUnreadVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Soulmate 消息中心 REST（聚合 chat/system/tip/eval）
 */
@RestController
@RequestMapping("/messages")
@Api(value = "Soulmate消息中心", tags = {"Soulmate消息中心"})
public class SoulmateMessageController {

    @Autowired
    private SoulmateMessageService messageService;

    @GetMapping("/center")
    @Login
    @ApiOperation("消息中心首页（四类未读 + 混合预览）")
    public SoulmateResult<MessageCenterVO> center(
            @LoginUser UserEntity user,
            @RequestParam(defaultValue = "user") String role) {
        return SoulmateResult.ok(messageService.getCenter(user.getUserId(), role));
    }

    @GetMapping("/unread")
    @Login
    @ApiOperation("未读角标汇总（App 轮询专用，不含预览列表）")
    public SoulmateResult<MessageUnreadVO> unread(
            @LoginUser UserEntity user,
            @RequestParam(defaultValue = "user") String role) {
        return SoulmateResult.ok(messageService.getUnread(user.getUserId(), role));
    }

    @GetMapping("/feed")
    @Login
    @ApiOperation("消息中心混合动态流（私聊+通知分页）")
    public SoulmateResult<PageVo<MessageItemVO>> feed(
            @LoginUser UserEntity user,
            @RequestParam(defaultValue = "user") String role,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "15") Integer limit) {
        return SoulmateResult.ok(messageService.listFeed(user.getUserId(), role, page, limit));
    }

    @GetMapping("/category")
    @Login
    @ApiOperation("按分类分页列表（role=user|shop，type=chat|system|tip|eval）")
    public SoulmateResult<PageVo<MessageItemVO>> category(
            @LoginUser UserEntity user,
            @RequestParam(defaultValue = "user") String role,
            @RequestParam(defaultValue = "chat") String type,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "15") Integer limit) {
        return SoulmateResult.ok(messageService.listCategory(user.getUserId(), role, type, page, limit));
    }

    @PostMapping("/read")
    @Login
    @ApiOperation("标记消息已读（chat 传 sessionId；其余传 messageIds + category）")
    public SoulmateResult<Void> markRead(
            @LoginUser UserEntity user,
            @RequestBody MarkMessageReadRequest request) {
        messageService.markRead(user.getUserId(), request);
        return SoulmateResult.ok();
    }

    @PostMapping("/read-all")
    @Login
    @ApiOperation("消息中心全部已读（四类通知 + 私聊未读）")
    public SoulmateResult<Void> markAllRead(@LoginUser UserEntity user) {
        messageService.markAllRead(user.getUserId());
        return SoulmateResult.ok();
    }
}
