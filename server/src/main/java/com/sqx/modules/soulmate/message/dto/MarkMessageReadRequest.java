package com.sqx.modules.soulmate.message.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 标记消息已读请求
 */
@Data
@ApiModel("标记消息已读")
public class MarkMessageReadRequest {

    @ApiModelProperty("消息业务编号列表（system/tip/eval）")
    private List<String> messageIds;

    @ApiModelProperty("聊天会话业务编号（chat 分类）")
    private String sessionId;

    @ApiModelProperty("消息分类 chat|system|tip|eval")
    private String category;
}
