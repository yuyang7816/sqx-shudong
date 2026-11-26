package com.sqx.modules.soulmate.help.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel("帮助分组")
public class HelpGroupVO {
    @ApiModelProperty("分类ID")
    private Long classifyId;
    @ApiModelProperty("分类名称")
    private String classifyName;
    @ApiModelProperty("排序")
    private Integer sort;
    @ApiModelProperty("文章列表")
    private List<HelpArticleVO> articles;
}
