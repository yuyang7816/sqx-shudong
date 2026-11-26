package com.sqx.modules.soulmate.confession.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.entity.UserMoneyDetails;
import com.sqx.modules.app.service.UserMoneyDetailsService;
import com.sqx.modules.app.service.UserMoneyService;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.gift.dao.GiftDao;
import com.sqx.modules.gift.entity.Gift;
import com.sqx.modules.soulmate.auth.dao.SoulmateStaffProfileDao;
import com.sqx.modules.soulmate.auth.entity.SoulmateStaffProfileEntity;
import com.sqx.modules.soulmate.common.exception.SoulmateBizException;
import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.confession.dao.SoulmateConfessionDao;
import com.sqx.modules.soulmate.confession.dto.ConfessionAuditRequest;
import com.sqx.modules.soulmate.confession.dto.CreateConfessionRequest;
import com.sqx.modules.soulmate.confession.entity.SoulmateConfessionEntity;
import com.sqx.modules.soulmate.confession.service.SoulmateConfessionService;
import com.sqx.modules.soulmate.confession.vo.ConfessionAdminVO;
import com.sqx.modules.soulmate.confession.vo.ConfessionCardVO;
import com.sqx.modules.soulmate.confession.vo.ConfessionCreateResultVO;
import com.sqx.modules.soulmate.message.service.SoulmateNotifyPublisher;
import com.sqx.modules.soulmate.order.dao.SoulmateOrderDao;
import com.sqx.modules.soulmate.order.entity.SoulmateOrderEntity;
import com.sqx.modules.soulmate.pay.SoulmateCashDraftStore;
import com.sqx.modules.soulmate.pay.SoulmateCashPayService;
import com.sqx.modules.soulmate.stafflevel.service.SoulmateStaffLevelService;
import com.sqx.modules.soulmate.wallet.constant.WalletBizType;
import com.sqx.modules.soulmate.wallet.dto.WalletDeductParam;
import com.sqx.modules.soulmate.wallet.dto.WalletRefundParam;
import com.sqx.modules.soulmate.wallet.service.SoulmateWalletService;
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
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class SoulmateConfessionServiceImpl implements SoulmateConfessionService {

    private static final String STATUS_PENDING = "pending";
    private static final String STATUS_APPROVED = "approved";
    private static final String STATUS_REJECTED = "rejected";
    private static final String STATUS_REFUNDED = "refunded";
    private static final String STAFF_STATUS_ACTIVE = "active";
    private static final String ORDER_TYPE_CONFESSION_GIFT = "confessionGift";
    private static final String ORDER_STATUS_REFUNDED = "refunded";
    /** 与打赏收益同 classify，进入店员收益明细 */
    private static final int CLASSIFY_TIP_INCOME = 10;

    private static final AtomicInteger CONFESSION_SEQ = new AtomicInteger(0);

    @Autowired
    private SoulmateConfessionDao confessionDao;
    @Autowired
    private SoulmateStaffProfileDao staffProfileDao;
    @Autowired
    private GiftDao giftDao;
    @Autowired
    private SoulmateWalletService walletService;
    @Autowired
    private SoulmateOrderDao orderDao;
    @Autowired
    private UserService userService;
    @Autowired
    private UserMoneyService userMoneyService;
    @Autowired
    private UserMoneyDetailsService userMoneyDetailsService;
    @Autowired
    private SoulmateStaffLevelService staffLevelService;
    @Autowired
    private SoulmateNotifyPublisher notifyPublisher;
    @Autowired
    private SoulmateCashPayService cashPayService;
    @Autowired
    private SoulmateCashDraftStore cashDraftStore;

    @Override
    public PageVo<ConfessionCardVO> listApprovedConfessions(int page, int limit, String toStaffNo, String giftName) {
        // 表白发布即上墙，仅展示已发布（approved）记录
        QueryWrapper<SoulmateConfessionEntity> wrapper = new QueryWrapper<SoulmateConfessionEntity>()
                .eq("status", STATUS_APPROVED)
                .orderByDesc("created_at");
        if (StringUtils.isNotBlank(toStaffNo)) {
            wrapper.eq("to_staff_no", toStaffNo.trim());
        }
        if (StringUtils.isNotBlank(giftName)) {
            wrapper.like("gift_name", giftName.trim());
        }
        return pageCards(wrapper, page, limit);
    }

    @Override
    public PageVo<ConfessionCardVO> listMine(Long userId, int page, int limit) {
        if (userId == null) {
            return emptyPage(page, limit);
        }
        QueryWrapper<SoulmateConfessionEntity> wrapper = new QueryWrapper<SoulmateConfessionEntity>()
                .eq("from_user_id", userId)
                .eq("status", STATUS_APPROVED)
                .orderByDesc("created_at");
        return pageCards(wrapper, page, limit);
    }

    @Override
    public PageVo<ConfessionCardVO> listReceived(String staffNo, int page, int limit) {
        if (StringUtils.isBlank(staffNo)) {
            return emptyPage(page, limit);
        }
        QueryWrapper<SoulmateConfessionEntity> wrapper = new QueryWrapper<SoulmateConfessionEntity>()
                .eq("to_staff_no", staffNo.trim())
                .eq("status", STATUS_APPROVED)
                .orderByDesc("created_at");
        return pageCards(wrapper, page, limit);
    }

    private PageVo<ConfessionCardVO> emptyPage(int page, int limit) {
        PageVo<ConfessionCardVO> vo = new PageVo<>();
        vo.setPage(Math.max(page, 1));
        vo.setLimit(Math.min(Math.max(limit, 1), 50));
        vo.setTotal(0);
        vo.setList(new ArrayList<>());
        return vo;
    }

    private PageVo<ConfessionCardVO> pageCards(QueryWrapper<SoulmateConfessionEntity> wrapper, int page, int limit) {
        int safePage = Math.max(page, 1);
        int safeLimit = Math.min(Math.max(limit, 1), 50);
        IPage<SoulmateConfessionEntity> pageResult =
                confessionDao.selectPage(new Page<>(safePage, safeLimit), wrapper);
        List<ConfessionCardVO> list = new ArrayList<>();
        for (SoulmateConfessionEntity entity : pageResult.getRecords()) {
            list.add(toCardVo(entity));
        }
        PageVo<ConfessionCardVO> vo = new PageVo<>();
        vo.setPage(safePage);
        vo.setLimit(safeLimit);
        vo.setTotal(pageResult.getTotal());
        vo.setList(list);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ConfessionCreateResultVO createConfession(Long userId, CreateConfessionRequest request,
                                                       HttpServletRequest httpRequest) {
        validateCreateRequest(request);

        SoulmateStaffProfileEntity staff = requireStaff(request.getTargetStaffId().trim());
        Gift gift = requireConfessionGift(request.getGiftId().trim());

        String payType = StringUtils.defaultIfBlank(request.getPayType(), "coin").trim().toLowerCase();
        boolean anonymous = Boolean.TRUE.equals(request.getAnonymous());
        int coins = gift.getGiftMoney() != null ? gift.getGiftMoney().intValue() : 0;
        BigDecimal amountYuan = gift.getGiftMoney() != null
                ? gift.getGiftMoney().setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        String confessionNo = generateConfessionNo();
        String fromDisplayName = resolveFromDisplayName(userId, anonymous);
        String staffName = StringUtils.defaultIfBlank(staff.getDisplayName(), staff.getStaffNo());

        SoulmateConfessionEntity entity = new SoulmateConfessionEntity();
        entity.setConfessionNo(confessionNo);
        entity.setFromUserId(userId);
        entity.setFromUserName(fromDisplayName);
        entity.setToStaffNo(staff.getStaffNo());
        entity.setToStaffName(staffName);
        entity.setContent(request.getContent().trim());
        entity.setGiftId(String.valueOf(gift.getGiftId()));
        entity.setGiftName(gift.getGiftName());
        entity.setGiftCat(StringUtils.defaultString(gift.getGiftCat()));
        entity.setPayType(payType);
        entity.setAmount(amountYuan);
        entity.setCoins(coins);
        entity.setAnonymous(anonymous ? 1 : 0);
        Date now = new Date();
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);

        ConfessionCreateResultVO result = new ConfessionCreateResultVO();
        result.setConfessionNo(confessionNo);
        result.setPayType(payType);

        if ("coin".equals(payType)) {
            if (coins <= 0) {
                throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "礼物金币价格无效");
            }
            // 表白墙无需审核：支付成功即上墙
            entity.setStatus(STATUS_APPROVED);
            entity.setStatusText("对方已收到");
            deductCoins(userId, confessionNo, coins, staffName, gift.getGiftName());
            creditStaffConfessionEarnings(staff, entity, gift.getGiftName(), anonymous);
            confessionDao.insert(entity);
            publishConfessionNotifies(userId, staff.getUserId(), entity, gift.getGiftName(), anonymous);
            result.setStatus(STATUS_APPROVED);
            result.setStatusText("对方已收到");
            result.setOrderNo(entity.getOrderNo());
            return result;
        }

        if (!"wechat".equals(payType) && !"alipay".equals(payType)) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "不支持的支付方式");
        }
        if (amountYuan.compareTo(BigDecimal.ZERO) <= 0) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "礼物价格无效");
        }

        entity.setStatus(STATUS_PENDING);
        entity.setStatusText("待支付");
        // 现金支付：表白与关联订单均先存草稿，支付成功后再落库
        String orderNo = prepareConfessionGiftOrderDraft(userId, staff, gift, coins, amountYuan, payType, anonymous,
                request.getContent().trim());
        entity.setOrderNo(orderNo);
        cashDraftStore.saveConfessionDraft(entity);

        Map<String, Object> payParams = cashPayService.startCashPay(
                userId, payType, request.getClient(), amountYuan,
                SoulmateCashPayService.BIZ_CONFESSION, confessionNo, httpRequest);
        result.setStatus(STATUS_PENDING);
        result.setStatusText("待支付");
        result.setOrderNo(orderNo);
        if (payParams != null && payParams.get("client") != null) {
            result.setClient(String.valueOf(payParams.get("client")));
        } else {
            result.setClient(request.getClient());
        }
        result.setPayParams(payParams);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onCashPaySuccess(String confessionNo) {
        SoulmateConfessionEntity entity = confessionDao.selectOne(new QueryWrapper<SoulmateConfessionEntity>()
                .eq("confession_no", confessionNo)
                .last("LIMIT 1"));
        if (entity == null) {
            entity = cashDraftStore.loadConfessionDraft(confessionNo);
            if (entity != null) {
                entity.setId(null);
                if (entity.getCreatedAt() == null) {
                    entity.setCreatedAt(new Date());
                }
                entity.setUpdatedAt(new Date());
                confessionDao.insert(entity);
            }
        }
        if (entity == null) {
            return;
        }
        if (STATUS_APPROVED.equals(entity.getStatus())) {
            cashDraftStore.deleteConfessionDraft(confessionNo);
            cashDraftStore.deleteOrderDraft(entity.getOrderNo());
            return;
        }
        SoulmateStaffProfileEntity staff = staffProfileDao.selectOne(new QueryWrapper<SoulmateStaffProfileEntity>()
                .eq("staff_no", entity.getToStaffNo())
                .last("LIMIT 1"));
        boolean anonymous = entity.getAnonymous() != null && entity.getAnonymous() == 1;
        entity.setStatus(STATUS_APPROVED);
        entity.setStatusText("对方已收到");
        entity.setUpdatedAt(new Date());
        confessionDao.updateById(entity);
        cashDraftStore.deleteConfessionDraft(confessionNo);

        if (StringUtils.isNotBlank(entity.getOrderNo())) {
            SoulmateOrderEntity order = orderDao.selectOne(new QueryWrapper<SoulmateOrderEntity>()
                    .eq("order_no", entity.getOrderNo())
                    .last("LIMIT 1"));
            if (order == null) {
                SoulmateOrderEntity draft = cashDraftStore.loadOrderDraft(entity.getOrderNo());
                if (draft != null) {
                    draft.setId(null);
                    draft.setStatus("completed");
                    if (StringUtils.isBlank(draft.getCustomerName()) && entity.getFromUserId() != null) {
                        draft.setCustomerName(resolveFromDisplayName(entity.getFromUserId(), false));
                    }
                    draft.setUpdatedAt(new Date());
                    if (draft.getCreatedAt() == null) {
                        draft.setCreatedAt(new Date());
                    }
                    orderDao.insert(draft);
                    order = draft;
                }
            }
            if (order != null && !"completed".equals(order.getStatus()) && !"refunded".equals(order.getStatus())) {
                order.setStatus("completed");
                if (StringUtils.isBlank(order.getCustomerName()) && entity.getFromUserId() != null) {
                    order.setCustomerName(resolveFromDisplayName(entity.getFromUserId(), false));
                }
                order.setUpdatedAt(new Date());
                orderDao.updateById(order);
            }
            cashDraftStore.deleteOrderDraft(entity.getOrderNo());
        }

        if (staff != null) {
            creditStaffConfessionEarnings(staff, entity, entity.getGiftName(), anonymous);
            publishConfessionNotifies(entity.getFromUserId(), staff.getUserId(), entity, entity.getGiftName(), anonymous);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void abandonCashConfession(Long userId, String confessionNo) {
        if (userId == null || StringUtils.isBlank(confessionNo)) {
            return;
        }
        SoulmateConfessionEntity draft = cashDraftStore.loadConfessionDraft(confessionNo);
        if (draft != null && userId.equals(draft.getFromUserId())) {
            cashDraftStore.deleteOrderDraft(draft.getOrderNo());
            cashDraftStore.deleteConfessionDraft(confessionNo);
            return;
        }
        SoulmateConfessionEntity entity = confessionDao.selectOne(new QueryWrapper<SoulmateConfessionEntity>()
                .eq("confession_no", confessionNo.trim())
                .eq("from_user_id", userId)
                .last("LIMIT 1"));
        if (entity == null) {
            return;
        }
        if (!STATUS_PENDING.equals(entity.getStatus())) {
            return;
        }
        if (StringUtils.isNotBlank(entity.getOrderNo())) {
            SoulmateOrderEntity order = orderDao.selectOne(new QueryWrapper<SoulmateOrderEntity>()
                    .eq("order_no", entity.getOrderNo())
                    .last("LIMIT 1"));
            if (order != null && "unpaid".equals(order.getStatus())) {
                orderDao.deleteById(order.getId());
            }
            cashDraftStore.deleteOrderDraft(entity.getOrderNo());
        }
        confessionDao.deleteById(entity.getId());
        cashDraftStore.deleteConfessionDraft(confessionNo);
    }

    @Override
    public PageVo<ConfessionAdminVO> listAdminConfessions(int page, int limit, String confessionNo,
                                                          String toStaffNo, String fromName, String status) {
        QueryWrapper<SoulmateConfessionEntity> wrapper = new QueryWrapper<SoulmateConfessionEntity>()
                .orderByDesc("created_at");
        if (StringUtils.isNotBlank(confessionNo)) {
            wrapper.eq("confession_no", confessionNo.trim());
        }
        if (StringUtils.isNotBlank(toStaffNo)) {
            wrapper.eq("to_staff_no", toStaffNo.trim());
        }
        if (StringUtils.isNotBlank(fromName)) {
            String kw = fromName.trim();
            List<Long> matchedUserIds = findUserIdsByNameLike(kw);
            wrapper.and(w -> {
                w.like("from_user_name", kw);
                if (matchedUserIds != null && !matchedUserIds.isEmpty()) {
                    w.or().in("from_user_id", matchedUserIds);
                }
            });
        }
        if (StringUtils.isNotBlank(status)) {
            wrapper.eq("status", status.trim().toLowerCase());
        }

        IPage<SoulmateConfessionEntity> pageResult = confessionDao.selectPage(new Page<>(page, limit), wrapper);
        List<ConfessionAdminVO> list = new ArrayList<>();
        for (SoulmateConfessionEntity entity : pageResult.getRecords()) {
            list.add(toAdminVo(entity));
        }

        PageVo<ConfessionAdminVO> vo = new PageVo<>();
        vo.setPage(page);
        vo.setLimit(limit);
        vo.setTotal(pageResult.getTotal());
        vo.setList(list);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ConfessionAdminVO auditConfession(String confessionNo, ConfessionAuditRequest request) {
        throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "表白墙已关闭审核，发布后直接上墙");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ConfessionAdminVO refundConfession(String confessionNo) {
        if (StringUtils.isBlank(confessionNo)) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "表白编号不能为空");
        }
        SoulmateConfessionEntity entity = confessionDao.selectOne(new QueryWrapper<SoulmateConfessionEntity>()
                .eq("confession_no", confessionNo.trim())
                .last("LIMIT 1"));
        if (entity == null) {
            throw new SoulmateBizException(HttpStatus.SC_NOT_FOUND, "表白不存在");
        }
        if (STATUS_REFUNDED.equals(entity.getStatus())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "该表白已退款");
        }
        if (STATUS_REJECTED.equals(entity.getStatus())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "已驳回表白不可退款");
        }
        if (STATUS_PENDING.equals(entity.getStatus())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "待支付表白请取消支付，不可退款");
        }
        if (!STATUS_APPROVED.equals(entity.getStatus())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "当前状态不可退款");
        }

        refundLinkedGiftOrder(entity);
        refundUserCoins(entity);
        clawbackStaffConfessionEarnings(entity);

        Date now = new Date();
        entity.setStatus(STATUS_REFUNDED);
        entity.setStatusText("已退款");
        entity.setUpdatedAt(now);
        entity.setAuditTime(now);
        entity.setAuditRemark("管理端退款");
        confessionDao.updateById(entity);

        if (entity.getFromUserId() != null) {
            notifyPublisher.publishSystem(
                    entity.getFromUserId(),
                    "user",
                    "CF-RF-U-" + entity.getConfessionNo(),
                    "表白退款",
                    "表白 " + entity.getConfessionNo() + " 已退款至钱包。",
                    "/pages/confession/mine",
                    entity.getConfessionNo());
        }
        return toAdminVo(entity);
    }

    /** 同步退关联 confessionGift 订单（现金单仅改状态；金币单退回钱包） */
    private void refundLinkedGiftOrder(SoulmateConfessionEntity confession) {
        if (confession == null || StringUtils.isBlank(confession.getOrderNo())) {
            return;
        }
        SoulmateOrderEntity order = orderDao.selectOne(new QueryWrapper<SoulmateOrderEntity>()
                .eq("order_no", confession.getOrderNo().trim())
                .last("LIMIT 1"));
        if (order == null || ORDER_STATUS_REFUNDED.equals(order.getStatus())) {
            return;
        }
        Date now = new Date();
        order.setStatus(ORDER_STATUS_REFUNDED);
        order.setUpdatedAt(now);
        orderDao.updateById(order);

        if ("coin".equalsIgnoreCase(order.getPayType())
                && order.getCoinAmount() != null
                && order.getCoinAmount() > 0
                && order.getUserId() != null) {
            // 金币已通过表白编号退回时跳过，避免重复；此处仅处理仅有订单扣款的历史数据
            int exists = userMoneyDetailsService.count(new QueryWrapper<UserMoneyDetails>()
                    .eq("user_id", order.getUserId())
                    .and(w -> w.eq("title", "表白退款·" + confession.getConfessionNo())
                            .or()
                            .eq("title", "表白礼物退款·" + order.getOrderNo())));
            if (exists <= 0 && !"coin".equalsIgnoreCase(confession.getPayType())) {
                WalletRefundParam refund = new WalletRefundParam();
                refund.setAmount(BigDecimal.valueOf(order.getCoinAmount()));
                refund.setBizType(WalletBizType.REFUND);
                refund.setBizId(order.getOrderNo() + "-RF");
                refund.setTitle("表白礼物退款·" + order.getOrderNo());
                refund.setOrderId(order.getOrderNo());
                walletService.refund(order.getUserId(), refund);
            }
        }
    }

    private void refundUserCoins(SoulmateConfessionEntity entity) {
        if (entity == null || !"coin".equalsIgnoreCase(entity.getPayType())) {
            return;
        }
        if (entity.getCoins() == null || entity.getCoins() <= 0 || entity.getFromUserId() == null) {
            return;
        }
        int exists = userMoneyDetailsService.count(new QueryWrapper<UserMoneyDetails>()
                .eq("user_id", entity.getFromUserId())
                .eq("title", "表白退款·" + entity.getConfessionNo()));
        if (exists > 0) {
            return;
        }
        WalletRefundParam refund = new WalletRefundParam();
        refund.setAmount(BigDecimal.valueOf(entity.getCoins()));
        refund.setBizType(WalletBizType.REFUND);
        refund.setBizId(entity.getConfessionNo() + "-RF");
        refund.setTitle("表白退款·" + entity.getConfessionNo());
        walletService.refund(entity.getFromUserId(), refund);
    }

    private void clawbackStaffConfessionEarnings(SoulmateConfessionEntity entity) {
        if (entity == null || StringUtils.isBlank(entity.getToStaffNo())) {
            return;
        }
        SoulmateStaffProfileEntity staff = staffProfileDao.selectOne(new QueryWrapper<SoulmateStaffProfileEntity>()
                .eq("staff_no", entity.getToStaffNo().trim())
                .last("LIMIT 1"));
        if (staff == null || staff.getUserId() == null) {
            return;
        }
        Long staffUserId = staff.getUserId();
        String clawbackTitle = "表白退款扣回：" + entity.getConfessionNo();
        int clawbackExists = userMoneyDetailsService.count(new QueryWrapper<UserMoneyDetails>()
                .eq("user_id", staffUserId)
                .eq("title", clawbackTitle));
        if (clawbackExists > 0) {
            return;
        }

        UserMoneyDetails income = userMoneyDetailsService.getOne(new QueryWrapper<UserMoneyDetails>()
                .eq("user_id", staffUserId)
                .eq("title", "表白收益：" + entity.getConfessionNo())
                .last("LIMIT 1"));
        BigDecimal clawbackAmount = null;
        if (income != null && income.getMoney() != null && income.getMoney().compareTo(BigDecimal.ZERO) > 0) {
            clawbackAmount = income.getMoney();
        } else if (entity.getCoins() != null && entity.getCoins() > 0) {
            BigDecimal shareRate = staffLevelService.resolveShareRate(staff.getBadge());
            clawbackAmount = staffLevelService.calcStaffEarn(BigDecimal.valueOf(entity.getCoins()), shareRate);
        }
        if (clawbackAmount == null || clawbackAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        userMoneyService.updateEarningsMoney(2, staffUserId, clawbackAmount.doubleValue());
        UserMoneyDetails detail = new UserMoneyDetails();
        detail.setUserId(staffUserId);
        detail.setTitle(clawbackTitle);
        detail.setContent("表白退款，扣回此前到账收益：" + clawbackAmount);
        detail.setType(2);
        detail.setClassify(CLASSIFY_TIP_INCOME);
        detail.setState(2);
        detail.setMoney(clawbackAmount);
        detail.setCreateTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        userMoneyDetailsService.save(detail);
    }

    private void validateCreateRequest(CreateConfessionRequest request) {
        if (request == null) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "请求体不能为空");
        }
        if (StringUtils.isBlank(request.getTargetStaffId())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "目标店员不能为空");
        }
        if (StringUtils.isBlank(request.getGiftId())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "表白礼物不能为空");
        }
        if (StringUtils.isBlank(request.getContent())) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "表白文案不能为空");
        }
        if (request.getContent().trim().length() > 1000) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "表白文案不能超过 1000 字");
        }
    }

    private SoulmateStaffProfileEntity requireStaff(String staffNo) {
        SoulmateStaffProfileEntity staff = staffProfileDao.selectOne(new QueryWrapper<SoulmateStaffProfileEntity>()
                .eq("staff_no", staffNo)
                .eq("status", STAFF_STATUS_ACTIVE)
                .last("LIMIT 1"));
        if (staff == null) {
            throw new SoulmateBizException(HttpStatus.SC_NOT_FOUND, "目标店员不存在或已下线");
        }
        return staff;
    }

    private Gift requireConfessionGift(String giftId) {
        Long giftPk;
        try {
            giftPk = Long.valueOf(giftId);
        } catch (NumberFormatException e) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "礼物 ID 格式无效");
        }
        Gift gift = giftDao.selectById(giftPk);
        if (gift == null || gift.getStatus() == null || gift.getStatus() != 1) {
            throw new SoulmateBizException(HttpStatus.SC_NOT_FOUND, "礼物不存在或已下架");
        }
        return gift;
    }

    private String resolveFromDisplayName(Long userId, boolean anonymous) {
        if (anonymous) {
            return "匿名";
        }
        UserEntity user = userService.selectUserById(userId);
        if (user == null || StringUtils.isBlank(user.getUserName())) {
            return "用户" + userId;
        }
        return user.getUserName();
    }

    private void deductCoins(Long userId, String confessionNo, int coins, String staffName, String giftName) {
        WalletDeductParam deduct = new WalletDeductParam();
        deduct.setAmount(BigDecimal.valueOf(coins));
        deduct.setBizType(WalletBizType.CONFESSION);
        deduct.setBizId(confessionNo);
        deduct.setTitle("表白礼物·" + giftName);
        deduct.setLink("confession");
        deduct.setStaffName(staffName);
        deduct.setSub(staffName);
        walletService.deduct(userId, deduct);
    }

    /** 表白礼物按店员等级分成入可提现收益（与打赏一致） */
    private void creditStaffConfessionEarnings(SoulmateStaffProfileEntity staff, SoulmateConfessionEntity entity,
                                               String giftName, boolean anonymous) {
        if (staff == null || staff.getUserId() == null || entity == null
                || entity.getCoins() == null || entity.getCoins() <= 0) {
            return;
        }
        BigDecimal gross = BigDecimal.valueOf(entity.getCoins());
        String levelName = staff.getBadge();
        BigDecimal shareRate = staffLevelService.resolveShareRate(levelName);
        BigDecimal staffEarn = staffLevelService.calcStaffEarn(gross, shareRate);
        if (staffEarn.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        userMoneyService.updateEarningsMoney(1, staff.getUserId(), staffEarn.doubleValue());

        String customer = anonymous ? "匿名用户" : StringUtils.defaultIfBlank(entity.getFromUserName(), "用户");
        String giftLabel = StringUtils.defaultIfBlank(giftName, entity.getCoins() + "金币");
        UserMoneyDetails detail = new UserMoneyDetails();
        detail.setUserId(staff.getUserId());
        detail.setTitle("表白收益：" + entity.getConfessionNo());
        detail.setContent("收到用户：" + customer + "，表白礼物 " + giftLabel
                + "（" + StringUtils.defaultIfBlank(levelName, "默认") + "·" + stripTrailingZeros(shareRate) + "%）"
                + "，编号：" + entity.getConfessionNo());
        detail.setType(1);
        detail.setClassify(CLASSIFY_TIP_INCOME);
        detail.setState(2);
        detail.setMoney(staffEarn);
        detail.setCreateTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        userMoneyDetailsService.save(detail);
    }

    private void publishConfessionNotifies(Long senderUserId, Long staffUserId, SoulmateConfessionEntity entity,
                                           String giftName, boolean anonymous) {
        if (entity == null || StringUtils.isBlank(entity.getConfessionNo())) {
            return;
        }
        String giftLabel = StringUtils.defaultIfBlank(giftName, "礼物");
        String customer = anonymous ? "匿名用户" : StringUtils.defaultIfBlank(entity.getFromUserName(), "用户");
        String confessionNo = entity.getConfessionNo();
        String contentPreview = StringUtils.abbreviate(StringUtils.defaultString(entity.getContent()), 40);

        if (staffUserId != null) {
            String shopPreview = "用户\"" + customer + "\"向您表白并赠送了\"" + giftLabel + "\"";
            if (StringUtils.isNotBlank(contentPreview)) {
                shopPreview = shopPreview + "：" + contentPreview;
            }
            notifyPublisher.publishTip(
                    staffUserId,
                    "user",
                    "CF-" + confessionNo,
                    "表白提醒",
                    shopPreview,
                    "/pages/shop/confessions",
                    confessionNo);
            try {
                UserEntity staffUser = userService.selectUserById(staffUserId);
                if (staffUser != null && StringUtils.isNotBlank(staffUser.getClientid())) {
                    userService.pushToSingle("表白提醒", shopPreview, staffUser.getClientid());
                }
            } catch (Exception ignored) {
                // ignore push errors
            }
        }

        if (senderUserId != null) {
            notifyPublisher.publishTip(
                    senderUserId,
                    "user",
                    "CF-U-" + confessionNo,
                    "表白提醒",
                    "您已成功向「" + entity.getToStaffName() + "」表白并赠送\"" + giftLabel + "\"",
                    "/pages/confession/mine",
                    confessionNo);
        }
    }

    private String stripTrailingZeros(BigDecimal value) {
        if (value == null) {
            return "0";
        }
        return value.stripTrailingZeros().toPlainString();
    }

    private void refundIfCoinPaid(SoulmateConfessionEntity entity) {
        if (!"coin".equalsIgnoreCase(entity.getPayType())) {
            return;
        }
        if (entity.getCoins() == null || entity.getCoins() <= 0) {
            return;
        }
        WalletRefundParam refund = new WalletRefundParam();
        refund.setAmount(BigDecimal.valueOf(entity.getCoins()));
        refund.setBizType(WalletBizType.REFUND);
        refund.setBizId(entity.getConfessionNo());
        refund.setTitle("表白审核拒绝退款·" + entity.getConfessionNo());
        walletService.refund(entity.getFromUserId(), refund);
    }

    private String prepareConfessionGiftOrderDraft(Long userId, SoulmateStaffProfileEntity staff, Gift gift,
                                                   int coins, BigDecimal amountYuan, String payType,
                                                   boolean anonymous, String message) {
        String orderNo = generateOrderNo("CG");
        SoulmateOrderEntity order = new SoulmateOrderEntity();
        order.setOrderNo(orderNo);
        order.setOrderType(ORDER_TYPE_CONFESSION_GIFT);
        order.setUserId(userId);
        order.setStaffNo(staff.getStaffNo());
        order.setStaffName(StringUtils.defaultIfBlank(staff.getDisplayName(), staff.getStaffNo()));
        order.setGiftId(String.valueOf(gift.getGiftId()));
        order.setGiftName(gift.getGiftName());
        order.setCoinAmount(coins);
        order.setAmountYuan(amountYuan);
        order.setPayType(payType);
        order.setMessage(message);
        order.setAnonymous(anonymous ? 1 : 0);
        order.setCustomerName(resolveFromDisplayName(userId, false));
        order.setStatus("unpaid");
        Date now = new Date();
        order.setCreatedAt(now);
        order.setUpdatedAt(now);
        cashDraftStore.saveOrderDraft(order);
        return orderNo;
    }

    private String createConfessionGiftOrder(Long userId, SoulmateStaffProfileEntity staff, Gift gift,
                                             int coins, BigDecimal amountYuan, String payType,
                                             boolean anonymous, String message) {
        String orderNo = prepareConfessionGiftOrderDraft(userId, staff, gift, coins, amountYuan, payType, anonymous, message);
        SoulmateOrderEntity order = cashDraftStore.loadOrderDraft(orderNo);
        if (order != null) {
            order.setId(null);
            orderDao.insert(order);
            cashDraftStore.deleteOrderDraft(orderNo);
        }
        return orderNo;
    }

    private String generateConfessionNo() {
        String time = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        int seq = CONFESSION_SEQ.incrementAndGet() % 10000;
        return "CF" + time + String.format("%04d", seq);
    }

    private String generateOrderNo(String prefix) {
        String time = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        int seq = CONFESSION_SEQ.incrementAndGet() % 10000;
        return prefix + time + String.format("%04d", seq);
    }

    private ConfessionCardVO toCardVo(SoulmateConfessionEntity entity) {
        ConfessionCardVO vo = new ConfessionCardVO();
        vo.setId(entity.getConfessionNo());
        String fromName = entity.getFromUserName();
        String toName = entity.getToStaffName();
        String giftName = entity.getGiftName();
        boolean anonymous = entity.getAnonymous() != null && entity.getAnonymous() == 1;
        vo.setFrom(fromName);
        vo.setTo(toName);
        vo.setFromName(fromName);
        vo.setToName(toName);
        vo.setGift(giftName);
        vo.setGiftName(giftName);
        vo.setGiftCat(StringUtils.defaultString(entity.getGiftCat()));
        vo.setContent(entity.getContent());
        vo.setTime(formatDateTime(entity.getCreatedAt()));
        vo.setStatus(StringUtils.defaultIfBlank(entity.getStatusText(), "对方已收到"));
        vo.setPrice(formatPrice(entity.getAmount()));
        vo.setAnonymous(anonymous);
        vo.setFromAvatar(resolveFromAvatar(entity.getFromUserId(), anonymous));
        vo.setToAvatar(resolveStaffAvatar(entity.getToStaffNo()));
        vo.setGiftImage(resolveGiftImage(entity.getGiftId()));
        return vo;
    }

    private String resolveFromAvatar(Long userId, boolean anonymous) {
        if (anonymous || userId == null) {
            return "";
        }
        UserEntity user = userService.selectUserById(userId);
        return user != null ? StringUtils.defaultString(user.getAvatar()) : "";
    }

    private String resolveStaffAvatar(String staffNo) {
        if (StringUtils.isBlank(staffNo)) {
            return "";
        }
        SoulmateStaffProfileEntity staff = staffProfileDao.selectOne(new QueryWrapper<SoulmateStaffProfileEntity>()
                .eq("staff_no", staffNo.trim())
                .last("LIMIT 1"));
        return staff != null ? StringUtils.defaultString(staff.getAvatar()) : "";
    }

    private String resolveGiftImage(String giftId) {
        if (StringUtils.isBlank(giftId)) {
            return "";
        }
        try {
            Gift gift = giftDao.selectById(Long.valueOf(giftId.trim()));
            return gift != null ? StringUtils.defaultString(gift.getGiftImg()) : "";
        } catch (NumberFormatException e) {
            return "";
        }
    }

    private ConfessionAdminVO toAdminVo(SoulmateConfessionEntity entity) {
        ConfessionAdminVO vo = new ConfessionAdminVO();
        vo.setConfessionNo(entity.getConfessionNo());
        // 管理端始终展示真实发布人；匿名仅对用户端表白墙生效
        vo.setFromUserId(entity.getFromUserId());
        vo.setFromName(resolveFromDisplayName(entity.getFromUserId(), false));
        vo.setToStaffNo(entity.getToStaffNo());
        vo.setToName(entity.getToStaffName());
        vo.setGiftName(entity.getGiftName());
        vo.setGiftCat(StringUtils.defaultString(entity.getGiftCat()));
        vo.setPrice(formatPrice(entity.getAmount()));
        vo.setCoins(entity.getCoins());
        vo.setPayType(entity.getPayType());
        vo.setContent(entity.getContent());
        vo.setAnonymous(entity.getAnonymous() != null && entity.getAnonymous() == 1);
        vo.setStatus(entity.getStatus());
        vo.setStatusText(entity.getStatusText());
        vo.setAuditRemark(entity.getAuditRemark());
        vo.setTime(formatDateTime(entity.getCreatedAt()));
        vo.setAuditTime(entity.getAuditTime() != null ? formatDateTime(entity.getAuditTime()) : null);
        vo.setOrderNo(StringUtils.defaultString(entity.getOrderNo()));
        vo.setCanRefund(STATUS_APPROVED.equals(entity.getStatus()));
        return vo;
    }

    private List<Long> findUserIdsByNameLike(String keyword) {
        if (StringUtils.isBlank(keyword)) {
            return new ArrayList<>();
        }
        List<UserEntity> users = userService.list(new QueryWrapper<UserEntity>()
                .like("user_name", keyword.trim())
                .select("user_id")
                .last("LIMIT 200"));
        List<Long> ids = new ArrayList<>();
        if (users == null) {
            return ids;
        }
        for (UserEntity user : users) {
            if (user != null && user.getUserId() != null) {
                ids.add(user.getUserId());
            }
        }
        return ids;
    }

    private String formatDateTime(Date date) {
        if (date == null) {
            return "";
        }
        return new SimpleDateFormat("yyyy-MM-dd HH:mm").format(date);
    }

    private String formatPrice(BigDecimal amount) {
        if (amount == null) {
            return "0";
        }
        return amount.setScale(1, RoundingMode.HALF_UP).toPlainString();
    }
}
