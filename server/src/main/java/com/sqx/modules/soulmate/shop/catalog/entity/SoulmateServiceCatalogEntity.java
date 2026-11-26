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
@ApiModel("全局服务目录")
@TableName("soulmate_service_catalog")
public class SoulmateServiceCatalogEntity implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("service_key")
    @ApiModelProperty("业务 key")
    private String serviceKey;

    @ApiModelProperty("服务名称")
    private String name;

    @TableField("icon_url")
    @ApiModelProperty("图标 URL")
    private String iconUrl;

    @TableField("prices_json")
    @ApiModelProperty("时长价格 JSON")
    private String pricesJson;

    @ApiModelProperty("排序")
    private Integer sort;

    @ApiModelProperty("状态 active/inactive")
    private String status;

    @TableField("created_at")
    private Date createdAt;

    @TableField("updated_at")
    private Date updatedAt;
}
