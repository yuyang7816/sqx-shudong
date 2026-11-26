package com.sqx.modules.soulmate.shop.earnings.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.dao.UserMoneyDetailsDao;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.entity.UserMoney;
import com.sqx.modules.app.entity.UserMoneyDetails;
import com.sqx.modules.app.service.UserMoneyService;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.common.entity.CommonInfo;
import com.sqx.modules.common.service.CommonInfoService;
import com.sqx.modules.pay.dao.CashOutDao;
import com.sqx.modules.pay.entity.CashOut;
import com.sqx.modules.pay.service.CashOutService;
import com.sqx.modules.pay.util.WithdrawSettleUtil;
import com.sqx.modules.soulmate.auth.entity.SoulmateStaffProfileEntity;
import com.sqx.modules.soulmate.common.exception.SoulmateBizException;
import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.shop.ShopWithdrawChannelUtil;
import com.sqx.modules.soulmate.shop.earnings.dao.SoulmateShopEarningsDao;
import com.sqx.modules.soulmate.shop.earnings.dto.ShopEarningsDayRow;
import com.sqx.modules.soulmate.shop.earnings.dto.ShopWithdrawAlipayAccountRequest;
import com.sqx.modules.soulmate.shop.earnings.dto.ShopWithdrawRequest;
import com.sqx.modules.soulmate.shop.earnings.dto.ShopWithdrawWechatAccountRequest;
import com.sqx.modules.soulmate.shop.earnings.dto.StaffEarningsRankRow;
import com.sqx.modules.soulmate.shop.earnings.service.SoulmateShopEarningsService;
import com.sqx.modules.soulmate.shop.earnings.vo.ShopEarningTransactionVO;
import com.sqx.modules.soulmate.shop.earnings.vo.ShopEarningsVO;
import com.sqx.modules.soulmate.shop.earnings.vo.ShopWithdrawMetaVO;
import com.sqx.modules.soulmate.shop.earnings.vo.ShopWithdrawResultVO;
import com.sqx.modules.soulmate.shop.earnings.vo.StaffEarningsRankItemVO;
import com.sqx.modules.soulmate.shop.earnings.vo.StaffEarningsRankVO;
import com.sqx.modules.soulmate.stafflevel.service.SoulmateStaffLevelService;
import org.apache.commons.lang.StringUtils;
import org.apache.http.HttpStatus;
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
public class SoulmateShopEarningsServiceImpl implements SoulmateShopEarningsService {

    /** common_info.type：提现手续费率（小数，0.1=10%） */
    private static final int COMMON_TYPE_FEE_RATE = 152;
    /** common_info.type：每日提现次数上限 */
    private static final int COMMON_TYPE_DAILY_LIMIT = 903;
    private static final BigDecimal DEFAULT_FEE_RATE = new BigDecimal("0.01");
    private static final int DEFAULT_DAILY_LIMIT = 1;

    @Autowired
    private UserMoneyService userMoneyService;
    @Autowired
    private UserMoneyDetailsDao userMoneyDetailsDao;
    @Autowired
    private CashOutService cashOutService;
    @Autowired
    private CashOutDao cashOutDao;
    @Autowired
    private SoulmateShopEarningsDao earningsDao;
    @Autowired
    private SoulmateStaffLevelService staffLevelService;
    @Autowired
    private CommonInfoService commonInfoService;
    @Autowired
    private UserService userService;

    @Override
    public ShopEarningsVO getEarnings(SoulmateStaffProfileEntity profile) {
        UserMoney wallet = userMoneyService.selectUserMoneyByUserId(profile.getUserId());
        BigDecimal withdrawable = wallet != null && wallet.getEarningsMoney() != null
                ? wallet.getEarningsMoney() : BigDecimal.ZERO;
        BigDecimal pending = earningsDao.sumPendingSettlement(profile.getStaffNo());
        BigDecimal earned = earningsDao.sumStaffIncomeTotal(profile.getUserId());
        BigDecimal totalAssets = (earned != null ? earned : BigDecimal.ZERO)
                .add(pending != null ? pending : BigDecimal.ZERO);

        ShopEarningsVO vo = new ShopEarningsVO();
        vo.setWithdrawable(formatMoney(withdrawable));
        vo.setTotalAssets(formatMoney(totalAssets));
        vo.setPending(formatMoney(pending));
        vo.setDailyStats(buildDailyStats(profile, 7));
        vo.setMonthlyStats(buildMonthlyStats(profile));
        fillShareRules(vo, profile);
        return vo;
    }

