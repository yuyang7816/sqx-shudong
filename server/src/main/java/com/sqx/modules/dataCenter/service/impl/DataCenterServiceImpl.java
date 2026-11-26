package com.sqx.modules.dataCenter.service.impl;

import com.sqx.common.utils.Result;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.dataCenter.dao.DataCenterDao;
import com.sqx.modules.dataCenter.service.DataCenterService;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.*;

@Service
public class DataCenterServiceImpl implements DataCenterService {

    private static final Map<String, String> ORDER_STATUS_NAME = new LinkedHashMap<>();
    private static final Map<String, String> ORDER_TYPE_NAME = new LinkedHashMap<>();

    static {
        ORDER_STATUS_NAME.put("pending", "待接单");
        ORDER_STATUS_NAME.put("in_progress", "进行中");
        ORDER_STATUS_NAME.put("completed", "已完成");
        ORDER_STATUS_NAME.put("cancelled", "已取消");
        ORDER_STATUS_NAME.put("rejected", "已拒单");
        ORDER_STATUS_NAME.put("refunded", "已退款");
        ORDER_STATUS_NAME.put("after_sales", "售后中");

        ORDER_TYPE_NAME.put("designated", "指定服务");
        ORDER_TYPE_NAME.put("blindbox", "盲盒");
        ORDER_TYPE_NAME.put("tip", "打赏");
        ORDER_TYPE_NAME.put("confessionGift", "表白礼物");
    }

    @Autowired
    private DataCenterDao dataCenterDao;
    @Autowired
    private UserService userService;

