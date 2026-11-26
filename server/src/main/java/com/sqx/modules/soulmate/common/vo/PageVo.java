package com.sqx.modules.soulmate.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Collections;
import java.util.List;

/**
 * Soulmate 分页列表基类
 */
@Data
@ApiModel("分页结果")
public class PageVo<T> {

    @ApiModelProperty("当前页码，从 1 开始")
    private int page;

    @ApiModelProperty("每页条数")
    private int limit;

    @ApiModelProperty("总记录数")
    private long total;

    @ApiModelProperty("当前页数据")
    private List<T> list;

    public static <T> PageVo<T> empty(int page, int limit) {
        PageVo<T> vo = new PageVo<>();
        vo.setPage(page);
        vo.setLimit(limit);
        vo.setTotal(0);
        vo.setList(Collections.emptyList());
        return vo;
    }
}
