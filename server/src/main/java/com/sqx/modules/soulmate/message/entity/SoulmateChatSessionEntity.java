package com.sqx.modules.soulmate.message.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * Soulmate 聊天会话（关联订单与 chat_conversation）
 */
@Data
@TableName("soulmate_chat_session")
@ApiModel("Soulmate 聊天会话")
public class SoulmateChatSessionEntity {

    @TableId(type = IdType.AUTO)
    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("会话业务编号")
    private String sessionNo;

    @ApiModelProperty("关联 chat_conversation 主键")
    private Long chatConversationId;

    @ApiModelProperty("订单业务编号")
    private String orderNo;

    @ApiModelProperty("店员业务编号")
    private String staffNo;

    @ApiModelProperty("下单用户 ID")
    private Long userId;

    @ApiModelProperty("店员用户 ID")
    private Long staffUserId;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    private Date updatedAt;

    @ApiModelProperty("用户侧清空水位（仅对该用户隐藏此前消息）")
    private Date userClearedAt;

    @ApiModelProperty("店员侧清空水位（仅对该店员隐藏此前消息）")
    private Date staffClearedAt;
}
