package com.sqx.modules.soulmate.confession.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 表白墙卡片 VO（对齐 uniapp mock confessionCards）
 */
@Data
@ApiModel("表白墙卡片")
public class ConfessionCardVO {

    @ApiModelProperty("表白业务编号")
    private String id;

    @ApiModelProperty("表白人展示名（匿名时为「匿名」）")
    private String from;

    @ApiModelProperty("目标店员展示名")
    private String to;

    @ApiModelProperty("发布时间 yyyy-MM-dd HH:mm")
    private String time;

    @ApiModelProperty("状态展示文案，如对方已收到")
    private String status;

    @ApiModelProperty("表白文案")
    private String content;

    @ApiModelProperty("礼物名称")
    private String gift;

    @ApiModelProperty("礼物分类")
    private String giftCat;

    @ApiModelProperty("现金价展示")
    private String price;

    @ApiModelProperty("是否匿名")
    private Boolean anonymous;

    // 任务契约别名，与 from/to/gift 同值
    @ApiModelProperty("表白人展示名")
    private String fromName;

    @ApiModelProperty("目标店员展示名")
    private String toName;

    @ApiModelProperty("礼物名称")
    private String giftName;

    @ApiModelProperty("表白人头像")
    private String fromAvatar;

    @ApiModelProperty("目标店员头像")
    private String toAvatar;

    @ApiModelProperty("礼物图片")
    private String giftImage;
}
