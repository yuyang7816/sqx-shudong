package com.sqx.modules.soulmate.message.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * Soulmate 系统/打赏/评价通知
 */
@Data
@TableName("soulmate_notify_message")
@ApiModel("Soulmate 通知消息")
public class SoulmateNotifyMessageEntity {

    @TableId(type = IdType.AUTO)
    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("消息业务编号")
    private String messageNo;

    @ApiModelProperty("接收用户 ID")
    private Long userId;

    @ApiModelProperty("受众角色 user|shop")
    private String audienceRole;

    @ApiModelProperty("分类 system|tip|eval")
    private String category;

    @ApiModelProperty("标题")
    private String title;

    @ApiModelProperty("摘要")
    private String preview;

    @ApiModelProperty("跳转路由")
    private String linkRoute;

    @ApiModelProperty("关联业务键")
    private String bizRef;

    @ApiModelProperty("是否已读 0否 1是")
    private Integer isRead;

    @ApiModelProperty("创建时间")
    private Date createdAt;
}
