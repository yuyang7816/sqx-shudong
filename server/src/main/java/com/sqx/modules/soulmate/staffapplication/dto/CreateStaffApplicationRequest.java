package com.sqx.modules.soulmate.staffapplication.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 成为店员申请提交（对齐 uniapp pages/staff/apply）
 */
@Data
@ApiModel("店员申请提交")
public class CreateStaffApplicationRequest {

    @ApiModelProperty("圈名/昵称")
    private String nickname;

    @ApiModelProperty("性别展示文案")
    private String gender;

    @ApiModelProperty("年龄")
    private String age;

    @ApiModelProperty("个性签名")
    private String signature;

    @ApiModelProperty("真实姓名")
    private String realName;

    @ApiModelProperty("联系电话")
    private String phone;

    @ApiModelProperty("短信验证码")
    private String smsCode;

    @ApiModelProperty("主照片路径")
    private String mainPhoto;

    @ApiModelProperty("附加照片路径列表")
    private List<String> extraPhotos;
}
