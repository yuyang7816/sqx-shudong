package com.sqx.modules.soulmate.message.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 消息中心聚合响应
 */
@Data
@ApiModel("消息中心")
public class MessageCenterVO {

    @ApiModelProperty("未读总数")
    private int unreadTotal;

    @ApiModelProperty("四类分类未读数")
    private List<MessageCategoryUnreadVO> categories;

    @ApiModelProperty("首页混合预览列表")
    private List<MessageItemVO> previewList;
}
