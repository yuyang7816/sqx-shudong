package com.sqx.modules.soulmate.shop.catalog.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel("服务目录项")
public class ServiceCatalogVO {

    @ApiModelProperty("ID")
    private Long id;

    @ApiModelProperty("业务 key")
    private String serviceKey;

    @ApiModelProperty("服务名称")
    private String name;

    @ApiModelProperty("图标 URL")
    private String iconUrl;

    @ApiModelProperty("时长价格列表")
    private List<ServicePriceItemVO> prices;

    @ApiModelProperty("起步价（最低档）")
    private Double startPrice;

    @ApiModelProperty("排序")
    private Integer sort;

    @ApiModelProperty("状态")
    private String status;

    @ApiModelProperty("店员是否开启（店员端/下单过滤用）")
    private Boolean enabled;

    @ApiModelProperty("更新时间")
    private String updatedAt;
}
