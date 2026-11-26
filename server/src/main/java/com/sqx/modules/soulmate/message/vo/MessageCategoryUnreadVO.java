package com.sqx.modules.soulmate.message.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 消息分类未读统计
 */
@Data
@ApiModel("消息分类未读")
public class MessageCategoryUnreadVO {

    @ApiModelProperty("分类 chat|system|tip|eval")
    private String type;

    @ApiModelProperty("展示名")
    private String label;

    @ApiModelProperty("未读数量")
    private int unreadCount;
}
