package com.sqx.modules.pay.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.common.utils.PageUtils;
import com.sqx.common.utils.Query;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.entity.UserMoney;
import com.sqx.modules.app.entity.UserMoneyDetails;
import com.sqx.modules.app.service.UserMoneyDetailsService;
import com.sqx.modules.app.service.UserMoneyService;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.common.entity.CommonInfo;
import com.sqx.modules.common.service.CommonInfoService;
import com.sqx.modules.invite.dao.InviteMoneyDao;
import com.sqx.modules.invite.entity.Invite;
import com.sqx.modules.invite.entity.InviteMoney;
import com.sqx.modules.message.dao.MessageInfoDao;
import com.sqx.modules.message.entity.MessageInfo;
import com.sqx.modules.pay.dao.CashOutDao;
import com.sqx.modules.pay.entity.CashOut;
import com.sqx.modules.pay.service.CashOutService;
import com.sqx.modules.pay.util.WithdrawSettleUtil;
import com.sqx.modules.utils.excel.ExcelData;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import weixin.popular.api.MessageAPI;
import weixin.popular.bean.message.templatemessage.TemplateMessage;
import weixin.popular.bean.message.templatemessage.TemplateMessageItem;
import weixin.popular.bean.message.templatemessage.TemplateMessageResult;
import weixin.popular.support.TokenManager;

import javax.websocket.SendResult;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 提现申请记录
 */
@Service
public class CashOutServiceImpl extends ServiceImpl<CashOutDao, CashOut> implements CashOutService {

    /**
     * 提现申请记录
     */
    @Autowired
    private CashOutDao cashOutDao;
    /**
     * 通用配置
     */
    @Autowired
    private CommonInfoService commonInfoService;
    /**
     * app用户
     */
    @Autowired
    private UserService userService;
    @Autowired
    private MessageInfoDao messageInfoDao;
    @Autowired
    private UserMoneyService userMoneyService;
    @Autowired
    private UserMoneyDetailsService userMoneyDetailsService;
    @Autowired
    private InviteMoneyDao inviteMoneyDao;

    @Override
    public PageUtils selectCashOutList(Integer page, Integer limit, String zhifubaoName, String zhifubao, String userId,Integer classify,Integer state,Integer cashType,String startTime,String endTime) {
        IPage<CashOut> pages = baseMapper.selectPage(
                new Page<>(page,limit),
                new QueryWrapper<CashOut>()
                        .eq(StringUtils.isNotBlank(zhifubaoName), "zhifubao_name", zhifubaoName)
                        .eq(StringUtils.isNotBlank(zhifubao), "zhifubao", zhifubao)
                        .eq(StringUtils.isNotBlank(userId) && !"null".equals(userId), "user_id", userId)
                        .eq(classify!=null &&  classify==1, "classify", classify)
                        .eq(state!=null, "state", state)
                        .and(classify!=null &&  classify==2, wrapper -> wrapper.eq("classify", 2).or().eq("classify", 3))
                        .ge(StringUtils.isNotBlank(startTime),"create_at",startTime)
                        .lt(StringUtils.isNotBlank(endTime),"create_at",endTime)
                        .eq(cashType!=null,"cash_type",cashType)
                        .orderByDesc("id")
        );
        return new PageUtils(pages);
    }

