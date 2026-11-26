package com.sqx.modules.soulmate.shop.profile.dto;

import com.sqx.modules.soulmate.shop.profile.vo.ShopProfileVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel("更新店员资料")
public class UpdateShopProfileRequest {

    @ApiModelProperty("头像文件路径（由 alioss/upload 返回）")
    private String avatar;

    @ApiModelProperty("昵称")
    private String nickname;

    @ApiModelProperty("个性签名")
    private String signature;

    @ApiModelProperty("个人标签")
    private List<String> tags;

    @ApiModelProperty("地区")
    private String region;

    @ApiModelProperty("星座")
    private String horoscope;

    @ApiModelProperty("展示素材")
    private List<ShopProfileVO.ShopProfileMediaVO> media;
}
