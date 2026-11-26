package com.sqx.modules.app.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @description user_follow
 * @author liyuan
 * @date 2021-08-12
 */
@Data
@ApiModel("user_follow")
public class UserFollow implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    /**
     * id
     */
    @ApiModelProperty("id")
    private Long followId;

    /**
     * 用户id
     */
    @ApiModelProperty("用户id")
    private Long userId;

    /**
     * 关注用户id
     */
    @ApiModelProperty("关注用户id")
    private Long followUserId;

    @ApiModelProperty("店员业务编号快照")
    private String staffNo;

    @ApiModelProperty("店员展示名快照")
    private String staffName;

    @ApiModelProperty("店员头像快照")
    private String staffAvatar;

    @ApiModelProperty("店员语录快照")
    private String staffQuote;

    @ApiModelProperty("店员标签 JSON 快照")
    private String staffTagsJson;

    @ApiModelProperty("收藏时在线状态")
    private Integer staffOnline;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    private String createTime;

    public UserFollow() {}
}