    @Override
    public ExcelData excelPayDetails(String zhifubaoName, String zhifubao, String userId, Integer classify, Integer state, Integer cashType, String startTime, String endTime) {
        List<CashOut> pages = baseMapper.selectList(
                new QueryWrapper<CashOut>()
                        .eq(StringUtils.isNotBlank(zhifubaoName), "zhifubao_name", zhifubaoName)
                        .eq(StringUtils.isNotBlank(zhifubao), "zhifubao", zhifubao)
                        .eq(StringUtils.isNotBlank(userId) && !"null".equals(userId), "user_id", userId)
                        .eq(classify!=null &&  classify==1, "classify", classify)
                        .eq(state!=null, "state", state)
                        .and(classify!=null &&  classify==2, wrapper -> wrapper.eq("classify", 2).or().eq("classify", 3))
                        .ge(StringUtils.isNotBlank(startTime),"create_at",startTime)
                        .lt(StringUtils.isNotBlank(endTime),"create_at",endTime)
                        .eq(cashType!=null,"cash_type",cashType)
                        .orderByDesc("id")
        );
        ExcelData data = new ExcelData();
        data.setName("提现列表");
        List<String> titles = new ArrayList();
        titles.add("编号");titles.add("支付宝账号");titles.add("支付宝名称");
        titles.add("收款二维码");titles.add("提现方式");titles.add("钱包扣除");titles.add("手续费");titles.add("实际到账");titles.add("状态");
        titles.add("拒绝原因");titles.add("申请时间");titles.add("转账/拒绝时间");titles.add("转账订单号");
        data.setTitles(titles);
        List<List<Object>> rows = new ArrayList();
        for(CashOut cashOut:pages){
            List<Object> row = new ArrayList();
            row.add(cashOut.getId());
            row.add(cashOut.getZhifubao());row.add(cashOut.getZhifubaoName());
            row.add(cashOut.getWxImg());
            if(cashOut.getClassify()==1){
                row.add("支付宝");
            }else if(cashOut.getClassify()==2){
                row.add("微信小程序");
            }else{
                row.add("微信公众号");
            }

            row.add(cashOut.getRate());
            row.add(resolveWithdrawFee(cashOut));
            row.add(cashOut.getMoney());
            if(cashOut.getState()==-1){
                row.add("退款");
            }else if(cashOut.getState()==0){
                row.add("待转账");
            }else{
                row.add("成功");
            }
            row.add(cashOut.getRefund()==null?"":cashOut.getRefund());
            row.add(cashOut.getCreateAt());
            row.add(StringUtils.isEmpty(cashOut.getOutAt())?"":cashOut.getOutAt());
            row.add(cashOut.getOrderNumber());
            rows.add(row);
        }
        data.setRows(rows);
        return data;
    }


    @Override
    public CashOut selectById(Long id) {
        return cashOutDao.selectById(id);
    }

    @Override
    public int saveBody(CashOut cashOut) {
        return cashOutDao.insert(cashOut);
    }


    @Override
    public int update(CashOut cashOut) {
        int rows = cashOutDao.updateById(cashOut);
        if (cashOut != null && cashOut.getState() != null) {
            if (cashOut.getState() == 1) {
                // 已转账 → 流水已到账
                syncWithdrawMoneyDetail(cashOut, 2);
            } else if (cashOut.getState() == -1) {
                // 已拒绝 → 流水取消
                syncWithdrawMoneyDetail(cashOut, 3);
            }
        }
        return rows;
    }

    @Override
    public void syncWithdrawMoneyDetail(CashOut cashOut, Integer detailState) {
        if (cashOut == null || cashOut.getUserId() == null || detailState == null) {
            return;
        }
        QueryWrapper<UserMoneyDetails> wrapper = new QueryWrapper<UserMoneyDetails>()
                .eq("user_id", cashOut.getUserId())
                .eq("type", 2)
                .eq("classify", 10);
        if (StringUtils.isNotBlank(cashOut.getCreateAt())) {
            wrapper.eq("create_time", cashOut.getCreateAt());
        } else {
            wrapper.orderByDesc("id").last("LIMIT 1");
        }
        List<UserMoneyDetails> list = userMoneyDetailsService.list(wrapper);
        if ((list == null || list.isEmpty()) && StringUtils.isNotBlank(cashOut.getCreateAt())
                && cashOut.getCreateAt().length() >= 10) {
            // 时间偶发不一致时，按同日最近一条未完成提现流水兜底
            list = userMoneyDetailsService.list(new QueryWrapper<UserMoneyDetails>()
                    .eq("user_id", cashOut.getUserId())
                    .eq("type", 2)
                    .eq("classify", 10)
                    .ne("state", detailState)
                    .likeRight("create_time", cashOut.getCreateAt().substring(0, 10))
                    .orderByDesc("id")
                    .last("LIMIT 1"));
        }
        if (list == null || list.isEmpty()) {
            return;
        }
        for (UserMoneyDetails detail : list) {
            if (detail == null || detail.getId() == null) {
                continue;
            }
            if (detailState.equals(detail.getState())) {
                continue;
            }
            UserMoneyDetails patch = new UserMoneyDetails();
            patch.setId(detail.getId());
            patch.setState(detailState);
            userMoneyDetailsService.updateById(patch);
        }
    }

