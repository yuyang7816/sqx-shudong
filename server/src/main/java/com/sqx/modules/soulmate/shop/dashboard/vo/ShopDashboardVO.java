package com.sqx.modules.soulmate.shop.dashboard.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 店员工作台 / 核心看板聚合数据
 */
@Data
@ApiModel("店员看板")
public class ShopDashboardVO {

    @ApiModelProperty("工作台头部资料")
    private ShopWorkbenchProfileVO profile;

    @ApiModelProperty("核心 KPI")
    private List<ShopStatItemVO> stats;

    @ApiModelProperty("待接订单数")
    private long pendingCount;

    @ApiModelProperty("近7日趋势")
    private List<ShopTrendItemVO> trend7Days;

    @ApiModelProperty("近30日周汇总趋势")
    private List<ShopTrendItemVO> trend30Days;

    @ApiModelProperty("近7日柱状图")
    private List<ShopChartBarVO> chartBars;

    @Data
    @ApiModel("工作台头部")
    public static class ShopWorkbenchProfileVO {
        @ApiModelProperty("店员昵称")
        private String name;
        @ApiModelProperty("在线状态文案")
        private String statusText;
        @ApiModelProperty("头像")
        private String avatar;
        @ApiModelProperty("是否接单")
        private Boolean acceptOrder;
        @ApiModelProperty("今日接单数")
        private long todayOrders;
        @ApiModelProperty("今日收益（元，一位小数）")
        private String todayEarnings;
    }

    @Data
    @ApiModel("看板 KPI 项")
    public static class ShopStatItemVO {
        @ApiModelProperty("指标名称")
        private String label;
        @ApiModelProperty("展示值")
        private String val;
        @ApiModelProperty("跳转 key：orders/earnings/evaluation/profile")
        private String link;
    }

    @Data
    @ApiModel("趋势行")
    public static class ShopTrendItemVO {
        private String id;
        @ApiModelProperty("日期展示")
        private String date;
        @ApiModelProperty("星期/周次")
        private String weekday;
        @ApiModelProperty("订单笔数（不含打赏）")
        private long orders;
        @ApiModelProperty("打赏笔数")
        private long tips;
        @ApiModelProperty("收入（元）")
        private String income;
        @ApiModelProperty("访客量（访问店员主页去重人数）")
        private long visitors;
        @ApiModelProperty("环比变化")
        private String change;
        @ApiModelProperty("是否上涨")
        private Boolean changeUp;
        @ApiModelProperty("备注，如今日/周末高峰")
        private String note;
        @ApiModelProperty("跳转 orders/earnings")
        private String link;
    }

    @Data
    @ApiModel("柱状图")
    public static class ShopChartBarVO {
        private String id;
        private String label;
        private long orders;
        private int pct;
    }
}
