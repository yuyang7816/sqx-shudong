package com.sqx.modules.soulmate.share.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("分享好友元数据")
public class ShareMetaVO {
    @ApiModelProperty("海报背景图（首页装修·背景图 classify=5）")
    private String posterBgUrl;
    @ApiModelProperty("用户昵称")
    private String nickname;
    @ApiModelProperty("用户头像")
    private String avatar;
    @ApiModelProperty("用户邀请码")
    private String invitationCode;
    @ApiModelProperty("上级邀请码")
    private String inviterCode;
    @ApiModelProperty("已邀请人数")
    private Integer inviteCount;
    @ApiModelProperty("H5 分享链接（含邀请码，指向首页）")
    private String h5ShareUrl;
    @ApiModelProperty("小程序码图片地址（仅小程序海报使用）")
    private String mpQrUrl;
    @ApiModelProperty("普通二维码图片地址（H5/App 海报使用，内容为 h5ShareUrl）")
    private String h5QrUrl;
    @ApiModelProperty("分享标题")
    private String shareTitle;
    @ApiModelProperty("分享文案")
    private String shareText;
}