    @Override
    public void cashOutSuccess(UserEntity userByWxId, String date, String money, String payWay, String url) {
        if(userByWxId!=null){
            MessageInfo messageInfo = new MessageInfo();
            messageInfo.setState(String.valueOf(5));
            messageInfo.setContent("您好，您的提现转账成功，请注意查收！提现金额【" + money + "元】！感谢您的使用！如有疑问请联系客服");
            messageInfo.setTitle("提现成功通知");
            messageInfo.setUserName(userByWxId.getUserName());
            messageInfo.setUserId(String.valueOf(userByWxId.getUserId()));
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date now = new Date();
            messageInfo.setCreateAt(sdf.format(now));
            messageInfo.setIsSee("0");
            messageInfoDao.insert(messageInfo);
            if (userByWxId.getClientid() != null) {
                userService.pushToSingle("提现成功通知", "您好，您的提现转账成功，请注意查收！提现金额【" + money + "元】！感谢您的使用！如有疑问请联系客服", userByWxId.getClientid());
            }
            CommonInfo three = commonInfoService.findOne(39);
            String apkey = "";
            if (three != null) {
                apkey = three.getValue();
            }
            if(StringUtils.isNotBlank(userByWxId.getOpenId())){
                LinkedHashMap<String, TemplateMessageItem> data = new LinkedHashMap<>();
                data.put("first", new TemplateMessageItem("您好，您的提现转账成功，请注意查收", "#d71345"));
                data.put("keyword1", new TemplateMessageItem(money + " 元", "#d71345"));
                data.put("keyword2", new TemplateMessageItem(date, "#d71345"));
                data.put("remark", new TemplateMessageItem("感谢您的使用！如有疑问请联系客服", null));
                sendWxMessage(apkey, data, userByWxId.getOpenId(), url);
            }
        }

    }

    /**
     * 退款成功通知
     *
     * @param
     * @param date
     * @param money
     * @param url
     */
    @Override
    public void refundSuccess(UserEntity userByWxId, String date, String money, String url, String content) {
        MessageInfo messageInfo = new MessageInfo();
        messageInfo.setState(String.valueOf(5));
        messageInfo.setContent(content);
        messageInfo.setTitle("提现失败提醒");
        messageInfo.setUserName(userByWxId.getUserName());
        messageInfo.setUserId(String.valueOf(userByWxId.getUserId()));
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date now = new Date();
        messageInfo.setCreateAt(sdf.format(now));
        messageInfo.setIsSee("0");
        messageInfoDao.insert(messageInfo);
        if (userByWxId.getClientid() != null) {
            userService.pushToSingle("提现失败提醒", content, userByWxId.getClientid());
        }
        CommonInfo three = commonInfoService.findOne(77);
        String apkey = "";
        if (three != null) {
            apkey = three.getValue();
        }
        if(StringUtils.isNotBlank(userByWxId.getOpenId())){
            LinkedHashMap<String, TemplateMessageItem> data = new LinkedHashMap<>();
            data.put("first", new TemplateMessageItem("您好，您发起的提现失败了", "#d71345"));
            data.put("keyword1", new TemplateMessageItem(money + " 元", "#d71345"));
            data.put("keyword2", new TemplateMessageItem(date, "#d71345"));
            data.put("keyword3", new TemplateMessageItem(content, "#d71345"));
            data.put("remark", new TemplateMessageItem("请您按照失败原因修改相关信息后，重新提现！", null));
            sendWxMessage(apkey, data, userByWxId.getOpenId(), url);
        }

    }

