package com.sqx.modules.soulmate.message.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 发送聊天消息请求
 */
@Data
@ApiModel("发送聊天消息")
public class SendChatMessageRequest {

    @ApiModelProperty("消息内容")
    private String content;

    @ApiModelProperty("消息类型 text|voice|card|image")
    private String type;

    @ApiModelProperty("语音时长（秒）")
    private Integer duration;

    @ApiModelProperty("图片宽度")
    private String width;

    @ApiModelProperty("图片高度")
    private String height;

    @ApiModelProperty("关联订单号（首次发消息时可创建会话）")
    private String orderId;

    @ApiModelProperty("角色 user|shop")
    private String role;
}
