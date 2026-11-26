package com.sqx.modules.soulmate.shop.catalog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
@ApiModel("店员服务开关")
@TableName("soulmate_staff_service")
public class SoulmateStaffServiceEntity implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("staff_no")
    @ApiModelProperty("店员编号")
    private String staffNo;

    @TableField("service_id")
    @ApiModelProperty("服务目录 ID")
    private Long serviceId;

    @ApiModelProperty("是否开启 0否 1是")
    private Integer enabled;

    @TableField("updated_at")
    private Date updatedAt;
}