    private void fillShareRules(ShopEarningsVO vo, SoulmateStaffProfileEntity profile) {
        String levelName = StringUtils.defaultIfBlank(profile.getBadge(), staffLevelService.defaultLevelName());
        BigDecimal shareRate = staffLevelService.resolveShareRate(levelName);
        String rateText = shareRate.stripTrailingZeros().toPlainString();
        BigDecimal platformRate = new BigDecimal("100").subtract(shareRate);
        if (platformRate.compareTo(BigDecimal.ZERO) < 0) {
            platformRate = BigDecimal.ZERO;
        }
        String platformText = platformRate.stripTrailingZeros().toPlainString();
        vo.setLevelName(levelName);
        vo.setShareRate(rateText);
        List<String> rules = new ArrayList<>();
        rules.add("您当前为「" + levelName + "」店员，盲盒、指定订单、打赏礼物、表白礼物等全部收益按 " + rateText
                + "% 结算，平台收取 " + platformText + "%。");
        rules.add("提现申请将在 1-3 个工作日内审核到账。");
        vo.setPlatformRules(rules);
    }

    @Override
    public PageVo<ShopEarningTransactionVO> listTransactions(SoulmateStaffProfileEntity profile, int page, int limit) {
        int safePage = Math.max(page, 1);
        int safeLimit = Math.min(Math.max(limit, 1), 50);
        IPage<UserMoneyDetails> pageResult = userMoneyDetailsDao.selectPage(
                new Page<>(safePage, safeLimit),
                new QueryWrapper<UserMoneyDetails>()
                        .eq("user_id", profile.getUserId())
                        .in("classify", 4, 5, 6, 10)
                        .orderByDesc("create_time"));
        Map<String, Integer> cashOutStateByTime = loadCashOutStateMap(profile.getUserId());
        List<ShopEarningTransactionVO> list = new ArrayList<>();
        for (UserMoneyDetails detail : pageResult.getRecords()) {
            list.add(toTransactionVo(detail, cashOutStateByTime));
        }
        PageVo<ShopEarningTransactionVO> vo = new PageVo<>();
        vo.setPage(safePage);
        vo.setLimit(safeLimit);
        vo.setTotal(pageResult.getTotal());
        vo.setList(list);
        return vo;
    }

    @Override
    public ShopWithdrawMetaVO getWithdrawMeta(SoulmateStaffProfileEntity profile) {
        return buildWithdrawMeta(profile);
    }

