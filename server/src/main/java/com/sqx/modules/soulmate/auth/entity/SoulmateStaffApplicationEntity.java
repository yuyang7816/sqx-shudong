package com.sqx.modules.soulmate.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * Soulmate 成为店员申请（soulmate_staff_application）
 */
@Data
@ApiModel("Soulmate店员申请")
@TableName("soulmate_staff_application")
public class SoulmateStaffApplicationEntity implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("apply_no")
    private String applyNo;

    @TableField("user_id")
    private Long userId;

    private String nickname;

    @ApiModelProperty("性别展示文案，如小姐姐/小哥哥")
    private String gender;

    @ApiModelProperty("年龄")
    private Integer age;

    @ApiModelProperty("个性签名")
    private String signature;

    @TableField("real_name")
    @ApiModelProperty("真实姓名")
    private String realName;

    @TableField("main_photo")
    @ApiModelProperty("主照片路径")
    private String mainPhoto;

    @TableField("extra_photos")
    @ApiModelProperty("附加照片 JSON 数组")
    private String extraPhotos;

    @ApiModelProperty("申请状态 pending/approved/rejected")
    private String status;

    @TableField("status_text")
    @ApiModelProperty("状态展示文案")
    private String statusText;

    private String phone;

    @TableField("audit_remark")
    @ApiModelProperty("审核备注")
    private String auditRemark;

    @TableField("audit_time")
    @ApiModelProperty("审核时间")
    private Date auditTime;

    @TableField("submit_time")
    private Date submitTime;
}
