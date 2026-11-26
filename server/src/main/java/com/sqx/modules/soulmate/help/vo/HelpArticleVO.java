package com.sqx.modules.soulmate.help.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("帮助文章")
public class HelpArticleVO {
    @ApiModelProperty("文章ID")
    private Long id;
    @ApiModelProperty("标题")
    private String title;
    @ApiModelProperty("正文 HTML")
    private String content;
    @ApiModelProperty("分类ID")
    private Integer classifyId;
    @ApiModelProperty("排序")
    private Integer sort;
    @ApiModelProperty("创建时间")
    private String createTime;
}
