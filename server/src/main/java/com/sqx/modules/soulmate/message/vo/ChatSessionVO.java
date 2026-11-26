package com.sqx.modules.soulmate.message.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 聊天会话 VO
 */
@Data
@ApiModel("聊天会话")
public class ChatSessionVO {

    @ApiModelProperty("会话业务编号")
    private String sessionId;

    @ApiModelProperty("订单业务编号")
    private String orderId;

    @ApiModelProperty("店员业务编号")
    private String staffId;

    @ApiModelProperty("对方昵称")
    private String peerName;

    @ApiModelProperty("对方头像")
    private String peerAvatar;

    @ApiModelProperty("最后一条消息摘要")
    private String preview;

    @ApiModelProperty("最后消息时间（展示）")
    private String time;

    @ApiModelProperty("最后消息时间戳毫秒（排序用）")
    private Long sortAt;

    @ApiModelProperty("未读数")
    private Integer unread;

    @ApiModelProperty("角色 user|shop")
    private String role;

    @ApiModelProperty("对方用户 ID（WebSocket 推送用）")
    private String peerUserId;

    @ApiModelProperty("底层 chat_conversation 主键")
    private Long chatConversationId;
}