    @Override
    public Result getDashboard(String rangeType, String startDate, String endDate) {
        DateRange dateRange = resolveDateRange(rangeType, startDate, endDate);
        DateRange trendRange = resolveTrendRange(dateRange);
        String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        Calendar cal = Calendar.getInstance();
        String monthStart = new SimpleDateFormat("yyyy-MM").format(cal.getTime()) + "-01";
        String yearStart = new SimpleDateFormat("yyyy").format(cal.getTime()) + "-01-01";
        String foreverStart = "1970-01-01";

        // ---- 用户 ----
        int totalUsers = userService.queryUserCount(0, null);
        int todayNewUsers = userService.queryUserCount(1, null);
        int monthNewUsers = userService.queryUserCount(2, null);
        int yearNewUsers = userService.queryUserCount(3, null);
        int phoneUsers = defaultInt(dataCenterDao.countPhoneUsers());

        // ---- 充值 ----
        double totalRecharge = roundMoney(dataCenterDao.sumRechargeByRange(null, null));
        double todayRecharge = roundMoney(dataCenterDao.sumRechargeByRange(today, today));
        double monthRecharge = roundMoney(dataCenterDao.sumRechargeByRange(monthStart, today));
        double yearRecharge = roundMoney(dataCenterDao.sumRechargeByRange(yearStart, today));
        int totalRechargeCount = defaultInt(dataCenterDao.countRechargeByRange(null, null));
        int todayRechargeCount = defaultInt(dataCenterDao.countRechargeByRange(today, today));
        int rangeRechargeCount = defaultInt(dataCenterDao.countRechargeByRange(dateRange.startDate, dateRange.endDate));
        double rangeRecharge = roundMoney(dataCenterDao.sumRechargeByRange(dateRange.startDate, dateRange.endDate));

        // ---- 店员 ----
        int totalStaff = defaultInt(dataCenterDao.countStaffByStatus(null));
        int activeStaff = defaultInt(dataCenterDao.countStaffByStatus("active"));
        int inactiveStaff = defaultInt(dataCenterDao.countStaffByStatus("inactive"));
        int onlineStaff = defaultInt(dataCenterDao.countStaffOnline());
        int acceptingStaff = defaultInt(dataCenterDao.countStaffAccepting());
        int todayNewStaff = defaultInt(dataCenterDao.countStaffCreatedByRange(today, today));
        int rangeNewStaff = defaultInt(dataCenterDao.countStaffCreatedByRange(dateRange.startDate, dateRange.endDate));

        // ---- 订单总量 / 区间 ----
        int totalOrders = defaultInt(dataCenterDao.countOrdersByRange(foreverStart, today));
        int todayOrders = defaultInt(dataCenterDao.countOrdersByRange(today, today));
        int rangeOrders = defaultInt(dataCenterDao.countOrdersByRange(dateRange.startDate, dateRange.endDate));
        int monthOrders = defaultInt(dataCenterDao.countOrdersByRange(monthStart, today));

        Map<String, Integer> orderStatusAll = toNamedCountMap(
                dataCenterDao.selectOrderStatusDistribution(foreverStart, today), "status", ORDER_STATUS_NAME);
        Map<String, Integer> orderStatusToday = toNamedCountMap(
                dataCenterDao.selectOrderStatusDistribution(today, today), "status", ORDER_STATUS_NAME);
        Map<String, Integer> orderStatusRange = toNamedCountMap(
                dataCenterDao.selectOrderStatusDistribution(dateRange.startDate, dateRange.endDate), "status", ORDER_STATUS_NAME);

        Map<String, Integer> orderTypeAll = toNamedCountMap(
                dataCenterDao.selectOrderTypeDistribution(foreverStart, today), "orderType", ORDER_TYPE_NAME);
        Map<String, Integer> orderTypeToday = toNamedCountMap(
                dataCenterDao.selectOrderTypeDistribution(today, today), "orderType", ORDER_TYPE_NAME);
        Map<String, Integer> orderTypeRange = toNamedCountMap(
                dataCenterDao.selectOrderTypeDistribution(dateRange.startDate, dateRange.endDate), "orderType", ORDER_TYPE_NAME);

        double totalAmountYuan = roundMoney(dataCenterDao.sumOrderAmountYuanByRange(foreverStart, today));
        double todayAmountYuan = roundMoney(dataCenterDao.sumOrderAmountYuanByRange(today, today));
        double rangeAmountYuan = roundMoney(dataCenterDao.sumOrderAmountYuanByRange(dateRange.startDate, dateRange.endDate));
        long totalCoins = defaultLong(dataCenterDao.sumOrderCoinByRange(foreverStart, today));
        long todayCoins = defaultLong(dataCenterDao.sumOrderCoinByRange(today, today));
        long rangeCoins = defaultLong(dataCenterDao.sumOrderCoinByRange(dateRange.startDate, dateRange.endDate));

        // ---- 表白 ----
        int totalConfessions = defaultInt(dataCenterDao.countConfessionsByRange(foreverStart, today));
        int todayConfessions = defaultInt(dataCenterDao.countConfessionsByRange(today, today));
        int rangeConfessions = defaultInt(dataCenterDao.countConfessionsByRange(dateRange.startDate, dateRange.endDate));
        long totalConfessionCoins = defaultLong(dataCenterDao.sumConfessionCoinsByRange(foreverStart, today));
        long todayConfessionCoins = defaultLong(dataCenterDao.sumConfessionCoinsByRange(today, today));

        // ---- 互动 ----
        int favorites = defaultInt(dataCenterDao.countFavorites());
        int reviews = defaultInt(dataCenterDao.countReviews());
        int goodReviews = defaultInt(dataCenterDao.countGoodReviews());
        int chatSessions = defaultInt(dataCenterDao.countChatSessions());
        int visitors = defaultInt(dataCenterDao.countVisitors());
        String goodRate = reviews > 0
                ? BigDecimal.valueOf(goodReviews * 100.0 / reviews).setScale(1, RoundingMode.HALF_UP) + "%"
                : "0%";

        // ---- 提现 ----
        // cash_out.state: 0待转账 1成功 -1退款/驳回
        int cashOutPending = defaultInt(dataCenterDao.countCashOutByState(0));
        int cashOutDone = defaultInt(dataCenterDao.countCashOutByState(1));
        int cashOutRejected = defaultInt(dataCenterDao.countCashOutByState(-1));
        double cashOutPendingMoney = roundMoney(dataCenterDao.sumCashOutByState(0));
        double cashOutDoneMoney = roundMoney(dataCenterDao.sumCashOutByState(1));

        // ---- 待办 ----
        int staffAppPending = defaultInt(dataCenterDao.countPendingStaffApplication());
        int feedbackPending = defaultInt(dataCenterDao.countPendingFeedback());
        int cancelPending = defaultInt(dataCenterDao.countPendingAccountCancel());
        int servicePending = defaultInt(dataCenterDao.countPendingServiceOrders());
        int todoTotal = cashOutPending + staffAppPending + feedbackPending + cancelPending + servicePending;

        Map<String, Object> overview = new LinkedHashMap<>();
        overview.put("totalUsers", totalUsers);
        overview.put("todayNewUsers", todayNewUsers);
        overview.put("monthNewUsers", monthNewUsers);
        overview.put("yearNewUsers", yearNewUsers);
        overview.put("totalRecharge", totalRecharge);
        overview.put("todayRecharge", todayRecharge);
        overview.put("monthRecharge", monthRecharge);
        overview.put("yearRecharge", yearRecharge);
        overview.put("todayOrders", todayOrders);
        overview.put("rangeOrders", rangeOrders);
        overview.put("totalOrders", totalOrders);
        overview.put("totalStaff", totalStaff);
        overview.put("activeStaff", activeStaff);
        overview.put("todoTotal", todoTotal);
        overview.put("todayIncome", todayAmountYuan);
        overview.put("rangeIncome", rangeAmountYuan);
        overview.put("monthIncome", monthRecharge);

        Map<String, Object> users = new LinkedHashMap<>();
        users.put("total", totalUsers);
        users.put("today", todayNewUsers);
        users.put("month", monthNewUsers);
        users.put("year", yearNewUsers);
        users.put("phoneBound", phoneUsers);
        users.put("phoneUnbound", Math.max(totalUsers - phoneUsers, 0));

        Map<String, Object> recharge = new LinkedHashMap<>();
        recharge.put("totalAmount", totalRecharge);
        recharge.put("todayAmount", todayRecharge);
        recharge.put("monthAmount", monthRecharge);
        recharge.put("yearAmount", yearRecharge);
        recharge.put("rangeAmount", rangeRecharge);
        recharge.put("totalCount", totalRechargeCount);
        recharge.put("todayCount", todayRechargeCount);
        recharge.put("rangeCount", rangeRechargeCount);

        Map<String, Object> staff = new LinkedHashMap<>();
        staff.put("total", totalStaff);
        staff.put("active", activeStaff);
        staff.put("inactive", inactiveStaff);
        staff.put("online", onlineStaff);
        staff.put("accepting", acceptingStaff);
        staff.put("todayNew", todayNewStaff);
        staff.put("rangeNew", rangeNewStaff);

        Map<String, Object> orders = new LinkedHashMap<>();
        orders.put("total", totalOrders);
        orders.put("today", todayOrders);
        orders.put("month", monthOrders);
        orders.put("range", rangeOrders);
        orders.put("totalAmountYuan", totalAmountYuan);
        orders.put("todayAmountYuan", todayAmountYuan);
        orders.put("rangeAmountYuan", rangeAmountYuan);
        orders.put("totalCoins", totalCoins);
        orders.put("todayCoins", todayCoins);
        orders.put("rangeCoins", rangeCoins);
        orders.put("statusAll", orderStatusAll);
        orders.put("statusToday", orderStatusToday);
        orders.put("statusRange", orderStatusRange);
        orders.put("typeAll", orderTypeAll);
        orders.put("typeToday", orderTypeToday);
        orders.put("typeRange", orderTypeRange);

        Map<String, Object> confession = new LinkedHashMap<>();
        confession.put("total", totalConfessions);
        confession.put("today", todayConfessions);
        confession.put("range", rangeConfessions);
        confession.put("totalCoins", totalConfessionCoins);
        confession.put("todayCoins", todayConfessionCoins);

        Map<String, Object> engagement = new LinkedHashMap<>();
        engagement.put("favorites", favorites);
        engagement.put("reviews", reviews);
        engagement.put("goodReviews", goodReviews);
        engagement.put("goodRate", goodRate);
        engagement.put("chatSessions", chatSessions);
        engagement.put("visitors", visitors);

        Map<String, Object> cashOut = new LinkedHashMap<>();
        cashOut.put("pendingCount", cashOutPending);
        cashOut.put("doneCount", cashOutDone);
        cashOut.put("rejectedCount", cashOutRejected);
        cashOut.put("pendingAmount", cashOutPendingMoney);
        cashOut.put("doneAmount", cashOutDoneMoney);

        List<Map<String, Object>> todos = new ArrayList<>();
        todos.add(buildTodo("提现待审核", cashOutPending, "financeList"));
        todos.add(buildTodo("店员申请待审核", staffAppPending, "staffApplicationList"));
        todos.add(buildTodo("反馈待处理", feedbackPending, "message"));
        todos.add(buildTodo("注销申请待处理", cancelPending, "message"));
        todos.add(buildTodo("服务单待接单", servicePending, "orderCenter"));

        List<String> dateAxis = buildDateAxis(trendRange.startDate, trendRange.endDate);
        List<Map<String, Object>> orderTrend = fillTrendData(
                dataCenterDao.selectOrderTrend(trendRange.startDate, trendRange.endDate),
                dateAxis, Arrays.asList("orderCount", "orderAmount", "coinAmount"));
        List<Map<String, Object>> userTrend = fillTrendData(
                dataCenterDao.selectUserTrend(trendRange.startDate, trendRange.endDate),
                dateAxis, Collections.singletonList("userCount"));
        List<Map<String, Object>> rechargeTrend = fillTrendData(
                dataCenterDao.selectRechargeTrend(trendRange.startDate, trendRange.endDate),
                dateAxis, Arrays.asList("rechargeAmount", "rechargeCount"));

        List<Map<String, Object>> orderStatusPie = buildNamedPie(
                dataCenterDao.selectOrderStatusDistribution(dateRange.startDate, dateRange.endDate),
                "status", ORDER_STATUS_NAME);
        List<Map<String, Object>> orderTypePie = buildNamedPie(
                dataCenterDao.selectOrderTypeDistribution(dateRange.startDate, dateRange.endDate),
                "orderType", ORDER_TYPE_NAME);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("startDate", dateRange.startDate);
        result.put("endDate", dateRange.endDate);
        result.put("rangeType", StringUtils.defaultIfBlank(rangeType, "7"));
        result.put("overview", overview);
        result.put("users", users);
        result.put("recharge", recharge);
        result.put("staff", staff);
        result.put("orders", orders);
        result.put("confession", confession);
        result.put("engagement", engagement);
        result.put("cashOut", cashOut);
        result.put("todos", todos);
        result.put("orderTrend", orderTrend);
        result.put("userTrend", userTrend);
        result.put("rechargeTrend", rechargeTrend);
        result.put("orderStatusPie", orderStatusPie);
        result.put("orderTypePie", orderTypePie);
        // 兼容旧字段
        result.put("secondary", buildSecondary(todayNewStaff, todayOrders, orderStatusToday, todayRecharge));
        result.put("incomeTrend", rechargeTrend);
        return Result.success().put("data", result);
    }

