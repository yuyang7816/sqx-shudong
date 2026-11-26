package com.sqx.modules.soulmate.message.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 聊天消息 VO（对齐 uniapp mock：sender、content、time、type）
 */
@Data
@ApiModel("聊天消息")
public class ChatMessageVO {

    @ApiModelProperty("消息 ID")
    private String id;

    @ApiModelProperty("发送方昵称")
    private String sender;

    @ApiModelProperty("消息内容")
    private String content;

    @ApiModelProperty("展示时间 HH:mm")
    private String time;

    @ApiModelProperty("原始创建时间 yyyy-MM-dd HH:mm:ss（排序用）")
    private String createTime;

    @ApiModelProperty("消息类型 text|voice|card|image")
    private String type;

    @ApiModelProperty("是否本人发送（兼容 mock.self）")
    private Boolean self;

    @ApiModelProperty("是否已读")
    private Boolean read;

    @ApiModelProperty("语音时长（秒）")
    private Integer duration;

    @ApiModelProperty("图片宽度")
    private String width;

    @ApiModelProperty("图片高度")
    private String height;

    @ApiModelProperty("发送方头像")
    private String avatar;
}
