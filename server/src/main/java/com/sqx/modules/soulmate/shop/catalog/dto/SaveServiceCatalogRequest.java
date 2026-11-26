package com.sqx.modules.soulmate.shop.catalog.dto;

import com.sqx.modules.soulmate.shop.catalog.vo.ServicePriceItemVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel("保存服务目录")
public class SaveServiceCatalogRequest {

    @ApiModelProperty("业务 key，新增必填")
    private String serviceKey;

    @ApiModelProperty("服务名称")
    private String name;

    @ApiModelProperty("图标 URL")
    private String iconUrl;

    @ApiModelProperty("时长价格")
    private List<ServicePriceItemVO> prices;

    @ApiModelProperty("排序")
    private Integer sort;

    @ApiModelProperty("状态 active/inactive")
    private String status;
}
