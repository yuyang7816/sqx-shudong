package com.sqx.modules.soulmate.message.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 消息未读角标（轻量轮询）
 */
@Data
@ApiModel("消息未读汇总")
public class MessageUnreadVO {

    @ApiModelProperty("未读总数")
    private int unreadTotal;

    @ApiModelProperty("四类分类未读数")
    private List<MessageCategoryUnreadVO> categories;
}
