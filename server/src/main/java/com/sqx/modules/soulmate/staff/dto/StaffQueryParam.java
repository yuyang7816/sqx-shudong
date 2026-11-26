package com.sqx.modules.soulmate.staff.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 店员列表筛选参数
 */
@Data
@ApiModel("店员列表筛选")
public class StaffQueryParam {

    @ApiModelProperty("性别筛选 male|female|all")
    private String gender;

    @ApiModelProperty("星座 key，如 gemini")
    private String zodiac;

    @ApiModelProperty("地区 key，如 shanghai")
    private String region;

    @ApiModelProperty("服务类型 key，如 chat")
    private String service;

    @ApiModelProperty("仅在线 true/false")
    private Boolean onlineOnly;

    @ApiModelProperty("关键词")
    private String keyword;

    @ApiModelProperty("页码")
    private Integer page;

    @ApiModelProperty("每页条数")
    private Integer limit;
}
