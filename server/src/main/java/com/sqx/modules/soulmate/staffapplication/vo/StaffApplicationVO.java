package com.sqx.modules.soulmate.staffapplication.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 店员申请详情（对齐 uniapp mock 草稿字段）
 */
@Data
@ApiModel("店员申请")
public class StaffApplicationVO {

    @ApiModelProperty("申请业务编号")
    private String applyNo;

    @ApiModelProperty("圈名/昵称")
    private String nickname;

    @ApiModelProperty("性别")
    private String gender;

    @ApiModelProperty("年龄")
    private String age;

    @ApiModelProperty("个性签名")
    private String signature;

    @ApiModelProperty("真实姓名")
    private String realName;

    @ApiModelProperty("联系电话")
    private String phone;

    @ApiModelProperty("主照片")
    private String mainPhoto;

    @ApiModelProperty("附加照片")
    private List<String> extraPhotos;

    @ApiModelProperty("状态 pending/approved/rejected")
    private String status;

    @ApiModelProperty("状态展示文案")
    private String statusText;

    @ApiModelProperty("提交时间")
    private String submitTime;

    @ApiModelProperty("审核备注")
    private String auditRemark;

    @ApiModelProperty("审核时间")
    private String auditTime;
}
