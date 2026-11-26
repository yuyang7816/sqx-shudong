package com.sqx.modules.soulmate.staffapplication.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 管理端店员申请列表项
 */
@Data
@ApiModel("管理端店员申请")
public class StaffApplicationAdminVO {

    @ApiModelProperty("申请业务编号")
    private String applyNo;

    @ApiModelProperty("申请人用户 ID")
    private String userId;

    @ApiModelProperty("申请人手机号")
    private String phone;

    @ApiModelProperty("申请昵称")
    private String nickname;

    @ApiModelProperty("真实姓名")
    private String realName;

    @ApiModelProperty("性别")
    private String gender;

    @ApiModelProperty("年龄")
    private String age;

    @ApiModelProperty("个性签名")
    private String signature;

    @ApiModelProperty("主图")
    private String mainPhoto;

    @ApiModelProperty("附加照片")
    private java.util.List<String> extraPhotos;

    @ApiModelProperty("状态")
    private String status;

    @ApiModelProperty("状态文案")
    private String statusText;

    @ApiModelProperty("提交时间")
    private String submitTime;

    @ApiModelProperty("审核备注")
    private String auditRemark;

    @ApiModelProperty("审核时间")
    private String auditTime;
}
