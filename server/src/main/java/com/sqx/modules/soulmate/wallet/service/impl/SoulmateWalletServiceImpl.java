package com.sqx.modules.soulmate.wallet.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.common.utils.DateUtils;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.dao.UserMoneyDao;
import com.sqx.modules.app.entity.UserMoney;
import com.sqx.modules.app.entity.UserMoneyDetails;
import com.sqx.modules.app.service.UserMoneyDetailsService;
import com.sqx.modules.app.service.UserMoneyService;
import com.sqx.modules.orders.dao.PayOrderDao;
import com.sqx.modules.orders.entity.PayOrder;
import com.sqx.modules.orders.service.PayOrderService;
import com.sqx.modules.pay.entity.PayClassify;
import com.sqx.modules.pay.service.PayClassifyService;
import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.pay.SoulmatePayChannelService;
import com.sqx.modules.soulmate.wallet.constant.WalletBizType;
import com.sqx.modules.soulmate.wallet.dao.SoulmateWalletDeductLogDao;
import com.sqx.modules.soulmate.wallet.dto.WalletDeductParam;
import com.sqx.modules.soulmate.wallet.dto.WalletRechargeRequest;
import com.sqx.modules.soulmate.wallet.dto.WalletRefundParam;
import com.sqx.modules.soulmate.wallet.entity.SoulmateWalletDeductLogEntity;
import com.sqx.modules.soulmate.wallet.exception.SoulmateWalletException;
import com.sqx.modules.soulmate.wallet.service.SoulmateWalletService;
import com.sqx.modules.soulmate.wallet.util.WalletTransactionMapper;
import com.sqx.modules.soulmate.wallet.vo.RechargeOptionVO;
import com.sqx.modules.soulmate.wallet.vo.WalletRechargeVO;
import com.sqx.modules.soulmate.wallet.vo.WalletTransactionVO;
import com.sqx.modules.soulmate.wallet.vo.WalletVO;
import com.sqx.modules.utils.AliPayOrderUtil;
import org.apache.commons.lang.StringUtils;
import org.apache.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SoulmateWalletServiceImpl implements SoulmateWalletService {

    @Autowired
    private UserMoneyService userMoneyService;
    @Autowired
    private UserMoneyDetailsService userMoneyDetailsService;
    @Autowired
    private PayClassifyService payClassifyService;
    @Autowired
    private PayOrderService payOrderService;
    @Autowired
    private PayOrderDao payOrderDao;
    @Autowired
    private UserMoneyDao userMoneyDao;
    @Autowired
    private SoulmateWalletDeductLogDao deductLogDao;
    @Autowired
    private SoulmatePayChannelService payChannelService;

    @Override
    public WalletVO getWallet(Long userId) {
        WalletVO vo = new WalletVO();
        UserMoney userMoney = userMoneyService.selectUserMoneyByUserId(userId);
        int balance = 0;
        if (userMoney != null && userMoney.getMoney() != null) {
            balance = userMoney.getMoney().intValue();
        }
        vo.setCoinBalance(balance);
        vo.setRechargeOptions(listRechargeConfig());
        return vo;
    }

    @Override
    public PageVo<WalletTransactionVO> listTransactions(Long userId, int page, int limit, String direction) {
        Page<UserMoneyDetails> pages = new Page<>(page, limit);
        QueryWrapper<UserMoneyDetails> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        if ("income".equalsIgnoreCase(direction)) {
            wrapper.eq("type", 1);
        } else if ("expense".equalsIgnoreCase(direction)) {
            wrapper.eq("type", 2);
        }
        wrapper.orderByDesc("create_time");
        IPage<UserMoneyDetails> result = userMoneyDetailsService.page(pages, wrapper);

        PageVo<WalletTransactionVO> pageVo = new PageVo<>();
        pageVo.setPage(page);
        pageVo.setLimit(limit);
        pageVo.setTotal(result.getTotal());
        List<WalletTransactionVO> list = result.getRecords().stream()
                .map(WalletTransactionMapper::toVo)
                .collect(Collectors.toList());
        pageVo.setList(list);
        return pageVo;
    }

    @Override
    public WalletRechargeVO createRecharge(Long userId, WalletRechargeRequest request, HttpServletRequest httpRequest) {
        if (request == null || StringUtils.isBlank(request.getPayType())) {
            throw new SoulmateWalletException(HttpStatus.SC_BAD_REQUEST, "支付方式不能为空");
        }
        String payType = request.getPayType().trim().toLowerCase();
        if (!"wechat".equals(payType) && !"alipay".equals(payType)) {
            throw new SoulmateWalletException(HttpStatus.SC_BAD_REQUEST, "支付方式仅支持 wechat 或 alipay");
        }
        String client = payChannelService.normalizeClient(request.getClient(), payType);

        PayOrder order = createPayOrder(userId, request);
        WalletRechargeVO vo = new WalletRechargeVO();
        vo.setOrderId(order.getId());
        vo.setOrderNo(order.getOrdersNo());
        vo.setPayType(payType);
        vo.setClient(client);

        BigDecimal coinAmount = order.getMoney();
        if (order.getGiveMoney() != null) {
            coinAmount = coinAmount.add(order.getGiveMoney());
        }
        vo.setCoins(coinAmount.intValue());
        vo.setPrice(order.getPayMoney().doubleValue());

        try {
            Map<String, Object> payParams = payChannelService.invokePayChannel(
                    payType, client, order.getId(), httpRequest);
            if (payParams == null) {
                payParams = new HashMap<>();
            }
            vo.setPayParams(payParams);
        } catch (SoulmateWalletException e) {
            throw e;
        } catch (Exception e) {
            throw new SoulmateWalletException(HttpStatus.SC_INTERNAL_SERVER_ERROR, "拉起支付失败：" + e.getMessage());
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deduct(Long userId, WalletDeductParam param) {
        validateDeductParam(param);
        BigDecimal amount = param.getAmount().abs();

        SoulmateWalletDeductLogEntity existing = deductLogDao.selectOne(new QueryWrapper<SoulmateWalletDeductLogEntity>()
                .eq("user_id", userId)
                .eq("biz_type", param.getBizType())
                .eq("biz_id", param.getBizId()));
        if (existing != null) {
            return;
        }

        UserMoney userMoney = userMoneyService.selectUserMoneyByUserId(userId);
        if (userMoney == null || userMoney.getMoney() == null || userMoney.getMoney().compareTo(amount) < 0) {
            throw new SoulmateWalletException(HttpStatus.SC_BAD_REQUEST, "余额不足");
        }

        SoulmateWalletDeductLogEntity logEntity = new SoulmateWalletDeductLogEntity();
        logEntity.setUserId(userId);
        logEntity.setBizType(param.getBizType());
        logEntity.setBizId(param.getBizId());
        logEntity.setAmount(amount);
        logEntity.setCreatedAt(new Date());
        try {
            deductLogDao.insert(logEntity);
        } catch (DuplicateKeyException e) {
            return;
        }

        userMoneyDao.updateMayMoney(2, userId, amount.doubleValue());

        Map<String, String> meta = new HashMap<>();
        meta.put("link", param.getLink());
        meta.put("orderId", param.getOrderId());
        meta.put("staffId", param.getStaffId());
        meta.put("staffName", param.getStaffName());
        meta.put("sub", param.getSub());
        meta.put("bizType", param.getBizType());
        meta.put("bizId", param.getBizId());

        UserMoneyDetails detail = new UserMoneyDetails();
        detail.setUserId(userId);
        detail.setTitle(param.getTitle());
        detail.setContent(WalletTransactionMapper.buildContentMeta(meta));
        detail.setType(2);
        detail.setClassify(WalletBizType.classifyOf(param.getBizType()));
        detail.setState(2);
        detail.setMoney(amount);
        detail.setCreateTime(DateUtils.format(new Date()));
        userMoneyDetailsService.save(detail);

        logEntity.setDetailId(detail.getId());
        deductLogDao.updateById(logEntity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refund(Long userId, WalletRefundParam param) {
        if (param == null || param.getAmount() == null || param.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new SoulmateWalletException(HttpStatus.SC_BAD_REQUEST, "退款金额必须大于 0");
        }
        if (StringUtils.isBlank(param.getBizType()) || StringUtils.isBlank(param.getBizId())) {
            throw new SoulmateWalletException(HttpStatus.SC_BAD_REQUEST, "退款幂等键不能为空");
        }

        BigDecimal amount = param.getAmount().abs();
        SoulmateWalletDeductLogEntity existing = deductLogDao.selectOne(new QueryWrapper<SoulmateWalletDeductLogEntity>()
                .eq("user_id", userId)
                .eq("biz_type", param.getBizType())
                .eq("biz_id", param.getBizId()));
        if (existing != null) {
            return;
        }

        SoulmateWalletDeductLogEntity logEntity = new SoulmateWalletDeductLogEntity();
        logEntity.setUserId(userId);
        logEntity.setBizType(param.getBizType());
        logEntity.setBizId(param.getBizId());
        logEntity.setAmount(amount);
        logEntity.setCreatedAt(new Date());
        try {
            deductLogDao.insert(logEntity);
        } catch (DuplicateKeyException e) {
            return;
        }

        userMoneyDao.updateMayMoney(1, userId, amount.doubleValue());

        Map<String, String> meta = new HashMap<>();
        meta.put("orderId", param.getOrderId());
        meta.put("bizType", param.getBizType());
        meta.put("bizId", param.getBizId());

        UserMoneyDetails detail = new UserMoneyDetails();
        detail.setUserId(userId);
        detail.setTitle(param.getTitle());
        detail.setContent(WalletTransactionMapper.buildContentMeta(meta));
        detail.setType(1);
        detail.setClassify(WalletBizType.classifyOf(param.getBizType()));
        detail.setState(2);
        detail.setMoney(amount);
        detail.setCreateTime(DateUtils.format(new Date()));
        userMoneyDetailsService.save(detail);

        logEntity.setDetailId(detail.getId());
        deductLogDao.updateById(logEntity);
    }

    @Override
    public List<RechargeOptionVO> listRechargeConfig() {
        List<PayClassify> list = payClassifyService.list(new QueryWrapper<PayClassify>().orderByAsc("sort"));
        if (list == null || list.isEmpty()) {
            return defaultRechargeOptions();
        }
        List<RechargeOptionVO> options = new ArrayList<>();
        for (PayClassify item : list) {
            options.add(toRechargeOption(item));
        }
        return options;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveRechargeConfig(RechargeOptionVO config) {
        if (config == null || config.getCoins() <= 0 || config.getPrice() <= 0) {
            throw new SoulmateWalletException(HttpStatus.SC_BAD_REQUEST, "金币数与售价必须大于 0");
        }
        PayClassify entity = new PayClassify();
        entity.setPayClassifyId(config.getPayClassifyId());
        entity.setMoney(BigDecimal.valueOf(config.getCoins()));
        entity.setPrice(BigDecimal.valueOf(config.getPrice()));
        entity.setGiveMoney(BigDecimal.valueOf(Math.max(config.getGiveCoins(), 0)));
        entity.setSort(config.getSort() != null ? config.getSort() : 0);
        if (config.getPayClassifyId() != null) {
            payClassifyService.updateById(entity);
        } else {
            entity.setCreateTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
            payClassifyService.save(entity);
        }
    }

    private PayOrder createPayOrder(Long userId, WalletRechargeRequest request) {
        if (request.getPayClassifyId() != null) {
            Result legacy = payOrderService.insertOrder(userId, null, request.getPayClassifyId());
            if (legacy == null || !Integer.valueOf(0).equals(legacy.get("code"))) {
                String msg = legacy != null && legacy.get("msg") != null ? String.valueOf(legacy.get("msg")) : "创建充值订单失败";
                throw new SoulmateWalletException(HttpStatus.SC_BAD_REQUEST, msg);
            }
            PayOrder order = (PayOrder) legacy.get("data");
            if (order == null || order.getId() == null) {
                throw new SoulmateWalletException(HttpStatus.SC_INTERNAL_SERVER_ERROR, "创建充值订单失败");
            }
            return payOrderDao.selectById(order.getId());
        }

        Integer coins = request.getCoins();
        Double price = request.getPrice();
        if (coins == null || coins <= 0 || price == null || price <= 0) {
            throw new SoulmateWalletException(HttpStatus.SC_BAD_REQUEST, "请选择充值档位或输入有效充值金额");
        }

        PayOrder order = new PayOrder();
        order.setOrdersNo(AliPayOrderUtil.createOrderId());
        order.setPayMoney(BigDecimal.valueOf(price));
        order.setMoney(BigDecimal.valueOf(coins));
        order.setGiveMoney(BigDecimal.ZERO);
        order.setState(0);
        order.setUserId(userId);
        order.setCreateTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        payOrderDao.insert(order);
        return order;
    }

    private void validateDeductParam(WalletDeductParam param) {
        if (param == null || param.getAmount() == null || param.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new SoulmateWalletException(HttpStatus.SC_BAD_REQUEST, "扣款金额无效");
        }
        if (StringUtils.isBlank(param.getBizType()) || StringUtils.isBlank(param.getBizId())) {
            throw new SoulmateWalletException(HttpStatus.SC_BAD_REQUEST, "业务幂等键不能为空");
        }
        if (StringUtils.isBlank(param.getTitle())) {
            param.setTitle("消费");
        }
    }

    private RechargeOptionVO toRechargeOption(PayClassify item) {
        RechargeOptionVO vo = new RechargeOptionVO();
        vo.setPayClassifyId(item.getPayClassifyId());
        vo.setCoins(item.getMoney() != null ? item.getMoney().intValue() : 0);
        vo.setPrice(item.getPrice() != null ? item.getPrice().doubleValue() : 0);
        vo.setGiveCoins(item.getGiveMoney() != null ? item.getGiveMoney().intValue() : 0);
        vo.setSort(item.getSort());
        return vo;
    }

    private List<RechargeOptionVO> defaultRechargeOptions() {
        int[][] presets = {{10, 10}, {20, 20}, {100, 100}, {200, 200}, {500, 500}, {1000, 1000}};
        List<RechargeOptionVO> list = new ArrayList<>();
        int sort = 0;
        for (int[] preset : presets) {
            RechargeOptionVO vo = new RechargeOptionVO();
            vo.setCoins(preset[0]);
            vo.setPrice(preset[1]);
            vo.setGiveCoins(0);
            vo.setSort(sort++);
            list.add(vo);
        }
        return list;
    }
}
