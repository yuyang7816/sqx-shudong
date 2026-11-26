package com.sqx.modules.soulmate.stafflevel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@ApiModel("店员等级")
@TableName("soulmate_staff_level")
public class SoulmateStaffLevelEntity implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("等级名称")
    private String name;

    @TableField("share_rate")
    @ApiModelProperty("店员收益比例（百分比）")
    private BigDecimal shareRate;

    @ApiModelProperty("排序")
    private Integer sort;

    @ApiModelProperty("状态 active/inactive")
    private String status;

    @TableField("created_at")
    private Date createdAt;

    @TableField("updated_at")
    private Date updatedAt;
}