    @Override
    public ShopWithdrawMetaVO saveWechatAccount(SoulmateStaffProfileEntity profile,
                                                ShopWithdrawWechatAccountRequest request) {
        if (request == null || StringUtils.isBlank(request.getWxImg())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "请上传微信收款码");
        }
        UserEntity user = requireUser(profile.getUserId());
        user.setWxImg(request.getWxImg().trim());
        userService.updateById(user);
        return buildWithdrawMeta(profile);
    }

    @Override
    public ShopWithdrawMetaVO saveAlipayAccount(SoulmateStaffProfileEntity profile,
                                                ShopWithdrawAlipayAccountRequest request) {
        if (request == null) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "请填写支付宝信息");
        }
        String name = StringUtils.trimToEmpty(request.getName());
        String phone = StringUtils.trimToEmpty(request.getPhone());
        if (StringUtils.isBlank(name)) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "请填写真实姓名");
        }
        if (!phone.matches("^1\\d{10}$")) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "请填写正确手机号");
        }
        UserEntity user = requireUser(profile.getUserId());
        user.setZhiFuBaoName(name);
        user.setZhiFuBao(phone);
        userService.updateById(user);
        return buildWithdrawMeta(profile);
    }

    @Override
    public ShopWithdrawResultVO withdraw(SoulmateStaffProfileEntity profile, ShopWithdrawRequest request) {
        if (request == null || request.getAmount() == null || request.getAmount() <= 0) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "请输入有效的提现金额");
        }
        String channel = StringUtils.defaultIfBlank(request.getChannel(), "wechat").trim().toLowerCase(Locale.ROOT);
        if (!ShopWithdrawChannelUtil.isSupported(channel)) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "提现渠道仅支持微信或支付宝");
        }

        UserEntity user = requireUser(profile.getUserId());
        if ("wechat".equals(channel)) {
            if (StringUtils.isBlank(user.getWxImg())) {
                throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "请先绑定微信收款码");
            }
        } else {
            if (StringUtils.isBlank(user.getZhiFuBaoName()) || StringUtils.isBlank(user.getZhiFuBao())) {
                throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "请先绑定支付宝姓名和手机号");
            }
        }

        int dailyLimit = resolveDailyLimit();
        int todayCount = countTodayWithdraw(profile.getUserId());
        if (todayCount >= dailyLimit) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "今日提现次数已达上限（" + dailyLimit + "次）");
        }

        Integer classify = ShopWithdrawChannelUtil.toClassify(channel);
        Result legacy = cashOutService.cashMoney(profile.getUserId(), request.getAmount(), classify);
        if (legacy == null || !Integer.valueOf(0).equals(legacy.get("code"))) {
            String msg = legacy != null && legacy.get("msg") != null ? String.valueOf(legacy.get("msg")) : "提现失败";
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, msg);
        }

        BigDecimal amount = BigDecimal.valueOf(request.getAmount()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal fee = WithdrawSettleUtil.calcFee(amount, resolveFeeRate());
        BigDecimal actual = WithdrawSettleUtil.calcActual(amount, fee);
        ShopWithdrawResultVO vo = new ShopWithdrawResultVO();
        vo.setAmount(amount.toPlainString());
        vo.setFee(fee.toPlainString());
        vo.setActual(actual.toPlainString());
        vo.setChannel(channel);
        vo.setStatus("pending");
        vo.setMessage("提现申请已提交，预计三天内到账");
        return vo;
    }

    private ShopWithdrawMetaVO buildWithdrawMeta(SoulmateStaffProfileEntity profile) {
        UserMoney wallet = userMoneyService.selectUserMoneyByUserId(profile.getUserId());
        BigDecimal withdrawable = wallet != null && wallet.getEarningsMoney() != null
                ? wallet.getEarningsMoney() : BigDecimal.ZERO;
        UserEntity user = userService.selectUserById(profile.getUserId());
        BigDecimal feeRate = resolveFeeRate();
        int dailyLimit = resolveDailyLimit();
        int todayCount = countTodayWithdraw(profile.getUserId());

        ShopWithdrawMetaVO vo = new ShopWithdrawMetaVO();
        vo.setWithdrawable(formatMoney(withdrawable));
        vo.setFeeRate(feeRate.stripTrailingZeros().toPlainString());
        vo.setDailyLimit(dailyLimit);
        vo.setTodayCount(todayCount);
        if (user != null) {
            vo.setWxImg(StringUtils.defaultString(user.getWxImg()));
            vo.setAlipayName(StringUtils.defaultString(user.getZhiFuBaoName()));
            vo.setAlipayPhone(StringUtils.defaultString(user.getZhiFuBao()));
        } else {
            vo.setWxImg("");
            vo.setAlipayName("");
            vo.setAlipayPhone("");
        }
        String feePercent = feeRate.multiply(new BigDecimal("100")).stripTrailingZeros().toPlainString();
        List<String> rules = new ArrayList<>();
        rules.add("申请提现后预计三天内到账；");
        rules.add("提现需扣除 " + feePercent + "% 的渠道手续费；");
        rules.add("每日限提现 " + dailyLimit + " 次。");
        vo.setRules(rules);
        return vo;
    }

    private UserEntity requireUser(Long userId) {
        UserEntity user = userService.selectUserById(userId);
        if (user == null) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "用户不存在");
        }
        return user;
    }

    private BigDecimal resolveFeeRate() {
        try {
            CommonInfo info = commonInfoService.findOne(COMMON_TYPE_FEE_RATE);
            if (info != null && StringUtils.isNotBlank(info.getValue())) {
                BigDecimal rate = new BigDecimal(info.getValue().trim());
                if (rate.compareTo(BigDecimal.ZERO) >= 0) {
                    return rate;
                }
            }
        } catch (Exception ignored) {
            // fallback
        }
        return DEFAULT_FEE_RATE;
    }

    private int resolveDailyLimit() {
        try {
            CommonInfo info = commonInfoService.findOne(COMMON_TYPE_DAILY_LIMIT);
            if (info != null && StringUtils.isNotBlank(info.getValue())) {
                int limit = Integer.parseInt(info.getValue().trim());
                if (limit > 0) {
                    return limit;
                }
            }
        } catch (Exception ignored) {
            // fallback
        }
        return DEFAULT_DAILY_LIMIT;
    }

    private int countTodayWithdraw(Long userId) {
        if (userId == null) {
            return 0;
        }
        String day = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        Integer count = cashOutDao.selectCount(new QueryWrapper<CashOut>()
                .eq("user_id", userId)
                .likeRight("create_at", day));
        return count != null ? count : 0;
    }

    private Map<String, Integer> loadCashOutStateMap(Long userId) {
        Map<String, Integer> map = new HashMap<>();
        if (userId == null) {
            return map;
        }
        List<CashOut> rows = cashOutDao.selectList(new QueryWrapper<CashOut>()
                .eq("user_id", userId)
                .orderByDesc("id")
                .last("LIMIT 100"));
        if (rows == null) {
            return map;
        }
        for (CashOut row : rows) {
            if (row == null || StringUtils.isBlank(row.getCreateAt()) || row.getState() == null) {
                continue;
            }
            map.putIfAbsent(row.getCreateAt().trim(), row.getState());
        }
        return map;
    }

    private ShopEarningTransactionVO toTransactionVo(UserMoneyDetails detail, Map<String, Integer> cashOutStateByTime) {
        ShopEarningTransactionVO vo = new ShopEarningTransactionVO();
        vo.setId(String.valueOf(detail.getId()));
        vo.setTitle(StringUtils.defaultIfBlank(detail.getTitle(), "收益变动"));
        vo.setDate(formatDate(detail.getCreateTime()));
        vo.setAmount(formatMoney(detail.getMoney()));
        boolean expense = detail.getType() != null && detail.getType() == 2;
        vo.setType(expense ? "expense" : "income");
        if (expense) {
            Integer cashState = null;
            if (cashOutStateByTime != null && StringUtils.isNotBlank(detail.getCreateTime())) {
                cashState = cashOutStateByTime.get(detail.getCreateTime().trim());
            }
            if (cashState != null && cashState == 1) {
                vo.setStatus("已到账");
                vo.setStatusType("done");
            } else if (cashState != null && cashState == -1) {
                vo.setStatus("已拒绝");
                vo.setStatusType("reject");
            } else if (detail.getState() != null && detail.getState() == 2) {
                vo.setStatus("已到账");
                vo.setStatusType("done");
            } else if (detail.getState() != null && detail.getState() == 3) {
                vo.setStatus("已拒绝");
                vo.setStatusType("reject");
            } else {
                vo.setStatus("审核中");
                vo.setStatusType("review");
            }
            vo.setLink("withdraw");
        } else {
            vo.setStatus("已到账");
            vo.setStatusType("done");
            String title = StringUtils.defaultString(detail.getTitle());
            if (title.contains("打赏") || title.contains("表白")) {
                vo.setLink("tip");
            } else {
                vo.setLink("order");
                vo.setOrderId(extractOrderNoFromTitle(title));
            }
        }
        vo.setSub(StringUtils.defaultString(detail.getContent()));
        if (vo.getOrderId() == null) {
            vo.setOrderId("");
        }
        return vo;
    }

    /** 从「订单完成：SD…」标题解析订单号，供跳转店员订单详情 */
    private String extractOrderNoFromTitle(String title) {
        if (StringUtils.isBlank(title)) {
            return "";
        }
        String t = title.trim();
        for (String prefix : new String[]{"订单完成：", "订单完成:"}) {
            if (t.startsWith(prefix)) {
                return t.substring(prefix.length()).trim();
            }
        }
        return "";
    }

    private List<ShopEarningsVO.ShopEarningsStatVO> buildDailyStats(SoulmateStaffProfileEntity profile, int days) {
        Map<String, ShopEarningsDayRow> map = mergeEarningsDayRows(
                earningsDao.listDailyIncome(profile.getStaffNo(), days),
                earningsDao.listDailyStaffEarn(profile.getUserId(), days));
        List<ShopEarningsVO.ShopEarningsStatVO> list = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        for (int i = 0; i < days; i++) {
            String key = new SimpleDateFormat("yyyy-MM-dd").format(cal.getTime());
            ShopEarningsDayRow row = map.get(key);
            ShopEarningsVO.ShopEarningsStatVO item = new ShopEarningsVO.ShopEarningsStatVO();
            item.setDate(key);
            item.setOrders(row != null && row.getOrderCount() != null ? row.getOrderCount() : 0L);
            item.setTips(row != null && row.getTipCount() != null ? row.getTipCount() : 0L);
            item.setIncome(formatMoney(row != null ? row.getIncome() : BigDecimal.ZERO));
            list.add(item);
            cal.add(Calendar.DAY_OF_MONTH, -1);
        }
        return list;
    }

    private List<ShopEarningsVO.ShopEarningsStatVO> buildMonthlyStats(SoulmateStaffProfileEntity profile) {
        Map<String, ShopEarningsDayRow> map = mergeEarningsDayRows(
                earningsDao.listDailyIncome(profile.getStaffNo(), 90),
                earningsDao.listDailyStaffEarn(profile.getUserId(), 90));
        if (map.isEmpty()) {
            return Collections.emptyList();
        }
        Map<String, ShopEarningsVO.ShopEarningsStatVO> monthMap = new HashMap<>();
        for (ShopEarningsDayRow row : map.values()) {
            if (row == null || StringUtils.isBlank(row.getStatDate()) || row.getStatDate().length() < 7) {
                continue;
            }
            String monthKey = row.getStatDate().substring(0, 7);
            ShopEarningsVO.ShopEarningsStatVO item = monthMap.get(monthKey);
            if (item == null) {
                item = new ShopEarningsVO.ShopEarningsStatVO();
                item.setMonth(formatMonthLabel(monthKey));
                item.setOrders(0L);
                item.setTips(0L);
                item.setIncome("0.00");
                monthMap.put(monthKey, item);
            }
            item.setOrders(item.getOrders() + (row.getOrderCount() != null ? row.getOrderCount() : 0L));
            item.setTips(item.getTips() + (row.getTipCount() != null ? row.getTipCount() : 0L));
            BigDecimal income = parseMoney(item.getIncome()).add(row.getIncome() != null ? row.getIncome() : BigDecimal.ZERO);
            item.setIncome(formatMoney(income));
        }
        List<String> keys = new ArrayList<>(monthMap.keySet());
        Collections.sort(keys, Collections.reverseOrder());
        List<ShopEarningsVO.ShopEarningsStatVO> list = new ArrayList<>();
        for (String key : keys) {
            list.add(monthMap.get(key));
            if (list.size() >= 6) {
                break;
            }
        }
        return list;
    }

    private Map<String, ShopEarningsDayRow> mergeEarningsDayRows(List<ShopEarningsDayRow> orderRows,
                                                                List<ShopEarningsDayRow> incomeRows) {
        Map<String, ShopEarningsDayRow> map = new HashMap<>();
        if (orderRows != null) {
            for (ShopEarningsDayRow row : orderRows) {
                if (row == null || StringUtils.isBlank(row.getStatDate())) {
                    continue;
                }
                ShopEarningsDayRow item = new ShopEarningsDayRow();
                item.setStatDate(row.getStatDate());
                item.setOrderCount(row.getOrderCount() != null ? row.getOrderCount() : 0L);
                item.setTipCount(row.getTipCount() != null ? row.getTipCount() : 0L);
                item.setIncome(BigDecimal.ZERO);
                map.put(row.getStatDate(), item);
            }
        }
        if (incomeRows != null) {
            for (ShopEarningsDayRow row : incomeRows) {
                if (row == null || StringUtils.isBlank(row.getStatDate())) {
                    continue;
                }
                ShopEarningsDayRow item = map.get(row.getStatDate());
                if (item == null) {
                    item = new ShopEarningsDayRow();
                    item.setStatDate(row.getStatDate());
                    item.setOrderCount(0L);
                    item.setTipCount(0L);
                    map.put(row.getStatDate(), item);
                }
                item.setIncome(row.getIncome() != null ? row.getIncome() : BigDecimal.ZERO);
            }
        }
        return map;
    }

    private String formatMonthLabel(String yyyyMm) {
        try {
            String[] parts = yyyyMm.split("-");
            return parts[0] + "年" + Integer.parseInt(parts[1]) + "月";
        } catch (Exception e) {
            return yyyyMm;
        }
    }

    private BigDecimal parseMoney(String text) {
        if (StringUtils.isBlank(text)) {
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(text.replace(",", ""));
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    private String formatMoney(BigDecimal value) {
        BigDecimal v = value != null ? value : BigDecimal.ZERO;
        return new DecimalFormat("#,##0.0").format(v.setScale(1, RoundingMode.HALF_UP));
    }

    private String formatDate(String createTime) {
        if (StringUtils.isBlank(createTime)) {
            return "";
        }
        try {
            Date date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(createTime);
            return new SimpleDateFormat("yyyy-MM-dd").format(date);
        } catch (Exception e) {
            return createTime.length() >= 10 ? createTime.substring(0, 10) : createTime;
        }
    }

    @Override
    public StaffEarningsRankVO listEarningsRank(String periodType, String date, int limit,
                                                SoulmateStaffProfileEntity viewer) {
        String normalizedType = normalizePeriodType(periodType);
        PeriodRange range = resolvePeriodRange(normalizedType, date);
        int safeLimit = limit <= 0 ? 50 : Math.min(limit, 200);

        List<StaffEarningsRankRow> rows = earningsDao.listStaffEarningsRank(
                range.startTime, range.endTime, safeLimit);
        if (rows == null) {
            rows = Collections.emptyList();
        }

        Long viewerUserId = viewer != null ? viewer.getUserId() : null;
        List<StaffEarningsRankItemVO> list = new ArrayList<>();
        StaffEarningsRankItemVO mineInList = null;
        for (int i = 0; i < rows.size(); i++) {
            StaffEarningsRankRow row = rows.get(i);
            StaffEarningsRankItemVO item = toRankItem(row, i + 1, viewerUserId);
            list.add(item);
            if (Boolean.TRUE.equals(item.getIsMe())) {
                mineInList = item;
            }
        }

        StaffEarningsRankVO vo = new StaffEarningsRankVO();
        vo.setPeriodType(normalizedType);
        vo.setDate(range.dateValue);
        vo.setPeriodLabel(range.label);
        vo.setTotal(list.size());
        vo.setList(list);
        vo.setMine(resolveMineRank(viewer, range, mineInList, list.size()));
        return vo;
    }

    private StaffEarningsRankItemVO resolveMineRank(SoulmateStaffProfileEntity viewer,
                                                    PeriodRange range,
                                                    StaffEarningsRankItemVO mineInList,
                                                    int listSize) {
        if (viewer == null || viewer.getUserId() == null) {
            return null;
        }
        if (mineInList != null) {
            return mineInList;
        }
        BigDecimal mineEarn = earningsDao.sumStaffNetEarningsInRange(
                viewer.getUserId(), range.startTime, range.endTime);
        if (mineEarn == null) {
            mineEarn = BigDecimal.ZERO;
        }
        StaffEarningsRankItemVO mine = new StaffEarningsRankItemVO();
        mine.setStaffNo(viewer.getStaffNo());
        mine.setName(StringUtils.defaultIfBlank(viewer.getDisplayName(), "我"));
        mine.setAvatar(StringUtils.defaultString(viewer.getAvatar()));
        mine.setBadge(StringUtils.defaultString(viewer.getBadge()));
        mine.setEarnings(formatMoney(mineEarn));
        mine.setIsMe(true);
        if (mineEarn.compareTo(BigDecimal.ZERO) <= 0) {
            mine.setRank(null);
            return mine;
        }
        int higher = earningsDao.countStaffWithHigherEarnings(mineEarn, range.startTime, range.endTime);
        mine.setRank(higher + 1);
        // 未进入返回列表时仍给出真实名次
        if (listSize > 0 && mine.getRank() > listSize) {
            return mine;
        }
        return mine;
    }

    private StaffEarningsRankItemVO toRankItem(StaffEarningsRankRow row, int rank, Long viewerUserId) {
        StaffEarningsRankItemVO item = new StaffEarningsRankItemVO();
        item.setRank(rank);
        item.setStaffNo(row.getStaffNo());
        item.setName(StringUtils.defaultIfBlank(row.getName(), "店员"));
        item.setAvatar(StringUtils.defaultString(row.getAvatar()));
        item.setBadge(StringUtils.defaultString(row.getBadge()));
        item.setEarnings(formatMoney(row.getEarnings()));
        boolean isMe = viewerUserId != null && row.getUserId() != null && viewerUserId.equals(row.getUserId());
        item.setIsMe(isMe);
        return item;
    }

    private String normalizePeriodType(String periodType) {
        if ("month".equalsIgnoreCase(periodType)) {
            return "month";
        }
        if ("year".equalsIgnoreCase(periodType)) {
            return "year";
        }
        return "day";
    }

    private PeriodRange resolvePeriodRange(String periodType, String date) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        PeriodRange range = new PeriodRange();
        SimpleDateFormat dayFmt = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat monthFmt = new SimpleDateFormat("yyyy-MM");
        SimpleDateFormat yearFmt = new SimpleDateFormat("yyyy");
        SimpleDateFormat timeFmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        try {
            if ("year".equals(periodType)) {
                int year = StringUtils.isNotBlank(date)
                        ? Integer.parseInt(date.trim().substring(0, Math.min(4, date.trim().length())))
                        : cal.get(Calendar.YEAR);
                cal.set(Calendar.YEAR, year);
                cal.set(Calendar.MONTH, Calendar.JANUARY);
                cal.set(Calendar.DAY_OF_MONTH, 1);
                range.startTime = timeFmt.format(cal.getTime());
                range.dateValue = yearFmt.format(cal.getTime());
                range.label = year + "年";
                cal.add(Calendar.YEAR, 1);
                range.endTime = timeFmt.format(cal.getTime());
            } else if ("month".equals(periodType)) {
                if (StringUtils.isNotBlank(date) && date.trim().length() >= 7) {
                    Date parsed = monthFmt.parse(date.trim().substring(0, 7));
                    cal.setTime(parsed);
                }
                cal.set(Calendar.DAY_OF_MONTH, 1);
                range.startTime = timeFmt.format(cal.getTime());
                range.dateValue = monthFmt.format(cal.getTime());
                range.label = formatMonthLabel(range.dateValue);
                cal.add(Calendar.MONTH, 1);
                range.endTime = timeFmt.format(cal.getTime());
            } else {
                if (StringUtils.isNotBlank(date) && date.trim().length() >= 10) {
                    Date parsed = dayFmt.parse(date.trim().substring(0, 10));
                    cal.setTime(parsed);
                }
                range.startTime = timeFmt.format(cal.getTime());
                range.dateValue = dayFmt.format(cal.getTime());
                range.label = range.dateValue;
                cal.add(Calendar.DAY_OF_MONTH, 1);
                range.endTime = timeFmt.format(cal.getTime());
            }
        } catch (Exception e) {
            // 解析失败回退到当天
            Calendar now = Calendar.getInstance();
            now.set(Calendar.HOUR_OF_DAY, 0);
            now.set(Calendar.MINUTE, 0);
            now.set(Calendar.SECOND, 0);
            now.set(Calendar.MILLISECOND, 0);
            range.startTime = timeFmt.format(now.getTime());
            range.dateValue = dayFmt.format(now.getTime());
            range.label = range.dateValue;
            now.add(Calendar.DAY_OF_MONTH, 1);
            range.endTime = timeFmt.format(now.getTime());
        }
        return range;
    }

    private static class PeriodRange {
        private String startTime;
        private String endTime;
        private String dateValue;
        private String label;
    }
}
