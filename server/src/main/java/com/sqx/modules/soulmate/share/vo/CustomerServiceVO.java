package com.sqx.modules.soulmate.share.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("客服配置")
public class CustomerServiceVO {
    @ApiModelProperty("客服方式 1企业微信 2客服微信号")
    private String mode;
    @ApiModelProperty("企业微信客服链接（mode=1）")
    private String corpLink;
    @ApiModelProperty("企业微信 AppId（mode=1）")
    private String corpAppId;
    @ApiModelProperty("客服微信号（mode=2）")
    private String wechatId;
}
