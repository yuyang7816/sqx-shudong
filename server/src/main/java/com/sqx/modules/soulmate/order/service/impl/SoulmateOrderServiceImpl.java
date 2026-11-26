package com.sqx.modules.soulmate.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.entity.UserMoneyDetails;
import com.sqx.modules.app.service.UserBrowseService;
import com.sqx.modules.app.service.UserMoneyDetailsService;
import com.sqx.modules.app.service.UserMoneyService;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.gift.dao.GiftDao;
import com.sqx.modules.gift.entity.Gift;
import com.sqx.modules.soulmate.auth.dao.SoulmateStaffProfileDao;
import com.sqx.modules.soulmate.auth.entity.SoulmateStaffProfileEntity;
import com.sqx.modules.soulmate.common.exception.SoulmateBizException;
import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.message.service.SoulmateNotifyPublisher;
import com.sqx.modules.soulmate.order.dao.SoulmateOrderDao;
import com.sqx.modules.soulmate.order.dto.CreateOrderRequest;
import com.sqx.modules.soulmate.order.entity.SoulmateOrderEntity;
import com.sqx.modules.soulmate.order.service.SoulmateOrderService;
import com.sqx.modules.soulmate.order.vo.AdminOrderVO;
import com.sqx.modules.soulmate.order.vo.OrderDetailVO;
import com.sqx.modules.soulmate.order.vo.OrderListItemVO;
import com.sqx.modules.soulmate.order.vo.OrderVO;
import com.sqx.modules.soulmate.order.vo.ShopOrderVO;
import com.sqx.modules.soulmate.shop.ordersettings.entity.SoulmateShopOrderSettingsEntity;
import com.sqx.modules.soulmate.shop.ordersettings.service.SoulmateShopOrderSettingsService;
import com.sqx.modules.soulmate.staff.dao.SoulmateStaffQueryDao;
import com.sqx.modules.soulmate.staff.dto.StaffQueryRow;
import com.sqx.modules.soulmate.staff.util.StaffFilterUtil;
import com.sqx.modules.soulmate.stafflevel.service.SoulmateStaffLevelService;
import com.sqx.modules.soulmate.pay.SoulmateCashDraftStore;
import com.sqx.modules.soulmate.pay.SoulmateCashPayService;
import com.sqx.modules.soulmate.tip.service.SoulmateTipAmountService;
import com.sqx.modules.soulmate.wallet.constant.WalletBizType;
import com.sqx.modules.soulmate.wallet.dto.WalletDeductParam;
import com.sqx.modules.soulmate.wallet.dto.WalletRefundParam;
import com.sqx.modules.soulmate.wallet.service.SoulmateWalletService;
import com.sqx.modules.taking.dao.OrderTakingCommentDao;
import com.sqx.modules.taking.entity.TakingCommnt;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
public class SoulmateOrderServiceImpl implements SoulmateOrderService {

    private static final String TYPE_DESIGNATED = "designated";
    private static final String TYPE_BLINDBOX = "blindbox";
    private static final String TYPE_TIP = "tip";
    private static final String TYPE_CONFESSION_GIFT = "confessionGift";

    private static final String STATUS_UNPAID = "unpaid";
    private static final String STATUS_PENDING = "pending";
    private static final String STATUS_IN_PROGRESS = "in_progress";
    private static final String STATUS_COMPLETED = "completed";
    private static final String STATUS_CANCELLED = "cancelled";
    private static final String STATUS_AFTER_SALES = "after_sales";
    private static final String STATUS_REJECTED = "rejected";
    private static final String STATUS_REFUNDED = "refunded";

    private static final String COMPLETE_BY_USER = "user";
    private static final String COMPLETE_BY_STAFF = "staff";
    private static final String COMPLETE_BY_AUTO = "auto";

    private static final String STAFF_STATUS_ACTIVE = "active";
    /** 店员收益流水 classify，对齐收益明细查询 4/5/6/10 */
    private static final int CLASSIFY_TIP_INCOME = 10;
    private static final int CLASSIFY_ORDER_INCOME = 4;

    private static final long DEFAULT_SERVICE_DURATION_MS = 60L * 60 * 1000;
    private static final Pattern DURATION_NUMBER = Pattern.compile("(\\d+)");

    private static final AtomicInteger ORDER_SEQ = new AtomicInteger(0);