    private Map<String, Object> buildSecondary(int todayNewStaff, int todayOrders,
                                               Map<String, Integer> statusToday, double todayRecharge) {
        Map<String, Object> secondary = new LinkedHashMap<>();
        secondary.put("todayNewTaking", todayNewStaff);
        secondary.put("todayNormalUsers", 0);
        secondary.put("todayCompletedOrders", statusToday.getOrDefault("completed", 0));
        secondary.put("todayOrders", todayOrders);
        secondary.put("todayRecharge", todayRecharge);
        return secondary;
    }

    private Map<String, Integer> toNamedCountMap(List<Map<String, Object>> rows, String keyField,
                                                 Map<String, String> nameMap) {
        Map<String, Integer> map = new LinkedHashMap<>();
        for (String key : nameMap.keySet()) {
            map.put(key, 0);
        }
        if (rows != null) {
            for (Map<String, Object> row : rows) {
                String key = String.valueOf(row.get(keyField));
                int count = defaultInt(toInt(row.get("countNum")));
                map.put(key, map.getOrDefault(key, 0) + count);
            }
        }
        return map;
    }

    private Map<String, Object> buildTodo(String name, int count, String route) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("name", name);
        item.put("count", count);
        item.put("route", route);
        return item;
    }

    private List<Map<String, Object>> buildNamedPie(List<Map<String, Object>> rows, String keyField,
                                                    Map<String, String> nameMap) {
        Map<String, Integer> countMap = new LinkedHashMap<>();
        for (String key : nameMap.keySet()) {
            countMap.put(key, 0);
        }
        if (rows != null) {
            for (Map<String, Object> row : rows) {
                String key = String.valueOf(row.get(keyField));
                int count = defaultInt(toInt(row.get("countNum")));
                countMap.put(key, countMap.getOrDefault(key, 0) + count);
            }
        }
        List<Map<String, Object>> pie = new ArrayList<>();
        for (Map.Entry<String, String> entry : nameMap.entrySet()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", entry.getValue());
            item.put("value", countMap.getOrDefault(entry.getKey(), 0));
            item.put("key", entry.getKey());
            pie.add(item);
        }
        return pie;
    }

    private List<Map<String, Object>> fillTrendData(List<Map<String, Object>> rows, List<String> dateAxis,
                                                    List<String> fields) {
        Map<String, Map<String, Object>> rowMap = new HashMap<>();
        if (rows != null) {
            for (Map<String, Object> row : rows) {
                rowMap.put(String.valueOf(row.get("statDate")), row);
            }
        }
        List<Map<String, Object>> trend = new ArrayList<>();
        for (String date : dateAxis) {
            Map<String, Object> source = rowMap.getOrDefault(date, Collections.emptyMap());
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("statDate", date);
            for (String field : fields) {
                Object value = source.get(field);
                if ("orderAmount".equals(field) || "rechargeAmount".equals(field) || "platformIncome".equals(field)) {
                    item.put(field, roundMoney(toDouble(value)));
                } else {
                    item.put(field, defaultLong(toLong(value)));
                }
            }
            trend.add(item);
        }
        return trend;
    }

    private List<String> buildDateAxis(String startDate, String endDate) {
        List<String> dates = new ArrayList<>();
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(sdf.parse(startDate));
            Date end = sdf.parse(endDate);
            while (!calendar.getTime().after(end)) {
                dates.add(sdf.format(calendar.getTime()));
                calendar.add(Calendar.DAY_OF_MONTH, 1);
            }
        } catch (Exception e) {
            dates.add(startDate);
        }
        return dates;
    }

    private DateRange resolveDateRange(String rangeType, String startDate, String endDate) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Calendar calendar = Calendar.getInstance();
        String end = sdf.format(calendar.getTime());
        String start = end;
        if ("custom".equals(rangeType) && StringUtils.isNotBlank(startDate) && StringUtils.isNotBlank(endDate)) {
            return new DateRange(startDate, endDate);
        }
        int days;
        switch (StringUtils.defaultIfBlank(rangeType, "7")) {
            case "1":
                days = 0;
                break;
            case "30":
                days = 29;
                break;
            case "month":
                calendar.set(Calendar.DAY_OF_MONTH, 1);
                start = sdf.format(calendar.getTime());
                return new DateRange(start, end);
            case "all":
                return new DateRange("1970-01-01", end);
            default:
                days = 6;
                break;
        }
        calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, -days);
        start = sdf.format(calendar.getTime());
        return new DateRange(start, end);
    }

    /** 趋势图日期轴：全部区间时仅取近 30 天，避免轴过长 */
    private DateRange resolveTrendRange(DateRange dateRange) {
        if (!"1970-01-01".equals(dateRange.startDate)) {
            return dateRange;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Calendar calendar = Calendar.getInstance();
        String end = sdf.format(calendar.getTime());
        calendar.add(Calendar.DAY_OF_MONTH, -29);
        return new DateRange(sdf.format(calendar.getTime()), end);
    }

    private int defaultInt(Integer value) {
        return value == null ? 0 : value;
    }

    private long defaultLong(Long value) {
        return value == null ? 0L : value;
    }

    private int toInt(Object value) {
        return (int) toLong(value);
    }

    private long toLong(Object value) {
        if (value == null) {
            return 0L;
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        try {
            return Long.parseLong(String.valueOf(value));
        } catch (Exception e) {
            return 0L;
        }
    }

    private double toDouble(Object value) {
        if (value == null) {
            return 0D;
        }
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        try {
            return Double.parseDouble(String.valueOf(value));
        } catch (Exception e) {
            return 0D;
        }
    }

    private double roundMoney(Double value) {
        if (value == null) {
            return 0D;
        }
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    private double roundMoney(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    private static class DateRange {
        private final String startDate;
        private final String endDate;

        DateRange(String startDate, String endDate) {
            this.startDate = startDate;
            this.endDate = endDate;
        }
    }
}
