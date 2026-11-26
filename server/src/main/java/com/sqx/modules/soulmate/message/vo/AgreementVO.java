package com.sqx.modules.soulmate.message.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 用户协议/隐私政策 VO
 */
@Data
@ApiModel("协议文档")
public class AgreementVO {

    @ApiModelProperty("标题")
    private String title;

    @ApiModelProperty("引言")
    private String intro;

    @ApiModelProperty("CMS 富文本 HTML")
    private String htmlContent;

    @ApiModelProperty("服务说明")
    private String serviceDesc;

    @ApiModelProperty("用户行为规范")
    private List<String> conductRules;

    @ApiModelProperty("充值说明卡片")
    private List<AgreementRechargeCardVO> rechargeCards;

    @ApiModelProperty("隐私说明")
    private String privacyText;

    @ApiModelProperty("更新日期")
    private String updateDate;

    @ApiModelProperty("版本号")
    private String version;
}