    @Override
    public Double selectCashOutSum(Long userId, Date startTime, Date endTime) {
        return cashOutDao.selectCashOutSum(userId, startTime, endTime);
    }

    @Override
    public Double sumMoney(String time, Integer flag) {
        return cashOutDao.sumMoney(time, flag);
    }

    @Override
    public Integer countMoney(String time, Integer flag) {
        return cashOutDao.countMoney(time, flag);
    }

    @Override
    public Integer stayMoney(String time, Integer flag) {
        return cashOutDao.stayMoney(time, flag);
    }

    @Override
    public void updateMayMoney(int i, Long userId, Double money) {
        cashOutDao.updateMayMoney(i, userId, money);
    }


    @Override
    public List<CashOut> selectCashOutLimit3() {
        return cashOutDao.selectCashOutLimit3();
    }

    private void sendWxMessage(String templateId, LinkedHashMap<String, TemplateMessageItem> data, String openid, String url) {
        TemplateMessage templateMessage = new TemplateMessage();
        templateMessage.setTouser(openid);
        templateMessage.setTemplate_id(templateId);
        templateMessage.setData(data);
        templateMessage.setUrl(url);
        TemplateMessageResult templateMessageResult = MessageAPI.messageTemplateSend(getWxToken(), templateMessage);
        if (templateMessageResult.isSuccess()) {
            new SendResult();
        } else {
            new SendResult();
        }
    }

    private String getWxToken() {
        try {
            //微信appid
            CommonInfo one = commonInfoService.findOne(5);
            return TokenManager.getToken(one.getValue());
        } catch (Exception e) {
            throw new RuntimeException("GET_ACCESS_TOKEN_FAIL");
        }
    }