    @Autowired
    private SoulmateOrderDao orderDao;
    @Autowired
    private SoulmateStaffQueryDao staffQueryDao;
    @Autowired
    private SoulmateStaffProfileDao staffProfileDao;
    @Autowired
    private SoulmateWalletService walletService;
    @Autowired
    private SoulmateCashPayService cashPayService;
    @Autowired
    private SoulmateCashDraftStore cashDraftStore;
    @Autowired
    private UserService userService;
    @Autowired
    private UserMoneyService userMoneyService;
    @Autowired
    private UserMoneyDetailsService userMoneyDetailsService;
    @Autowired
    private GiftDao giftDao;
    @Autowired
    private SoulmateTipAmountService tipAmountService;
    @Autowired
    private SoulmateNotifyPublisher notifyPublisher;
    @Autowired
    private SoulmateStaffLevelService staffLevelService;
    @Autowired
    private UserBrowseService userBrowseService;
    @Autowired
    private OrderTakingCommentDao commentDao;
    @Autowired
    private SoulmateShopOrderSettingsService shopOrderSettingsService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO createOrder(Long userId, CreateOrderRequest request, HttpServletRequest httpRequest) {
        if (request == null || StringUtils.isBlank(request.getType())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "订单类型不能为空");
        }
        String orderType = request.getType().trim().toLowerCase();
        if (TYPE_TIP.equals(orderType)) {
            return createTipOrder(userId, request, httpRequest);
        }
        if (TYPE_DESIGNATED.equals(orderType)) {
            return createDesignatedOrder(userId, request, httpRequest);
        }
        if (TYPE_BLINDBOX.equals(orderType)) {
            return createBlindboxOrder(userId, request, httpRequest);
        }
        throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "暂不支持该订单类型：" + orderType);
    }

    @Override
    public PageVo<OrderListItemVO> listUserOrders(Long userId, int page, int limit, String status, String orderType) {
        QueryWrapper<SoulmateOrderEntity> wrapper = new QueryWrapper<SoulmateOrderEntity>()
                .eq("user_id", userId)
                .in("order_type", TYPE_DESIGNATED, TYPE_BLINDBOX)
                .ne("status", STATUS_UNPAID)
                .orderByDesc("created_at");
        if (StringUtils.isNotBlank(status)) {
            wrapper.eq("status", status.trim());
        }
        if (StringUtils.isNotBlank(orderType)) {
            wrapper.eq("order_type", orderType.trim().toLowerCase());
        }

        IPage<SoulmateOrderEntity> pageResult = orderDao.selectPage(new Page<>(page, limit), wrapper);
        Set<String> reviewedOrderNos = loadReviewedOrderNos(pageResult.getRecords());
        List<OrderListItemVO> list = new ArrayList<>();
        for (SoulmateOrderEntity entity : pageResult.getRecords()) {
            list.add(toListItemVo(entity, reviewedOrderNos));
        }

        PageVo<OrderListItemVO> vo = new PageVo<>();
        vo.setPage(page);
        vo.setLimit(limit);
        vo.setTotal(pageResult.getTotal());
        vo.setList(list);
        return vo;
    }

    @Override
    public OrderDetailVO getUserOrderDetail(Long userId, String orderId) {
        SoulmateOrderEntity entity = requireUserOrder(userId, orderId);
        return toDetailVo(entity, resolveEvaluated(entity));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO cancelUserOrder(Long userId, String orderId) {
        SoulmateOrderEntity entity = findByOrderKey(orderId);
        // 现金支付草稿：取消即丢弃，不落库
        if (entity == null) {
            SoulmateOrderEntity draft = cashDraftStore.loadOrderDraft(orderId);
            if (draft == null || !userId.equals(draft.getUserId())) {
                throw new SoulmateBizException(HttpStatus.SC_NOT_FOUND, "订单不存在");
            }
            cashDraftStore.deleteOrderDraft(orderId);
            draft.setStatus(STATUS_CANCELLED);
            draft.setUpdatedAt(new Date());
            return toOrderVo(draft);
        }
        if (!userId.equals(entity.getUserId())) {
            throw new SoulmateBizException(HttpStatus.SC_NOT_FOUND, "订单不存在");
        }
        if (!STATUS_PENDING.equals(entity.getStatus()) && !STATUS_UNPAID.equals(entity.getStatus())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "仅待支付/待接单订单可取消");
        }
        String prevStatus = entity.getStatus();
        // 待支付单直接删除，避免列表残留未支付订单
        if (STATUS_UNPAID.equals(prevStatus)) {
            cashDraftStore.deleteOrderDraft(entity.getOrderNo());
            orderDao.deleteById(entity.getId());
            entity.setStatus(STATUS_CANCELLED);
            entity.setUpdatedAt(new Date());
            return toOrderVo(entity);
        }
        Date now = new Date();
        entity.setStatus(STATUS_CANCELLED);
        entity.setUpdatedAt(now);
        orderDao.updateById(entity);

        if ("coin".equalsIgnoreCase(entity.getPayType()) && entity.getCoinAmount() != null && entity.getCoinAmount() > 0) {
            WalletRefundParam refund = new WalletRefundParam();
            refund.setAmount(BigDecimal.valueOf(entity.getCoinAmount()));
            refund.setBizType(WalletBizType.REFUND);
            refund.setBizId(entity.getOrderNo());
            refund.setTitle("订单取消退款·" + entity.getOrderNo());
            refund.setOrderId(entity.getOrderNo());
            walletService.refund(userId, refund);
        }

        return toOrderVo(entity);
    }

    @Override
    public PageVo<ShopOrderVO> listShopOrders(Long staffUserId, int page, int limit, String status) {
        SoulmateStaffProfileEntity profile = requireStaffProfile(staffUserId);
        QueryWrapper<SoulmateOrderEntity> wrapper = buildShopOrderQuery(profile.getStaffNo(), status);
        IPage<SoulmateOrderEntity> pageResult = orderDao.selectPage(new Page<>(page, limit), wrapper);

        List<ShopOrderVO> list = new ArrayList<>();
        for (SoulmateOrderEntity entity : pageResult.getRecords()) {
            list.add(toShopVo(entity));
        }

        PageVo<ShopOrderVO> vo = new PageVo<>();
        vo.setPage(page);
        vo.setLimit(limit);
        vo.setTotal(pageResult.getTotal());
        vo.setList(list);
        return vo;
    }

    @Override
    public ShopOrderVO getShopOrderDetail(Long staffUserId, String orderId) {
        SoulmateStaffProfileEntity profile = requireStaffProfile(staffUserId);
        SoulmateOrderEntity entity = requireShopAccessibleOrder(profile.getStaffNo(), orderId);
        return toShopVo(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ShopOrderVO acceptShopOrder(Long staffUserId, String orderId) {
        SoulmateStaffProfileEntity profile = requireStaffProfile(staffUserId);
        SoulmateShopOrderSettingsEntity settings = shopOrderSettingsService.loadOrCreate(profile);
        shopOrderSettingsService.assertCanAccept(profile, settings);

        SoulmateOrderEntity entity = requireShopAccessibleOrder(profile.getStaffNo(), orderId);
        if (!STATUS_PENDING.equals(entity.getStatus())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "仅待接单订单可接单");
        }

        Date now = new Date();
        if (StringUtils.isBlank(entity.getStaffNo())) {
            entity.setStaffNo(profile.getStaffNo());
            entity.setStaffName(StringUtils.defaultIfBlank(profile.getDisplayName(), profile.getStaffNo()));
        }
        entity.setStatus(STATUS_IN_PROGRESS);
        entity.setAcceptedAt(now);
        entity.setUpdatedAt(now);
        orderDao.updateById(entity);
        return toShopVo(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ShopOrderVO rejectShopOrder(Long staffUserId, String orderId) {
        SoulmateStaffProfileEntity profile = requireStaffProfile(staffUserId);
        SoulmateOrderEntity entity = requireShopAccessibleOrder(profile.getStaffNo(), orderId);
        if (!STATUS_PENDING.equals(entity.getStatus())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "仅待接单订单可拒单");
        }

        Date now = new Date();
        if (TYPE_BLINDBOX.equals(entity.getOrderType()) && StringUtils.isBlank(entity.getStaffNo())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "盲盒订单请由其他在线店员接单");
        }
        entity.setStatus(STATUS_REJECTED);
        entity.setUpdatedAt(now);
        orderDao.updateById(entity);
        return toShopVo(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO completeUserOrder(Long userId, String orderId) {
        SoulmateOrderEntity entity = requireUserOrder(userId, orderId);
        markOrderCompleted(entity, COMPLETE_BY_USER);
        return toOrderVo(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ShopOrderVO completeShopOrder(Long staffUserId, String orderId) {
        SoulmateStaffProfileEntity profile = requireStaffProfile(staffUserId);
        SoulmateOrderEntity entity = requireShopAccessibleOrder(profile.getStaffNo(), orderId);
        if (StringUtils.isBlank(entity.getStaffNo()) || !profile.getStaffNo().equals(entity.getStaffNo())) {
            throw new SoulmateBizException(HttpStatus.SC_FORBIDDEN, "无权完成该订单");
        }
        markOrderCompleted(entity, COMPLETE_BY_STAFF);
        return toShopVo(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int autoCompleteExpiredOrders() {
        List<SoulmateOrderEntity> candidates = orderDao.selectList(new QueryWrapper<SoulmateOrderEntity>()
                .eq("status", STATUS_IN_PROGRESS)
                .in("order_type", TYPE_DESIGNATED, TYPE_BLINDBOX)
                .isNotNull("accepted_at")
                .last("LIMIT 200"));
        if (candidates == null || candidates.isEmpty()) {
            return 0;
        }
        int completed = 0;
        long nowMs = System.currentTimeMillis();
        for (SoulmateOrderEntity entity : candidates) {
            if (entity.getAcceptedAt() == null) {
                continue;
            }
            long deadline = entity.getAcceptedAt().getTime() + resolveDurationMillis(entity.getDuration());
            if (nowMs < deadline) {
                continue;
            }
            try {
                markOrderCompleted(entity, COMPLETE_BY_AUTO);
                completed++;
            } catch (Exception e) {
                log.warn("自动完成订单失败 orderNo={}", entity.getOrderNo(), e);
            }
        }
        return completed;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int autoAcceptPendingBlindboxOrders() {
        List<SoulmateOrderEntity> pending = orderDao.selectList(new QueryWrapper<SoulmateOrderEntity>()
                .eq("order_type", TYPE_BLINDBOX)
                .eq("status", STATUS_PENDING)
                .and(w -> w.isNull("staff_no").or().eq("staff_no", ""))
                .orderByAsc("created_at")
                .last("LIMIT 50"));
        if (pending == null || pending.isEmpty()) {
            return 0;
        }
        int accepted = 0;
        for (SoulmateOrderEntity entity : pending) {
            try {
                if (shopOrderSettingsService.tryAutoAcceptBlindbox(entity)) {
                    accepted++;
                }
            } catch (Exception e) {
                log.warn("扫描自动接单失败 orderNo={}", entity.getOrderNo(), e);
            }
        }
        return accepted;
    }

    /**
     * 用户点完成 / 店员完成 / 自动完成：统一落 completed，并结算店员收益。
     */
    private void markOrderCompleted(SoulmateOrderEntity entity, String completeBy) {
        if (entity == null) {
            throw new SoulmateBizException(HttpStatus.SC_NOT_FOUND, "订单不存在");
        }
        if (STATUS_COMPLETED.equals(entity.getStatus())) {
            return;
        }
        if (!STATUS_IN_PROGRESS.equals(entity.getStatus())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "仅进行中的订单可完成");
        }
        Date now = new Date();
        entity.setStatus(STATUS_COMPLETED);
        entity.setCompletedAt(now);
        entity.setUpdatedAt(now);
        if (entity.getEvaluated() == null) {
            entity.setEvaluated(0);
        }
        orderDao.updateById(entity);

        creditStaffOrderEarnings(entity);
        publishOrderCompletedNotifies(entity, completeBy);
    }

    private void creditStaffOrderEarnings(SoulmateOrderEntity order) {
        if (order == null || StringUtils.isBlank(order.getStaffNo())) {
            return;
        }
        if (order.getCoinAmount() == null || order.getCoinAmount() <= 0) {
            return;
        }
        SoulmateStaffProfileEntity staffProfile = findStaffProfile(order.getStaffNo());
        if (staffProfile == null || staffProfile.getUserId() == null) {
            return;
        }
        Long staffUserId = staffProfile.getUserId();
        int existed = userMoneyDetailsService.count(new QueryWrapper<UserMoneyDetails>()
                .eq("user_id", staffUserId)
                .eq("title", "订单完成：" + order.getOrderNo()));
        if (existed > 0) {
            return;
        }

        BigDecimal gross = BigDecimal.valueOf(order.getCoinAmount());
        String levelName = staffProfile.getBadge();
        BigDecimal shareRate = staffLevelService.resolveShareRate(levelName);
        BigDecimal staffEarn = staffLevelService.calcStaffEarn(gross, shareRate);
        if (staffEarn.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        userMoneyService.updateEarningsMoney(1, staffUserId, staffEarn.doubleValue());

        UserMoneyDetails detail = new UserMoneyDetails();
        detail.setUserId(staffUserId);
        detail.setTitle("订单完成：" + order.getOrderNo());
        detail.setContent("服务订单完成到账：" + staffEarn
                + "（" + StringUtils.defaultIfBlank(levelName, "默认") + "·" + stripTrailingZeros(shareRate) + "%）");
        detail.setType(1);
        detail.setClassify(CLASSIFY_ORDER_INCOME);
        detail.setState(2);
        detail.setMoney(staffEarn);
        detail.setCreateTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        userMoneyDetailsService.save(detail);
    }

    private void publishOrderCompletedNotifies(SoulmateOrderEntity order, String completeBy) {
        if (order == null || StringUtils.isBlank(order.getOrderNo())) {
            return;
        }
        String orderNo = order.getOrderNo();
        String who;
        if (COMPLETE_BY_USER.equals(completeBy)) {
            who = "用户确认完成";
        } else if (COMPLETE_BY_STAFF.equals(completeBy)) {
            who = "店员确认完成";
        } else {
            who = "系统自动完成";
        }
        String preview = "订单 " + orderNo + " 已完成（" + who + "），欢迎留下评价。";

        if (order.getUserId() != null) {
            notifyPublisher.publishSystem(
                    order.getUserId(),
                    "user",
                    "ORD-DONE-U-" + orderNo,
                    "订单完成",
                    preview,
                    "/pages/order/detail?id=" + orderNo,
                    orderNo);
        }

        SoulmateStaffProfileEntity staff = findStaffProfile(order.getStaffNo());
        if (staff != null && staff.getUserId() != null) {
            notifyPublisher.publishSystem(
                    staff.getUserId(),
                    "shop",
                    "ORD-DONE-S-" + orderNo,
                    "订单完成",
                    "订单 " + orderNo + " 已完成（" + who + "）。",
                    "/pages/shop/order-detail?id=" + orderNo,
                    orderNo);
        }
    }

    private long resolveDurationMillis(String duration) {
        if (StringUtils.isBlank(duration)) {
            return DEFAULT_SERVICE_DURATION_MS;
        }
        String text = duration.trim();
        if (text.contains("包周")) {
            return 7L * 24 * 60 * 60 * 1000;
        }
        if (text.contains("全天")) {
            return 24L * 60 * 60 * 1000;
        }
        Matcher matcher = DURATION_NUMBER.matcher(text);
        if (!matcher.find()) {
            return DEFAULT_SERVICE_DURATION_MS;
        }
        int num;
        try {
            num = Integer.parseInt(matcher.group(1));
        } catch (NumberFormatException e) {
            return DEFAULT_SERVICE_DURATION_MS;
        }
        if (num <= 0) {
            return DEFAULT_SERVICE_DURATION_MS;
        }
        if (text.contains("小时") || text.contains("時")) {
            return num * 60L * 60 * 1000;
        }
        if (text.contains("分钟") || text.contains("分鐘") || text.contains("分")) {
            return num * 60L * 1000;
        }
        return DEFAULT_SERVICE_DURATION_MS;
    }

    @Override
    public PageVo<AdminOrderVO> listAdminOrders(int page, int limit, String orderType, String status, String orderNo,
                                                Long userId, String customerName) {
        QueryWrapper<SoulmateOrderEntity> wrapper = new QueryWrapper<SoulmateOrderEntity>()
                .orderByDesc("created_at");
        if (StringUtils.isNotBlank(orderType)) {
            String raw = orderType.trim().toLowerCase();
            if (raw.contains(",")) {
                List<String> types = new ArrayList<>();
                for (String part : raw.split(",")) {
                    if (StringUtils.isNotBlank(part)) {
                        types.add(part.trim());
                    }
                }
                if (!types.isEmpty()) {
                    wrapper.in("order_type", types);
                }
            } else {
                wrapper.eq("order_type", raw);
            }
        }
        if (StringUtils.isNotBlank(status)) {
            wrapper.eq("status", status.trim());
        }
        if (StringUtils.isNotBlank(orderNo)) {
            wrapper.eq("order_no", orderNo.trim());
        }
        if (userId != null) {
            wrapper.eq("user_id", userId);
        }
        if (StringUtils.isNotBlank(customerName)) {
            wrapper.like("customer_name", customerName.trim());
        }

        IPage<SoulmateOrderEntity> pageResult = orderDao.selectPage(new Page<>(page, limit), wrapper);
        List<AdminOrderVO> list = new ArrayList<>();
        for (SoulmateOrderEntity entity : pageResult.getRecords()) {
            list.add(toAdminVo(entity));
        }

        PageVo<AdminOrderVO> vo = new PageVo<>();
        vo.setPage(page);
        vo.setLimit(limit);
        vo.setTotal(pageResult.getTotal());
        vo.setList(list);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO cancelAdminOrder(String orderNo) {
        SoulmateOrderEntity entity = orderDao.selectOne(new QueryWrapper<SoulmateOrderEntity>()
                .eq("order_no", orderNo.trim()));
        if (entity == null) {
            throw new SoulmateBizException(HttpStatus.SC_NOT_FOUND, "订单不存在");
        }
        return cancelUserOrder(entity.getUserId(), orderNo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO refundAdminOrder(String orderNo) {
        SoulmateOrderEntity entity = orderDao.selectOne(new QueryWrapper<SoulmateOrderEntity>()
                .eq("order_no", orderNo.trim()));
        if (entity == null) {
            throw new SoulmateBizException(HttpStatus.SC_NOT_FOUND, "订单不存在");
        }
        markOrderRefunded(entity, "admin");
        return toOrderVo(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ShopOrderVO refundShopOrder(Long staffUserId, String orderId) {
        SoulmateStaffProfileEntity profile = requireStaffProfile(staffUserId);
        SoulmateOrderEntity entity = requireShopAccessibleOrder(profile.getStaffNo(), orderId);
        boolean owner = StringUtils.isNotBlank(entity.getStaffNo())
                && profile.getStaffNo().equals(entity.getStaffNo());
        // 盲盒待接单池（尚未归属店员）允许在线店员代为退款，与指定单退款规则对齐
        boolean blindboxPoolPending = TYPE_BLINDBOX.equals(entity.getOrderType())
                && STATUS_PENDING.equals(entity.getStatus())
                && StringUtils.isBlank(entity.getStaffNo());
        if (!owner && !blindboxPoolPending) {
            throw new SoulmateBizException(HttpStatus.SC_FORBIDDEN, "无权退款该订单");
        }
        markOrderRefunded(entity, "shop");
        return toShopVo(entity);
    }

    /**
     * 已支付订单退款：服务单与打赏均可；
     * cancelled/rejected/refunded 不可再退。
     */
    private void markOrderRefunded(SoulmateOrderEntity entity, String by) {
        if (entity == null) {
            throw new SoulmateBizException(HttpStatus.SC_NOT_FOUND, "订单不存在");
        }
        String status = entity.getStatus();
        if (STATUS_REFUNDED.equals(status)) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "订单已退款");
        }
        if (STATUS_UNPAID.equals(status)) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "待支付订单请直接取消，不可退款");
        }
        if (STATUS_CANCELLED.equals(status) || STATUS_REJECTED.equals(status)) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "该状态订单不可退款");
        }

        Date now = new Date();
        String prevStatus = status;
        boolean tipOrder = TYPE_TIP.equals(entity.getOrderType());
        entity.setStatus(STATUS_REFUNDED);
        entity.setUpdatedAt(now);
        orderDao.updateById(entity);

        if ("coin".equalsIgnoreCase(entity.getPayType())
                && entity.getCoinAmount() != null
                && entity.getCoinAmount() > 0
                && entity.getUserId() != null) {
            WalletRefundParam refund = new WalletRefundParam();
            refund.setAmount(BigDecimal.valueOf(entity.getCoinAmount()));
            refund.setBizType(WalletBizType.REFUND);
            refund.setBizId(entity.getOrderNo() + "-RF");
            refund.setTitle((tipOrder ? "打赏退款·" : "订单退款·") + entity.getOrderNo());
            refund.setOrderId(entity.getOrderNo());
            walletService.refund(entity.getUserId(), refund);
        }

        // 已结算的店员收益（服务完成 / 进行中若已入账 / 打赏到账）尝试扣回
        if (tipOrder
                || STATUS_COMPLETED.equals(prevStatus)
                || STATUS_AFTER_SALES.equals(prevStatus)
                || STATUS_IN_PROGRESS.equals(prevStatus)) {
            clawbackStaffOrderEarnings(entity);
        }

        if (entity.getUserId() != null) {
            String preview = tipOrder
                    ? ("打赏 " + entity.getOrderNo() + " 已退款至钱包。")
                    : ("订单 " + entity.getOrderNo() + " 已退款至钱包。");
            notifyPublisher.publishSystem(
                    entity.getUserId(),
                    "user",
                    "ORD-RF-U-" + entity.getOrderNo(),
                    tipOrder ? "打赏退款" : "订单退款",
                    preview,
                    tipOrder ? "/pages/wallet/transactions" : ("/pages/order/detail?id=" + entity.getOrderNo()),
                    entity.getOrderNo());
        }
        log.info("订单退款完成 orderNo={} type={} by={} prevStatus={}",
                entity.getOrderNo(), entity.getOrderType(), by, prevStatus);
    }

    private void clawbackStaffOrderEarnings(SoulmateOrderEntity order) {
        if (order == null || StringUtils.isBlank(order.getStaffNo())) {
            return;
        }
        SoulmateStaffProfileEntity staffProfile = findStaffProfile(order.getStaffNo());
        if (staffProfile == null || staffProfile.getUserId() == null) {
            return;
        }
        Long staffUserId = staffProfile.getUserId();
        int clawbackExists = userMoneyDetailsService.count(new QueryWrapper<UserMoneyDetails>()
                .eq("user_id", staffUserId)
                .eq("title", "订单退款扣回：" + order.getOrderNo()));
        if (clawbackExists > 0) {
            return;
        }

        UserMoneyDetails income = findStaffIncomeDetail(staffUserId, order);
        BigDecimal clawbackAmount = null;
        if (income != null && income.getMoney() != null && income.getMoney().compareTo(BigDecimal.ZERO) > 0) {
            clawbackAmount = income.getMoney();
        } else if (TYPE_TIP.equals(order.getOrderType())
                && order.getCoinAmount() != null
                && order.getCoinAmount() > 0) {
            // 历史打赏流水标题可能不含订单号：按分成规则重算应扣回金额
            String levelName = staffProfile.getBadge();
            BigDecimal shareRate = staffLevelService.resolveShareRate(levelName);
            clawbackAmount = staffLevelService.calcStaffEarn(BigDecimal.valueOf(order.getCoinAmount()), shareRate);
        }
        if (clawbackAmount == null || clawbackAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        userMoneyService.updateEarningsMoney(2, staffUserId, clawbackAmount.doubleValue());
        UserMoneyDetails detail = new UserMoneyDetails();
        detail.setUserId(staffUserId);
        detail.setTitle("订单退款扣回：" + order.getOrderNo());
        detail.setContent((TYPE_TIP.equals(order.getOrderType()) ? "打赏退款" : "订单退款")
                + "，扣回此前到账收益：" + clawbackAmount);
        detail.setType(2);
        detail.setClassify(TYPE_TIP.equals(order.getOrderType()) ? CLASSIFY_TIP_INCOME : CLASSIFY_ORDER_INCOME);
        detail.setState(2);
        detail.setMoney(clawbackAmount);
        detail.setCreateTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        userMoneyDetailsService.save(detail);
    }

    private UserMoneyDetails findStaffIncomeDetail(Long staffUserId, SoulmateOrderEntity order) {
        if (staffUserId == null || order == null || StringUtils.isBlank(order.getOrderNo())) {
            return null;
        }
        String orderNo = order.getOrderNo();
        UserMoneyDetails byOrderComplete = userMoneyDetailsService.getOne(new QueryWrapper<UserMoneyDetails>()
                .eq("user_id", staffUserId)
                .eq("title", "订单完成：" + orderNo)
                .last("LIMIT 1"));
        if (byOrderComplete != null) {
            return byOrderComplete;
        }
        UserMoneyDetails byTipOrderNo = userMoneyDetailsService.getOne(new QueryWrapper<UserMoneyDetails>()
                .eq("user_id", staffUserId)
                .eq("title", "打赏收益：" + orderNo)
                .last("LIMIT 1"));
        if (byTipOrderNo != null) {
            return byTipOrderNo;
        }
        // 兼容旧打赏流水：打赏收益·礼物名，content 含订单号
        return userMoneyDetailsService.getOne(new QueryWrapper<UserMoneyDetails>()
                .eq("user_id", staffUserId)
                .eq("classify", CLASSIFY_TIP_INCOME)
                .eq("type", 1)
                .and(w -> w.like("title", orderNo).or().like("content", orderNo))
                .last("LIMIT 1"));
    }

    private OrderVO createDesignatedOrder(Long userId, CreateOrderRequest request, HttpServletRequest httpRequest) {
        if (StringUtils.isBlank(request.getStaffId())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "指定店员不能为空");
        }
        StaffQueryRow staff = staffQueryDao.selectByStaffNo(request.getStaffId().trim());
        if (staff == null) {
            throw new SoulmateBizException(HttpStatus.SC_NOT_FOUND, "店员不存在");
        }

        BigDecimal amountYuan = resolveAmountYuan(request);
        if (amountYuan.compareTo(BigDecimal.ZERO) <= 0) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "订单金额必须大于 0");
        }

        String staffName = StringUtils.defaultIfBlank(
                request.getStaffDisplayName(),
                StringUtils.defaultIfBlank(request.getStaffName(), staff.getDisplayName()));
        String payType = normalizePayType(request.getPayType());
        int coinAmount = resolveCoinAmount(amountYuan, request.getAmount(), payType);

        SoulmateOrderEntity entity = buildServiceOrderEntity(userId, request, TYPE_DESIGNATED, "SD", staff.getStaffNo(), staffName, amountYuan, coinAmount, payType);
        if (isCashPay(payType)) {
            // 现金支付：先存草稿，支付成功后再落库
            entity.setStatus(STATUS_UNPAID);
            cashDraftStore.saveOrderDraft(entity);
            Map<String, Object> payInfo = handlePayment(userId, entity, payType, coinAmount, staffName, request.getClient(), httpRequest);
            return toOrderVo(entity, payInfo);
        }
        orderDao.insert(entity);
        Map<String, Object> payInfo = handlePayment(userId, entity, payType, coinAmount, staffName, request.getClient(), httpRequest);
        return toOrderVo(entity, payInfo);
    }

    private OrderVO createBlindboxOrder(Long userId, CreateOrderRequest request, HttpServletRequest httpRequest) {
        BigDecimal amountYuan = resolveAmountYuan(request);
        if (amountYuan.compareTo(BigDecimal.ZERO) <= 0) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "订单金额必须大于 0");
        }

        String payType = normalizePayType(request.getPayType());
        int coinAmount = resolveCoinAmount(amountYuan, request.getAmount(), payType);
        String staffName = StringUtils.defaultIfBlank(request.getStaffDisplayName(), "待匹配");

        SoulmateOrderEntity entity = buildServiceOrderEntity(userId, request, TYPE_BLINDBOX, "SM", "", staffName, amountYuan, coinAmount, payType);
        entity.setGender(StringUtils.defaultIfBlank(request.getGenderLabel(), StringUtils.defaultString(request.getGender())));
        entity.setLevel(StringUtils.defaultString(request.getLevel()));
        entity.setExcludeStaff(StringUtils.defaultString(request.getExcludeStaff()));
        if (isCashPay(payType)) {
            entity.setStatus(STATUS_UNPAID);
            cashDraftStore.saveOrderDraft(entity);
            Map<String, Object> payInfo = handlePayment(userId, entity, payType, coinAmount, "盲盒订单", request.getClient(), httpRequest);
            return toOrderVo(entity, payInfo);
        }
        orderDao.insert(entity);
        Map<String, Object> payInfo = handlePayment(userId, entity, payType, coinAmount, "盲盒订单", request.getClient(), httpRequest);
        if ("coin".equalsIgnoreCase(payType)) {
            try {
                shopOrderSettingsService.tryAutoAcceptBlindbox(entity);
            } catch (Exception e) {
                log.warn("盲盒自动接单失败 orderNo={}", entity.getOrderNo(), e);
            }
        }
        return toOrderVo(entity, payInfo);
    }

    private OrderVO createTipOrder(Long userId, CreateOrderRequest request, HttpServletRequest httpRequest) {
        if (StringUtils.isBlank(request.getStaffId())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "打赏目标店员不能为空");
        }

        StaffQueryRow staff = staffQueryDao.selectByStaffNo(request.getStaffId().trim());
        if (staff == null) {
            throw new SoulmateBizException(HttpStatus.SC_NOT_FOUND, "店员不存在");
        }

        String tipMode = StringUtils.defaultIfBlank(request.getTipType(), "amount");
        String giftId = StringUtils.defaultString(request.getGiftId());
        String giftName = StringUtils.defaultString(request.getGiftName());
        int coinAmount;

        if ("gift".equalsIgnoreCase(tipMode)) {
            Gift tipGift = requireTipGift(giftId);
            coinAmount = tipGift.getGiftMoney() != null ? tipGift.getGiftMoney().intValue() : 0;
            if (coinAmount <= 0) {
                throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "礼物价格无效");
            }
            giftId = String.valueOf(tipGift.getGiftId());
            giftName = tipGift.getGiftName();
        } else {
            tipMode = "amount";
            if (request.getAmount() == null || request.getAmount() <= 0) {
                throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "打赏金币数必须大于 0");
            }
            coinAmount = request.getAmount();
            if (!tipAmountService.isAllowedAmount(coinAmount)) {
                throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "请选择有效的打赏金额档位");
            }
            giftId = "";
            giftName = coinAmount + "金币";
        }

        String orderNo = generateOrderNo("TP");
        String staffName = StringUtils.defaultIfBlank(request.getStaffName(), staff.getDisplayName());
        String payType = normalizePayType(request.getPayType());

        SoulmateOrderEntity entity = new SoulmateOrderEntity();
        entity.setOrderNo(orderNo);
        entity.setOrderType(TYPE_TIP);
        entity.setUserId(userId);
        entity.setStaffNo(staff.getStaffNo());
        entity.setStaffName(staffName);
        entity.setTipMode(tipMode);
        entity.setGiftId(giftId);
        entity.setGiftName(giftName);
        entity.setCoinAmount(coinAmount);
        entity.setAmountYuan(BigDecimal.valueOf(coinAmount));
        entity.setPayType(payType);
        entity.setMessage(StringUtils.defaultString(request.getMessage()));
        entity.setAnonymous(Boolean.TRUE.equals(request.getAnonymous()) ? 1 : 0);
        entity.setEvaluated(0);
        entity.setCustomerName(resolveCustomerName(userId));
        Date now = new Date();
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);

        Map<String, Object> payInfo = null;
        if (isCashPay(payType)) {
            entity.setStatus(STATUS_UNPAID);
            cashDraftStore.saveOrderDraft(entity);
            payInfo = startOrderCashPay(userId, entity, request.getClient(), httpRequest);
            return toOrderVo(entity, payInfo);
        }

        entity.setStatus(STATUS_COMPLETED);
        orderDao.insert(entity);
        deductCoins(userId, entity.getOrderNo(), coinAmount, WalletBizType.TIP, "打赏·" + staffName, staff.getStaffNo(), staffName,
                giftName);

        boolean anonymous = Boolean.TRUE.equals(request.getAnonymous());
        creditStaffTipEarnings(staff.getUserId(), entity, giftName, anonymous);
        publishTipNotifies(userId, staff.getUserId(), entity, giftName, anonymous);
        try {
            userBrowseService.addVisitor(staff.getUserId(), userId);
        } catch (Exception ignored) {
            // 访客统计失败不影响打赏
        }

        return toOrderVo(entity, null);
    }

    private void creditStaffTipEarnings(Long staffUserId, SoulmateOrderEntity order, String giftName, boolean anonymous) {
        if (staffUserId == null || order == null || order.getCoinAmount() == null || order.getCoinAmount() <= 0) {
            return;
        }
        BigDecimal gross = BigDecimal.valueOf(order.getCoinAmount());
        SoulmateStaffProfileEntity staffProfile = staffProfileDao.selectOne(new QueryWrapper<SoulmateStaffProfileEntity>()
                .eq("user_id", staffUserId)
                .last("LIMIT 1"));
        String levelName = staffProfile != null ? staffProfile.getBadge() : null;
        BigDecimal shareRate = staffLevelService.resolveShareRate(levelName);
        BigDecimal staffEarn = staffLevelService.calcStaffEarn(gross, shareRate);
        if (staffEarn.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        userMoneyService.updateEarningsMoney(1, staffUserId, staffEarn.doubleValue());

        String customer = anonymous ? "匿名用户" : StringUtils.defaultIfBlank(order.getCustomerName(), "用户");
        String giftLabel = StringUtils.defaultIfBlank(giftName, order.getCoinAmount() + "金币");
        UserMoneyDetails detail = new UserMoneyDetails();
        detail.setUserId(staffUserId);
        detail.setTitle("打赏收益：" + order.getOrderNo());
        detail.setContent("收到用户：" + customer + "，送来的 " + giftLabel
                + "（" + StringUtils.defaultIfBlank(levelName, "默认") + "·" + stripTrailingZeros(shareRate) + "%）"
                + "，订单号：" + order.getOrderNo());
        detail.setType(1);
        detail.setClassify(CLASSIFY_TIP_INCOME);
        detail.setState(2);
        detail.setMoney(staffEarn);
        detail.setCreateTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        userMoneyDetailsService.save(detail);
    }

    private String stripTrailingZeros(BigDecimal value) {
        if (value == null) {
            return "0";
        }
        return value.stripTrailingZeros().toPlainString();
    }

    private void publishTipNotifies(Long senderUserId, Long staffUserId, SoulmateOrderEntity order,
                                    String giftName, boolean anonymous) {
        if (order == null || StringUtils.isBlank(order.getOrderNo())) {
            return;
        }
        String giftLabel = StringUtils.defaultIfBlank(giftName, order.getCoinAmount() + "金币");
        String customer = anonymous ? "匿名用户" : StringUtils.defaultIfBlank(order.getCustomerName(), "用户");
        String orderNo = order.getOrderNo();
        boolean amountTip = !"gift".equalsIgnoreCase(StringUtils.defaultString(order.getTipMode()));
        int coins = order.getCoinAmount() != null ? order.getCoinAmount() : 0;

        if (staffUserId != null) {
            String shopPreview = amountTip
                    ? ("用户\"" + customer + "\"打赏了您 " + coins + " 金币。")
                    : ("用户\"" + customer + "\"打赏了您一个\"" + giftLabel + "\"。");
            shopPreview = appendTipMessage(shopPreview, order.getMessage());
            notifyPublisher.publishTip(
                    staffUserId,
                    "user",
                    "TIP-" + orderNo,
                    "打赏提醒",
                    shopPreview,
                    "/pages/shop/earnings",
                    orderNo);
            try {
                UserEntity staffUser = userService.selectUserById(staffUserId);
                if (staffUser != null && StringUtils.isNotBlank(staffUser.getClientid())) {
                    userService.pushToSingle("打赏提醒", shopPreview, staffUser.getClientid());
                }
            } catch (Exception ignored) {
                // ignore push errors
            }
        }

        if (senderUserId != null) {
            String userPreview = amountTip
                    ? ("您已成功打赏 " + coins + " 金币，感谢您的支持")
                    : ("您已成功送出一个\"" + giftLabel + "\"，感谢您的支持");
            userPreview = appendTipMessage(userPreview, order.getMessage());
            notifyPublisher.publishTip(
                    senderUserId,
                    "user",
                    "TIP-U-" + orderNo,
                    "打赏提醒",
                    userPreview,
                    "/pages/wallet/transactions",
                    orderNo);
        }
    }

    private String appendTipMessage(String preview, String tipMessage) {
        String msg = StringUtils.trimToEmpty(tipMessage);
        if (StringUtils.isBlank(msg)) {
            return preview;
        }
        return preview + " 留言：" + msg;
    }

    private Gift requireTipGift(String giftId) {
        if (StringUtils.isBlank(giftId)) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "请选择打赏礼物");
        }
        Long giftPk;
        try {
            giftPk = Long.valueOf(giftId.trim());
        } catch (NumberFormatException e) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "礼物无效");
        }
        Gift gift = giftDao.selectById(giftPk);
        if (gift == null || gift.getStatus() == null || gift.getStatus() != 1) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "礼物不存在或已下架");
        }
        return gift;
    }

    private SoulmateOrderEntity buildServiceOrderEntity(Long userId, CreateOrderRequest request, String orderType,
                                                        String orderPrefix, String staffNo, String staffName,
                                                        BigDecimal amountYuan, int coinAmount, String payType) {
        SoulmateOrderEntity entity = new SoulmateOrderEntity();
        entity.setOrderNo(generateOrderNo(orderPrefix));
        entity.setOrderType(orderType);
        entity.setUserId(userId);
        entity.setStaffNo(StringUtils.defaultString(staffNo));
        entity.setStaffName(staffName);
        entity.setServiceKey(StringUtils.defaultIfBlank(request.getServiceKey(), StringUtils.defaultString(request.getService())));
        entity.setServiceLabel(StringUtils.defaultIfBlank(request.getServiceLabel(), StringUtils.defaultString(request.getService())));
        entity.setDuration(StringUtils.defaultString(request.getDuration()));
        entity.setContact(StringUtils.defaultIfBlank(request.getContact(), StringUtils.defaultString(request.getWechat())));
        entity.setCoinAmount(coinAmount);
        entity.setAmountYuan(amountYuan);
        entity.setPayType(payType);
        entity.setMessage(StringUtils.defaultIfBlank(request.getRemark(), StringUtils.defaultString(request.getMessage())));
        entity.setAnonymous(Boolean.TRUE.equals(request.getAnonymous()) ? 1 : 0);
        entity.setStatus(STATUS_PENDING);
        entity.setEvaluated(0);
        entity.setCustomerName(resolveCustomerName(userId));
        Date now = new Date();
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        return entity;
    }

    private Map<String, Object> handlePayment(Long userId, SoulmateOrderEntity entity, String payType, int coinAmount,
                                                String staffName, String client, HttpServletRequest httpRequest) {
        if ("coin".equalsIgnoreCase(payType)) {
            deductCoins(userId, entity.getOrderNo(), coinAmount, WalletBizType.CONSUME, "下单·" + staffName,
                    entity.getStaffNo(), staffName, entity.getServiceLabel());
            return null;
        }
        if (!isCashPay(payType)) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "不支持的支付方式");
        }
        return startOrderCashPay(userId, entity, client, httpRequest);
    }

    private Map<String, Object> startOrderCashPay(Long userId, SoulmateOrderEntity entity, String client,
                                                  HttpServletRequest httpRequest) {
        BigDecimal payMoney = entity.getAmountYuan();
        if (payMoney == null || payMoney.compareTo(BigDecimal.ZERO) <= 0) {
            if (entity.getCoinAmount() != null && entity.getCoinAmount() > 0) {
                payMoney = BigDecimal.valueOf(entity.getCoinAmount());
            }
        }
        return cashPayService.startCashPay(userId, entity.getPayType(), client, payMoney,
                SoulmateCashPayService.BIZ_ORDER, entity.getOrderNo(), httpRequest);
    }

    private boolean isCashPay(String payType) {
        return "wechat".equalsIgnoreCase(payType) || "alipay".equalsIgnoreCase(payType);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onCashPaySuccess(String orderNo) {
        SoulmateOrderEntity entity = findByOrderKey(orderNo);
        if (entity == null) {
            entity = materializeOrderDraft(orderNo);
        }
        if (entity == null) {
            log.warn("现金支付履约：订单不存在 orderNo={}", orderNo);
            return;
        }
        if (!STATUS_UNPAID.equals(entity.getStatus())) {
            cashDraftStore.deleteOrderDraft(orderNo);
            return;
        }
        Date now = new Date();
        if (TYPE_TIP.equals(entity.getOrderType())) {
            entity.setStatus(STATUS_COMPLETED);
            entity.setUpdatedAt(now);
            orderDao.updateById(entity);
            cashDraftStore.deleteOrderDraft(orderNo);
            StaffQueryRow staff = StringUtils.isNotBlank(entity.getStaffNo())
                    ? staffQueryDao.selectByStaffNo(entity.getStaffNo()) : null;
            Long staffUserId = staff != null ? staff.getUserId() : null;
            boolean anonymous = entity.getAnonymous() != null && entity.getAnonymous() == 1;
            creditStaffTipEarnings(staffUserId, entity, entity.getGiftName(), anonymous);
            publishTipNotifies(entity.getUserId(), staffUserId, entity, entity.getGiftName(), anonymous);
            if (staffUserId != null) {
                try {
                    userBrowseService.addVisitor(staffUserId, entity.getUserId());
                } catch (Exception ignored) {
                }
            }
            return;
        }
        // 表白礼物：来自表白墙，无需店员接单，支付成功即完成
        if (TYPE_CONFESSION_GIFT.equals(entity.getOrderType())) {
            entity.setStatus(STATUS_COMPLETED);
            entity.setUpdatedAt(now);
            orderDao.updateById(entity);
            cashDraftStore.deleteOrderDraft(orderNo);
            return;
        }
        // designated / blindbox
        entity.setStatus(STATUS_PENDING);
        entity.setUpdatedAt(now);
        orderDao.updateById(entity);
        cashDraftStore.deleteOrderDraft(orderNo);
        if (TYPE_BLINDBOX.equals(entity.getOrderType())) {
            try {
                shopOrderSettingsService.tryAutoAcceptBlindbox(entity);
            } catch (Exception e) {
                log.warn("支付后盲盒自动接单失败 orderNo={}", entity.getOrderNo(), e);
            }
        }
    }

    /** 支付成功：把 Redis 草稿落成正式订单（仍为 unpaid，由调用方推进状态） */
    private SoulmateOrderEntity materializeOrderDraft(String orderNo) {
        SoulmateOrderEntity draft = cashDraftStore.loadOrderDraft(orderNo);
        if (draft == null) {
            return null;
        }
        SoulmateOrderEntity existed = findByOrderKey(orderNo);
        if (existed != null) {
            cashDraftStore.deleteOrderDraft(orderNo);
            return existed;
        }
        draft.setId(null);
        if (draft.getCreatedAt() == null) {
            draft.setCreatedAt(new Date());
        }
        draft.setUpdatedAt(new Date());
        if (StringUtils.isBlank(draft.getStatus())) {
            draft.setStatus(STATUS_UNPAID);
        }
        orderDao.insert(draft);
        return draft;
    }

    private void deductCoins(Long userId, String orderNo, int coinAmount, String bizType, String title,
                             String staffId, String staffName, String sub) {
        WalletDeductParam deduct = new WalletDeductParam();
        deduct.setAmount(BigDecimal.valueOf(coinAmount));
        deduct.setBizType(bizType);
        deduct.setBizId(orderNo);
        deduct.setTitle(title);
        deduct.setLink("order");
        deduct.setOrderId(orderNo);
        deduct.setStaffId(staffId);
        deduct.setStaffName(staffName);
        deduct.setSub(sub);
        walletService.deduct(userId, deduct);
    }

    private QueryWrapper<SoulmateOrderEntity> buildShopOrderQuery(String staffNo, String status) {
        QueryWrapper<SoulmateOrderEntity> wrapper = new QueryWrapper<>();
        wrapper.and(w -> w.eq("staff_no", staffNo)
                .or(sub -> sub.eq("order_type", TYPE_BLINDBOX)
                        .eq("status", STATUS_PENDING)
                        .and(inner -> inner.isNull("staff_no").or().eq("staff_no", ""))));
        wrapper.in("order_type", TYPE_DESIGNATED, TYPE_BLINDBOX);
        wrapper.ne("status", STATUS_UNPAID);
        if (StringUtils.isNotBlank(status)) {
            wrapper.eq("status", status.trim());
        }
        wrapper.orderByDesc("created_at");
        return wrapper;
    }

    private SoulmateStaffProfileEntity requireStaffProfile(Long staffUserId) {
        SoulmateStaffProfileEntity profile = staffProfileDao.selectOne(new QueryWrapper<SoulmateStaffProfileEntity>()
                .eq("user_id", staffUserId)
                .eq("status", STAFF_STATUS_ACTIVE)
                .last("LIMIT 1"));
        if (profile == null) {
            throw new SoulmateBizException(HttpStatus.SC_FORBIDDEN, "当前账号无店员接单权限");
        }
        return profile;
    }

    private SoulmateOrderEntity requireUserOrder(Long userId, String orderId) {
        SoulmateOrderEntity entity = findByOrderKey(orderId);
        if (entity == null || !userId.equals(entity.getUserId())) {
            throw new SoulmateBizException(HttpStatus.SC_NOT_FOUND, "订单不存在");
        }
        return entity;
    }

    private SoulmateOrderEntity requireShopAccessibleOrder(String staffNo, String orderId) {
        SoulmateOrderEntity entity = findByOrderKey(orderId);
        if (entity == null) {
            throw new SoulmateBizException(HttpStatus.SC_NOT_FOUND, "订单不存在");
        }
        boolean assigned = StringUtils.isNotBlank(entity.getStaffNo()) && staffNo.equals(entity.getStaffNo());
        boolean blindboxPool = TYPE_BLINDBOX.equals(entity.getOrderType())
                && STATUS_PENDING.equals(entity.getStatus())
                && StringUtils.isBlank(entity.getStaffNo());
        if (!assigned && !blindboxPool) {
            throw new SoulmateBizException(HttpStatus.SC_FORBIDDEN, "无权查看该订单");
        }
        return entity;
    }

    private SoulmateOrderEntity findByOrderKey(String orderId) {
        if (StringUtils.isBlank(orderId)) {
            return null;
        }
        return orderDao.selectOne(new QueryWrapper<SoulmateOrderEntity>()
                .eq("order_no", orderId.trim())
                .last("LIMIT 1"));
    }

    private String resolveCustomerName(Long userId) {
        UserEntity user = userService.selectUserById(userId);
        if (user == null || StringUtils.isBlank(user.getUserName())) {
            return "用户" + userId;
        }
        return user.getUserName();
    }

    private BigDecimal resolveAmountYuan(CreateOrderRequest request) {
        if (request.getTotal() != null && request.getTotal().compareTo(BigDecimal.ZERO) > 0) {
            return request.getTotal().setScale(2, RoundingMode.HALF_UP);
        }
        if (request.getAmount() != null && request.getAmount() > 0) {
            return BigDecimal.valueOf(request.getAmount()).setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.ZERO;
    }

    private int resolveCoinAmount(BigDecimal amountYuan, Integer amount, String payType) {
        if ("coin".equalsIgnoreCase(payType) && amount != null && amount > 0) {
            return amount;
        }
        return amountYuan.setScale(0, RoundingMode.UP).intValue();
    }

    private String normalizePayType(String payType) {
        return StringUtils.defaultIfBlank(payType, "coin").trim().toLowerCase();
    }

    private String generateOrderNo(String prefix) {
        String time = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        int seq = ORDER_SEQ.incrementAndGet() % 10000;
        return prefix + time + String.format("%04d", seq);
    }

    private OrderVO toOrderVo(SoulmateOrderEntity entity) {
        return toOrderVo(entity, null);
    }

    private OrderVO toOrderVo(SoulmateOrderEntity entity, Map<String, Object> payInfo) {
        OrderVO vo = new OrderVO();
        vo.setOrderId(entity.getOrderNo());
        vo.setOrderNo(entity.getOrderNo());
        vo.setOrderType(entity.getOrderType());
        vo.setStatus(entity.getStatus());
        vo.setStatusText(statusText(entity.getStatus()));
        vo.setCoinAmount(entity.getCoinAmount());
        vo.setAmount(entity.getAmountYuan());
        vo.setStaffId(entity.getStaffNo());
        vo.setStaffName(entity.getStaffName());
        vo.setStaffDisplayName(entity.getStaffName());
        vo.setPayType(entity.getPayType());
        vo.setPayInfo(payInfo != null ? payInfo : new HashMap<String, Object>());
        return vo;
    }

    private OrderListItemVO toListItemVo(SoulmateOrderEntity entity, Set<String> reviewedOrderNos) {
        OrderListItemVO vo = new OrderListItemVO();
        vo.setId(entity.getOrderNo());
        vo.setOrderNo(entity.getOrderNo());
        vo.setType(entity.getOrderType());
        vo.setStaff(entity.getStaffName());
        vo.setStaffId(entity.getStaffNo());
        SoulmateStaffProfileEntity staff = findStaffProfile(entity.getStaffNo());
        if (staff != null) {
            vo.setStaffAvatar(staff.getAvatar());
            if (StringUtils.isNotBlank(staff.getDisplayName())) {
                vo.setStaff(staff.getDisplayName());
            }
        }
        vo.setService(StringUtils.defaultIfBlank(entity.getServiceLabel(), entity.getServiceKey()));
        vo.setDuration(entity.getDuration());
        vo.setServiceLabel(buildServiceLabel(entity));
        vo.setStatus(entity.getStatus());
        vo.setStatusText(statusText(entity.getStatus()));
        vo.setEvaluated(resolveEvaluated(entity, reviewedOrderNos));
        vo.setPrice(formatAmount(entity.getAmountYuan()));
        if (STATUS_COMPLETED.equals(entity.getStatus()) && entity.getCompletedAt() != null) {
            vo.setCompleteTime(formatDateTime(entity.getCompletedAt()));
        }
        return vo;
    }

    private OrderDetailVO toDetailVo(SoulmateOrderEntity entity, boolean evaluated) {
        OrderDetailVO vo = new OrderDetailVO();
        vo.setId(entity.getOrderNo());
        vo.setOrderNo(entity.getOrderNo());
        vo.setType(entity.getOrderType());
        vo.setStatus(entity.getStatus());
        vo.setStatusText(statusText(entity.getStatus()));
        vo.setEvaluated(evaluated);
        vo.setTitle(buildServiceLabel(entity) + " - " + statusText(entity.getStatus()));
        vo.setStaffId(entity.getStaffNo());
        vo.setStaffName(entity.getStaffName());
        vo.setStaffDisplayName(entity.getStaffName());
        SoulmateStaffProfileEntity staff = findStaffProfile(entity.getStaffNo());
        if (staff != null) {
            vo.setStaffAvatar(staff.getAvatar());
            vo.setStaffBadge(StringUtils.defaultIfBlank(staff.getBadge(), "金牌店员"));
            vo.setStaffSkills(joinStaffTags(staff.getTags()));
            vo.setStaffOnline(staff.getOnlineStatus() != null && staff.getOnlineStatus() == 1);
            if (StringUtils.isNotBlank(staff.getDisplayName())) {
                vo.setStaffName(staff.getDisplayName());
                vo.setStaffDisplayName(staff.getDisplayName());
            }
        } else {
            vo.setStaffBadge("金牌店员");
            vo.setStaffSkills("");
            vo.setStaffOnline(false);
        }
        vo.setServiceType(StringUtils.defaultIfBlank(entity.getServiceLabel(), entity.getServiceKey()));
        vo.setDuration(entity.getDuration());
        vo.setOrderTime(formatDateTime(entity.getCreatedAt()));
        vo.setAmount(formatAmount(entity.getAmountYuan()));
        vo.setPayType(entity.getPayType());
        vo.setRemark(entity.getMessage());
        vo.setNotice(buildNotice(entity.getStatus(), evaluated));
        return vo;
    }

    private ShopOrderVO toShopVo(SoulmateOrderEntity entity) {
        ShopOrderVO vo = new ShopOrderVO();
        vo.setId(entity.getOrderNo());
        vo.setOrderNo(entity.getOrderNo());
        vo.setStatus(entity.getStatus());
        vo.setStatusText(statusText(entity.getStatus()));
        vo.setCustomerName(StringUtils.defaultIfBlank(entity.getCustomerName(), "用户"));
        vo.setCustomerAvatar(resolveUserAvatar(entity.getUserId()));
        vo.setListTime(formatShortTime(entity.getCreatedAt()));
        vo.setOrderTimeShort(formatShortTime(entity.getCreatedAt()));
        vo.setOrderTimeFull(formatDateTime(entity.getCreatedAt()));
        vo.setServiceType(StringUtils.defaultIfBlank(entity.getServiceLabel(), entity.getServiceKey()));
        vo.setDuration(entity.getDuration());
        vo.setAmount(formatAmount(entity.getAmountYuan()));
        vo.setTagType(entity.getOrderType());
        vo.setTagLabel(tagLabel(entity.getOrderType()));
        vo.setRemark(entity.getMessage());
        vo.setTimelineHint(timelineHint(entity));
        if (entity.getAcceptedAt() != null) {
            vo.setAcceptedTime(formatDateTime(entity.getAcceptedAt()));
        }
        if (entity.getCompletedAt() != null) {
            vo.setCompletedTime(formatDateTime(entity.getCompletedAt()));
        }
        return vo;
    }

    private SoulmateStaffProfileEntity findStaffProfile(String staffNo) {
        if (StringUtils.isBlank(staffNo)) {
            return null;
        }
        return staffProfileDao.selectOne(new QueryWrapper<SoulmateStaffProfileEntity>()
                .eq("staff_no", staffNo.trim())
                .last("LIMIT 1"));
    }

    private String resolveUserAvatar(Long userId) {
        if (userId == null) {
            return null;
        }
        UserEntity user = userService.selectUserById(userId);
        return user != null ? user.getAvatar() : null;
    }

    private String joinStaffTags(String tagsJson) {
        List<String> tags = StaffFilterUtil.parseStringList(tagsJson);
        if (tags == null || tags.isEmpty()) {
            return "";
        }
        return String.join("、", tags);
    }

    private AdminOrderVO toAdminVo(SoulmateOrderEntity entity) {
        AdminOrderVO vo = new AdminOrderVO();
        vo.setOrderNo(entity.getOrderNo());
        vo.setOrderType(entity.getOrderType());
        vo.setOrderTypeText(tagLabel(entity.getOrderType()));
        vo.setStatus(entity.getStatus());
        vo.setStatusText(statusText(entity.getStatus()));
        vo.setUserId(entity.getUserId());
        vo.setCustomerName(entity.getCustomerName());
        vo.setStaffId(entity.getStaffNo());
        vo.setStaffName(entity.getStaffName());
        vo.setServiceType(StringUtils.defaultIfBlank(entity.getServiceLabel(), entity.getServiceKey()));
        vo.setDuration(entity.getDuration());
        vo.setAmount(formatAmount(entity.getAmountYuan()));
        vo.setPayType(entity.getPayType());
        vo.setOrderTime(formatDateTime(entity.getCreatedAt()));
        vo.setGiftName(entity.getGiftName());
        vo.setTipMode(entity.getTipMode());
        if (TYPE_TIP.equals(entity.getOrderType())) {
            vo.setOrderTypeText(tipModeLabel(entity.getTipMode()));
        }
        vo.setMessage(entity.getMessage());
        return vo;
    }

    private String tipModeLabel(String tipMode) {
        if ("gift".equalsIgnoreCase(StringUtils.defaultString(tipMode))) {
            return "打赏礼物";
        }
        return "打赏金额";
    }

    private String buildServiceLabel(SoulmateOrderEntity entity) {
        String service = StringUtils.defaultIfBlank(entity.getServiceLabel(), entity.getServiceKey());
        if (StringUtils.isBlank(entity.getDuration())) {
            return service;
        }
        return service + " | " + entity.getDuration();
    }

    private String statusText(String status) {
        if (status == null) {
            return "";
        }
        switch (status) {
            case STATUS_UNPAID:
                return "待支付";
            case STATUS_PENDING:
                return "待接单";
            case STATUS_IN_PROGRESS:
                return "进行中";
            case STATUS_COMPLETED:
                return "已完成";
            case STATUS_REFUNDED:
                return "已退款";
            case STATUS_CANCELLED:
                return "已取消";
            case STATUS_AFTER_SALES:
                return "售后中";
            case STATUS_REJECTED:
                return "已拒单";
            default:
                return status;
        }
    }

    private String tagLabel(String orderType) {
        if (TYPE_BLINDBOX.equals(orderType)) {
            return "盲盒匹配";
        }
        if (TYPE_DESIGNATED.equals(orderType)) {
            return "指定服务";
        }
        if (TYPE_TIP.equals(orderType)) {
            return "打赏";
        }
        if (TYPE_CONFESSION_GIFT.equals(orderType)) {
            return "表白礼物";
        }
        return orderType;
    }

    private String timelineHint(SoulmateOrderEntity entity) {
        if (STATUS_PENDING.equals(entity.getStatus())) {
            return "请尽快处理";
        }
        if (STATUS_IN_PROGRESS.equals(entity.getStatus())) {
            return "服务进行中";
        }
        if (STATUS_COMPLETED.equals(entity.getStatus())) {
            return "订单已完成";
        }
        if (STATUS_REFUNDED.equals(entity.getStatus())) {
            return "已退款";
        }
        if (STATUS_AFTER_SALES.equals(entity.getStatus())) {
            return "售后处理中";
        }
        if (STATUS_REJECTED.equals(entity.getStatus())) {
            return "已拒单";
        }
        if (STATUS_CANCELLED.equals(entity.getStatus())) {
            return "用户已取消";
        }
        return "";
    }

    private String buildNotice(String status, boolean evaluated) {
        if (STATUS_COMPLETED.equals(status)) {
            return evaluated
                    ? "服务已完成，感谢您的评价。"
                    : "服务已完成，欢迎为本次体验留下评价。";
        }
        if (STATUS_REFUNDED.equals(status)) {
            return "订单已退款，金币已退回钱包。";
        }
        if (STATUS_CANCELLED.equals(status)) {
            return "订单已取消，如需服务可再次下单。";
        }
        if (STATUS_IN_PROGRESS.equals(status)) {
            return "服务进行中，完成后可确认完成并评价。";
        }
        return "如果店员在15分钟内未接单，系统将为您自动退款至钱包。";
    }

    /**
     * 已完成订单是否已评价：优先订单标记，再查评价表并回写标记。
     */
    private boolean resolveEvaluated(SoulmateOrderEntity entity) {
        return resolveEvaluated(entity, null);
    }

    private boolean resolveEvaluated(SoulmateOrderEntity entity, Set<String> reviewedOrderNos) {
        if (entity == null) {
            return false;
        }
        if (entity.getEvaluated() != null && entity.getEvaluated() == 1) {
            return true;
        }
        if (!STATUS_COMPLETED.equals(entity.getStatus()) || StringUtils.isBlank(entity.getOrderNo())) {
            return false;
        }
        boolean reviewed;
        if (reviewedOrderNos != null) {
            reviewed = reviewedOrderNos.contains(entity.getOrderNo());
        } else {
            reviewed = commentDao.selectCount(new QueryWrapper<TakingCommnt>()
                    .eq("order_no", entity.getOrderNo())) > 0;
        }
        if (reviewed) {
            SoulmateOrderEntity update = new SoulmateOrderEntity();
            update.setId(entity.getId());
            update.setEvaluated(1);
            update.setUpdatedAt(new Date());
            orderDao.updateById(update);
            entity.setEvaluated(1);
            return true;
        }
        return false;
    }

    private Set<String> loadReviewedOrderNos(List<SoulmateOrderEntity> entities) {
        Set<String> result = new HashSet<>();
        if (entities == null || entities.isEmpty()) {
            return result;
        }
        List<String> orderNos = new ArrayList<>();
        for (SoulmateOrderEntity entity : entities) {
            if (entity == null || StringUtils.isBlank(entity.getOrderNo())) {
                continue;
            }
            if (entity.getEvaluated() != null && entity.getEvaluated() == 1) {
                result.add(entity.getOrderNo());
                continue;
            }
            if (STATUS_COMPLETED.equals(entity.getStatus())) {
                orderNos.add(entity.getOrderNo());
            }
        }
        if (orderNos.isEmpty()) {
            return result;
        }
        List<TakingCommnt> comments = commentDao.selectList(new QueryWrapper<TakingCommnt>()
                .in("order_no", orderNos)
                .select("order_no"));
        if (comments != null) {
            for (TakingCommnt comment : comments) {
                if (comment != null && StringUtils.isNotBlank(comment.getOrderNo())) {
                    result.add(comment.getOrderNo());
                }
            }
        }
        return result;
    }

    private String formatAmount(BigDecimal amount) {
        if (amount == null) {
            return "0.00";
        }
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private String formatDateTime(Date date) {
        if (date == null) {
            return "";
        }
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(date);
    }

    private String formatShortTime(Date date) {
        if (date == null) {
            return "";
        }
        return new SimpleDateFormat("yyyy-MM-dd HH:mm").format(date);
    }
}
