package com.sqx.modules.soulmate.staff.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 打赏/表白礼物 VO
 */
@Data
@ApiModel("礼物项")
public class StaffGiftVO {

    @ApiModelProperty("礼物业务 ID")
    private String id;

    @ApiModelProperty("礼物名称")
    private String name;

    @ApiModelProperty("金币价格")
    private Integer coins;

    @ApiModelProperty("分类文案")
    private String cat;

    @ApiModelProperty("现金价展示")
    private String price;

    @ApiModelProperty("礼物图片")
    private String image;
}