    @Override
    @Transactional
    public Result cashMoney(Long userId, Double money,Integer classify) {
        if(classify==null){
            classify=1;
        }
        if (money == null || money <= 0.00) {
            return Result.error("请不要输入小于0的数字,请输入正确的提现金额！");
        }
        //最低提现金额
        CommonInfo one = commonInfoService.findOne(112);
        if (one != null && money < Double.parseDouble(one.getValue())) {
            return Result.error("输入金额不满足最低提现金额，请重新输入！");
        }
        //最高提现金额
        CommonInfo one2 = commonInfoService.findOne(153);
        if (one2 != null && money > Double.parseDouble(one2.getValue())) {
            return Result.error(-100, "输入金额过大，不能大于" + one2.getValue() + "，请重新输入！");
        }
        UserEntity userEntity = userService.selectUserById(userId);
        if(classify==2 || classify==3){
            String value = commonInfoService.findOne(244).getValue();
            if("2".equals(value)){
                if(StringUtils.isEmpty(userEntity.getWxImg())){
                    return Result.error("请绑定微信提现收款码！");
                }
            }

        } else if (classify == 1) {
            if (StringUtils.isEmpty(userEntity.getZhiFuBao()) || StringUtils.isEmpty(userEntity.getZhiFuBaoName())) {
                return Result.error("请绑定支付宝姓名和手机号！");
            }
        }
        CommonInfo one3 = commonInfoService.findOne(154);
        CommonInfo one1 = commonInfoService.findOne(152);

        BigDecimal amountBd = BigDecimal.valueOf(money).setScale(2, RoundingMode.HALF_UP);
        BigDecimal feeRate = BigDecimal.ZERO;
        if (one1 != null && StringUtils.isNotBlank(one1.getValue())) {
            feeRate = new BigDecimal(one1.getValue().trim());
        }
        BigDecimal feeBd = WithdrawSettleUtil.calcFee(amountBd, feeRate);
        BigDecimal actualBd = WithdrawSettleUtil.calcActual(amountBd, feeBd);
        if (actualBd.compareTo(BigDecimal.ZERO) <= 0) {
            return Result.error("提现金额过低，扣除手续费后实际到账必须大于0");
        }

        UserMoney userMoney = userMoneyService.selectUserMoneyByUserId(userId);
        if (userMoney == null || userMoney.getEarningsMoney() == null
                || amountBd.compareTo(userMoney.getEarningsMoney()) > 0) {
            return Result.error("金额不足，请输入正确的金额！");
        }

        BigDecimal convertRate = BigDecimal.ONE;
        if (one3 != null && StringUtils.isNotBlank(one3.getValue())) {
            convertRate = new BigDecimal(one3.getValue().trim());
            if (convertRate.compareTo(BigDecimal.ZERO) <= 0) {
                convertRate = BigDecimal.ONE;
            }
        }
        BigDecimal applyYuan = amountBd.divide(convertRate, 2, RoundingMode.HALF_UP);
        BigDecimal feeYuan = feeBd.divide(convertRate, 2, RoundingMode.HALF_UP);
        BigDecimal actualYuan = actualBd.divide(convertRate, 2, RoundingMode.HALF_UP);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String nowText = sdf.format(new Date());
        userMoneyService.updateEarningsMoney(2, userId, amountBd.doubleValue());

        UserMoneyDetails userMoneyDetails = new UserMoneyDetails();
        userMoneyDetails.setUserId(userId);
        userMoneyDetails.setTitle("提现：" + applyYuan.toPlainString());
        userMoneyDetails.setType(2);
        userMoneyDetails.setClassify(10);
        userMoneyDetails.setState(1);
        userMoneyDetails.setMoney(amountBd);
        userMoneyDetails.setCreateTime(nowText);

        CashOut cashOut = new CashOut();
        cashOut.setState(0);
        cashOut.setClassify(classify);
        if (classify == 2 || classify == 3) {
            cashOut.setWxImg(userEntity.getWxImg());
            userMoneyDetails.setContent("微信提现：" + applyYuan.toPlainString()
                    + "，手续费：" + feeYuan.toPlainString()
                    + "，实际到账：" + actualYuan.toPlainString());
        } else {
            userMoneyDetails.setContent("支付宝提现：" + applyYuan.toPlainString()
                    + "，手续费：" + feeYuan.toPlainString()
                    + "，实际到账：" + actualYuan.toPlainString());
        }
        cashOut.setZhifubao(userEntity.getZhiFuBao());
        cashOut.setZhifubaoName(userEntity.getZhiFuBaoName());
        cashOut.setMoney(actualYuan.toPlainString());
        cashOut.setCreateAt(nowText);
        cashOut.setUserId(userEntity.getUserId());
        cashOut.setRate(amountBd.doubleValue());
        cashOut.setOrderNumber(String.valueOf(System.currentTimeMillis()));
        baseMapper.insert(cashOut);
        userMoneyDetailsService.save(userMoneyDetails);
        return Result.success("提现成功，将在三个工作日内到账，请耐心等待！");
    }

    private String resolveWithdrawFee(CashOut cashOut) {
        if (cashOut == null || cashOut.getRate() == null || StringUtils.isBlank(cashOut.getMoney())) {
            return "";
        }
        try {
            BigDecimal deduct = BigDecimal.valueOf(cashOut.getRate());
            BigDecimal actual = new BigDecimal(cashOut.getMoney().trim());
            if (deduct.compareTo(actual) < 0) {
                return "";
            }
            return deduct.subtract(actual).setScale(2, RoundingMode.HALF_UP).toPlainString();
        } catch (Exception e) {
            return "";
        }
    }

}
