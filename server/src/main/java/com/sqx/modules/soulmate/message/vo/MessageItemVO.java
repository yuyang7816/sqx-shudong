package com.sqx.modules.soulmate.message.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 消息列表项（对齐 uniapp mock 结构）
 */
@Data
@ApiModel("消息列表项")
public class MessageItemVO {

    @ApiModelProperty("消息/会话业务 ID")
    private String id;

    @ApiModelProperty("类型 chat|system|tip|eval")
    private String type;

    @ApiModelProperty("标题")
    private String title;

    @ApiModelProperty("摘要预览")
    private String preview;

    @ApiModelProperty("展示时间")
    private String time;

    @ApiModelProperty("排序时间戳毫秒")
    private Long sortAt;

    @ApiModelProperty("是否未读")
    private Boolean unread;

    @ApiModelProperty("关联订单号（chat）")
    private String orderId;

    @ApiModelProperty("关联店员业务编号（chat）")
    private String staffId;

    @ApiModelProperty("对方头像（chat）")
    private String avatar;

    @ApiModelProperty("聊天视角 user|shop（仅 chat，统一收件箱内区分会话身份）")
    private String chatRole;

    @ApiModelProperty("跳转路由（system/tip/eval）")
    private String linkRoute;

    @ApiModelProperty("图标名（前端 u-icon）")
    private String icon;

    @ApiModelProperty("图标颜色")
    private String iconColor;

    @ApiModelProperty("图标背景色")
    private String iconBg;
}
