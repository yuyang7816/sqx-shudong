package com.sqx.modules.soulmate.shop.dashboard.service.impl;

import com.sqx.modules.soulmate.auth.entity.SoulmateStaffProfileEntity;
import com.sqx.modules.soulmate.review.service.SoulmateReviewService;
import com.sqx.modules.soulmate.review.vo.ReviewSummaryVO;
import com.sqx.modules.soulmate.shop.dashboard.dao.SoulmateShopDashboardDao;
import com.sqx.modules.soulmate.shop.dashboard.dto.ShopDashboardDayRow;
import com.sqx.modules.soulmate.shop.dashboard.service.SoulmateShopDashboardService;
import com.sqx.modules.soulmate.shop.dashboard.vo.ShopDashboardVO;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class SoulmateShopDashboardServiceImpl implements SoulmateShopDashboardService {

    private static final String[] WEEKDAYS = {"周日", "周一", "周二", "周三", "周四", "周五", "周六"};

    @Autowired
    private SoulmateShopDashboardDao dashboardDao;
    @Autowired
    private SoulmateReviewService reviewService;

    @Override
    public ShopDashboardVO getDashboard(SoulmateStaffProfileEntity profile, String trend) {
        ShopDashboardVO vo = new ShopDashboardVO();
        vo.setProfile(buildProfile(profile));
        vo.setStats(buildStats(profile));
        vo.setPendingCount(nullSafeLong(dashboardDao.countPendingOrders(profile.getStaffNo())));

        List<ShopDashboardDayRow> daily7 = mergeDailyRows(
                dashboardDao.listDailyStats(profile.getStaffNo(), 7),
                dashboardDao.listDailyIncome(profile.getUserId(), 7),
                dashboardDao.listDailyVisitors(profile.getUserId(), 7));
        List<ShopDashboardVO.ShopTrendItemVO> trend7 = buildDailyTrend(daily7, 7);
        vo.setTrend7Days(trend7);
        vo.setChartBars(buildChartBars(trend7));

        if (StringUtils.isBlank(trend) || "30".equals(trend.trim())) {
            List<ShopDashboardDayRow> daily30 = mergeDailyRows(
                    dashboardDao.listDailyStats(profile.getStaffNo(), 30),
                    dashboardDao.listDailyIncome(profile.getUserId(), 30),
                    dashboardDao.listDailyVisitors(profile.getUserId(), 30));
            vo.setTrend30Days(buildWeeklyTrend(daily30));
        } else {
            vo.setTrend30Days(Collections.emptyList());
        }
        if ("7".equals(StringUtils.trimToEmpty(trend)) && vo.getTrend30Days().isEmpty()) {
            // trend=7 时仍返回 7 日数据，30 日留空
        }
        return vo;
    }

    private ShopDashboardVO.ShopWorkbenchProfileVO buildProfile(SoulmateStaffProfileEntity profile) {
        ShopDashboardVO.ShopWorkbenchProfileVO p = new ShopDashboardVO.ShopWorkbenchProfileVO();
        p.setName(StringUtils.defaultIfBlank(profile.getDisplayName(), "店员"));
        p.setAvatar(StringUtils.defaultString(profile.getAvatar()));
        boolean accept = profile.getAcceptOrder() != null && profile.getAcceptOrder() == 1;
        p.setAcceptOrder(accept);
        p.setStatusText(accept ? "在线中" : "暂停接单");
        p.setTodayOrders(nullSafeLong(dashboardDao.countTodayOrders(profile.getStaffNo())));
        BigDecimal todayIncome = dashboardDao.sumTodayEarnings(profile.getUserId());
        p.setTodayEarnings(formatMoney(todayIncome));
        return p;
    }

    private List<ShopDashboardVO.ShopStatItemVO> buildStats(SoulmateStaffProfileEntity profile) {
        List<ShopDashboardVO.ShopStatItemVO> stats = new ArrayList<>();
        long totalOrders = nullSafeLong(dashboardDao.countTotalOrders(profile.getStaffNo()));
        long totalTips = nullSafeLong(dashboardDao.countTotalTips(profile.getStaffNo()));
        BigDecimal totalIncome = dashboardDao.sumTotalIncome(profile.getUserId());
        long visitors = nullSafeLong(dashboardDao.countTotalVisitors(profile.getUserId()));
        long favorites = nullSafeLong(dashboardDao.countFavorites(profile.getUserId(), profile.getStaffNo()));
        ReviewSummaryVO review = reviewService.getSummary(profile.getUserId(), "shop");

        stats.add(stat("总订单", formatCount(totalOrders), "orders"));
        stats.add(stat("打赏数", formatCount(totalTips), "orders"));
        stats.add(stat("总收入", "¥ " + formatMoneyWithComma(totalIncome), "earnings"));
        stats.add(stat("访客量", formatCount(visitors), "profile"));
        stats.add(stat("收藏数", formatCount(favorites), "profile"));

        String goodRate = "—";
        if (review != null && review.getTotal() > 0) {
            double rate = review.getGoodCount() * 100.0 / review.getTotal();
            goodRate = new DecimalFormat("0.0").format(rate) + "%";
        }
        stats.add(stat("好评率", goodRate, "evaluation"));
        return stats;
    }

    private List<ShopDashboardDayRow> mergeDailyRows(List<ShopDashboardDayRow> orderRows,
                                                     List<ShopDashboardDayRow> incomeRows,
                                                     List<ShopDashboardDayRow> visitorRows) {
        Map<String, ShopDashboardDayRow> map = new HashMap<>();
        if (orderRows != null) {
            for (ShopDashboardDayRow row : orderRows) {
                if (row == null || StringUtils.isBlank(row.getStatDate())) {
                    continue;
                }
                ShopDashboardDayRow item = ensureDayRow(map, row.getStatDate());
                item.setOrderCount(row.getOrderCount() != null ? row.getOrderCount() : 0L);
                item.setTipCount(row.getTipCount() != null ? row.getTipCount() : 0L);
            }
        }
        if (incomeRows != null) {
            for (ShopDashboardDayRow row : incomeRows) {
                if (row == null || StringUtils.isBlank(row.getStatDate())) {
                    continue;
                }
                ShopDashboardDayRow item = ensureDayRow(map, row.getStatDate());
                item.setIncome(row.getIncome() != null ? row.getIncome() : BigDecimal.ZERO);
            }
        }
        if (visitorRows != null) {
            for (ShopDashboardDayRow row : visitorRows) {
                if (row == null || StringUtils.isBlank(row.getStatDate())) {
                    continue;
                }
                ShopDashboardDayRow item = ensureDayRow(map, row.getStatDate());
                item.setVisitorCount(row.getVisitorCount() != null ? row.getVisitorCount() : 0L);
            }
        }
        return new ArrayList<>(map.values());
    }

    private ShopDashboardDayRow ensureDayRow(Map<String, ShopDashboardDayRow> map, String statDate) {
        ShopDashboardDayRow item = map.get(statDate);
        if (item == null) {
            item = new ShopDashboardDayRow();
            item.setStatDate(statDate);
            item.setOrderCount(0L);
            item.setTipCount(0L);
            item.setIncome(BigDecimal.ZERO);
            item.setVisitorCount(0L);
            map.put(statDate, item);
        }
        return item;
    }

    private ShopDashboardVO.ShopStatItemVO stat(String label, String val, String link) {
        ShopDashboardVO.ShopStatItemVO item = new ShopDashboardVO.ShopStatItemVO();
        item.setLabel(label);
        item.setVal(val);
        item.setLink(link);
        return item;
    }

    private List<ShopDashboardVO.ShopTrendItemVO> buildDailyTrend(List<ShopDashboardDayRow> rows, int days) {
        Map<String, ShopDashboardDayRow> rowMap = new HashMap<>();
        if (rows != null) {
            for (ShopDashboardDayRow row : rows) {
                rowMap.put(row.getStatDate(), row);
            }
        }
        List<ShopDashboardVO.ShopTrendItemVO> list = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        // 按「今天 → 往前」生成列表；环比应对「前一天」，即 list 中的下一项
        for (int i = 0; i < days; i++) {
            Date day = cal.getTime();
            String key = new SimpleDateFormat("yyyy-MM-dd").format(day);
            ShopDashboardDayRow row = rowMap.get(key);
            long orders = row != null && row.getOrderCount() != null ? row.getOrderCount() : 0L;
            long tips = row != null && row.getTipCount() != null ? row.getTipCount() : 0L;
            BigDecimal income = row != null && row.getIncome() != null ? row.getIncome() : BigDecimal.ZERO;
            long visitors = row != null && row.getVisitorCount() != null ? row.getVisitorCount() : 0L;

            ShopDashboardVO.ShopTrendItemVO item = new ShopDashboardVO.ShopTrendItemVO();
            item.setId("d" + (i + 1));
            item.setDate(new SimpleDateFormat("MM月dd日", Locale.CHINA).format(day));
            item.setWeekday(WEEKDAYS[cal.get(Calendar.DAY_OF_WEEK) - 1]);
            item.setOrders(orders);
            item.setTips(tips);
            item.setIncome(formatMoney(income));
            item.setVisitors(visitors);
            item.setLink(i == 0 ? "orders" : "earnings");
            if (i == 0) {
                item.setNote("今日");
            } else {
                item.setNote("");
            }
            list.add(item);
            cal.add(Calendar.DAY_OF_MONTH, -1);
        }
        for (int i = 0; i < list.size(); i++) {
            ShopDashboardVO.ShopTrendItemVO dayBefore = (i + 1 < list.size()) ? list.get(i + 1) : null;
            applyChange(list.get(i), dayBefore);
        }
        return list;
    }

    private List<ShopDashboardVO.ShopTrendItemVO> buildWeeklyTrend(List<ShopDashboardDayRow> rows) {
        if (rows == null || rows.isEmpty()) {
            return Collections.emptyList();
        }
        List<ShopDashboardVO.ShopTrendItemVO> weeks = new ArrayList<>();
        int chunk = 7;
        for (int i = 0; i < rows.size(); i += chunk) {
            int end = Math.min(i + chunk, rows.size());
            List<ShopDashboardDayRow> slice = rows.subList(i, end);
            long orders = 0;
            long tips = 0;
            long visitors = 0;
            BigDecimal income = BigDecimal.ZERO;
            for (ShopDashboardDayRow row : slice) {
                orders += row.getOrderCount() != null ? row.getOrderCount() : 0;
                tips += row.getTipCount() != null ? row.getTipCount() : 0;
                visitors += row.getVisitorCount() != null ? row.getVisitorCount() : 0;
                income = income.add(row.getIncome() != null ? row.getIncome() : BigDecimal.ZERO);
            }
            ShopDashboardDayRow newest = slice.get(0);
            ShopDashboardDayRow oldest = slice.get(slice.size() - 1);
            ShopDashboardVO.ShopTrendItemVO item = new ShopDashboardVO.ShopTrendItemVO();
            item.setId("w" + (weeks.size() + 1));
            item.setDate(formatRangeDate(oldest.getStatDate(), newest.getStatDate()));
            item.setWeekday("第" + (4 - weeks.size()) + "周");
            item.setOrders(orders);
            item.setTips(tips);
            item.setIncome(formatMoneyWithComma(income));
            item.setVisitors(visitors);
            item.setLink("earnings");
            item.setNote(weeks.isEmpty() ? "本周表现最佳" : "");
            item.setChange("+0%");
            item.setChangeUp(true);
            weeks.add(item);
            if (weeks.size() >= 4) {
                break;
            }
        }
        return weeks;
    }

    private List<ShopDashboardVO.ShopChartBarVO> buildChartBars(List<ShopDashboardVO.ShopTrendItemVO> trend7) {
        if (trend7 == null || trend7.isEmpty()) {
            return Collections.emptyList();
        }
        List<ShopDashboardVO.ShopTrendItemVO> days = new ArrayList<>(trend7);
        Collections.reverse(days);
        long maxOrders = 1;
        for (ShopDashboardVO.ShopTrendItemVO day : days) {
            maxOrders = Math.max(maxOrders, day.getOrders());
        }
        List<ShopDashboardVO.ShopChartBarVO> bars = new ArrayList<>();
        for (ShopDashboardVO.ShopTrendItemVO day : days) {
            ShopDashboardVO.ShopChartBarVO bar = new ShopDashboardVO.ShopChartBarVO();
            bar.setId(day.getId());
            bar.setOrders(day.getOrders());
            bar.setLabel(day.getDate().replace("月", "-").replace("日", ""));
            bar.setPct((int) Math.round(day.getOrders() * 100.0 / maxOrders));
            bars.add(bar);
        }
        return bars;
    }

    /** 相对前一日收入环比：(当日 - 前一日) / 前一日 */
    private void applyChange(ShopDashboardVO.ShopTrendItemVO current, ShopDashboardVO.ShopTrendItemVO dayBefore) {
        if (dayBefore == null) {
            current.setChange("0%");
            current.setChangeUp(true);
            return;
        }
        double prevIncome = parseMoney(dayBefore.getIncome());
        double curIncome = parseMoney(current.getIncome());
        if (prevIncome <= 0) {
            // 前一日无收入：当日有收入视为新增，双方都为 0 则持平
            if (curIncome <= 0) {
                current.setChange("0%");
                current.setChangeUp(true);
            } else {
                current.setChange("+100%");
                current.setChangeUp(true);
            }
            return;
        }
        double pct = (curIncome - prevIncome) * 100.0 / prevIncome;
        current.setChangeUp(pct >= 0);
        current.setChange(String.format("%+.0f%%", pct));
    }

    private String formatRangeDate(String start, String end) {
        try {
            SimpleDateFormat in = new SimpleDateFormat("yyyy-MM-dd");
            SimpleDateFormat out = new SimpleDateFormat("MM月dd日", Locale.CHINA);
            return out.format(in.parse(start)) + "-" + out.format(in.parse(end));
        } catch (Exception e) {
            return start + "-" + end;
        }
    }

    private long nullSafeLong(Long value) {
        return value != null ? value : 0L;
    }

    private String formatMoney(BigDecimal value) {
        BigDecimal v = value != null ? value : BigDecimal.ZERO;
        return v.setScale(1, RoundingMode.HALF_UP).toPlainString();
    }

    private String formatMoneyWithComma(BigDecimal value) {
        BigDecimal v = value != null ? value : BigDecimal.ZERO;
        return new DecimalFormat("#,##0.0").format(v);
    }

    private String formatCount(long count) {
        return count > 999 ? "999+" : String.valueOf(count);
    }

    private double parseMoney(String text) {
        if (StringUtils.isBlank(text)) {
            return 0;
        }
        try {
            return Double.parseDouble(text.replace(",", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
