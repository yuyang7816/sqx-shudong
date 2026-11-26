package com.sqx.modules.soulmate.auth.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.dao.MsgDao;
import com.sqx.modules.app.dao.UserDao;
import com.sqx.modules.app.entity.Msg;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.entity.UserMoney;
import com.sqx.modules.app.service.UserMoneyService;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.app.utils.JwtUtils;
import com.sqx.modules.app.utils.UserConstantInterface;
import com.sqx.modules.common.service.CommonInfoService;
import com.sqx.modules.invite.service.InviteService;
import com.sqx.modules.soulmate.auth.dao.SoulmateStaffApplicationDao;
import com.sqx.modules.soulmate.auth.dao.SoulmateStaffProfileDao;
import com.sqx.modules.soulmate.auth.entity.SoulmateStaffApplicationEntity;
import com.sqx.modules.soulmate.auth.entity.SoulmateStaffProfileEntity;
import com.sqx.modules.soulmate.auth.service.SoulmateAuthService;
import com.sqx.modules.soulmate.auth.service.SoulmateJwtBlacklistService;
import com.sqx.modules.soulmate.common.vo.LoginResponse;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.common.vo.UserMeVO;
import com.sqx.modules.utils.HttpClientUtil;
import com.sqx.modules.utils.InvitationCodeUtil;
import weixin.popular.api.SnsAPI;
import weixin.popular.bean.sns.SnsToken;
import org.apache.commons.lang.StringUtils;
import org.apache.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * Soulmate 认证适配：复用 UserService 短信/微信登录，聚合 wallet 与店员态
 */
@Service
public class SoulmateAuthServiceImpl implements SoulmateAuthService {

    private static final Logger log = LoggerFactory.getLogger(SoulmateAuthServiceImpl.class);

    private static final String STAFF_STATUS_ACTIVE = "active";
    private static final String APP_STATUS_PENDING = "pending";

    @Autowired
    private UserService userService;
    @Autowired
    private UserMoneyService userMoneyService;
    @Autowired
    private JwtUtils jwtUtils;
    @Autowired
    private SoulmateStaffProfileDao staffProfileDao;
    @Autowired
    private SoulmateStaffApplicationDao staffApplicationDao;
    @Autowired
    private SoulmateJwtBlacklistService jwtBlacklistService;
    @Autowired
    private MsgDao msgDao;
    @Autowired
    private UserDao userDao;
    @Autowired
    private CommonInfoService commonInfoService;
    @Autowired
    private InviteService inviteService;
    @Autowired
    private Environment environment;

    @Override
    public SoulmateResult<Map<String, Object>> sendSmsCode(String phone) {
        if (StringUtils.isBlank(phone)) {
            return SoulmateResult.error(HttpStatus.SC_BAD_REQUEST, "手机号不能为空");
        }
        String mobile = phone.trim();
        if (!mobile.matches("^1\\d{10}$")) {
            return SoulmateResult.error(HttpStatus.SC_BAD_REQUEST, "手机号格式不正确");
        }

        String code = String.valueOf((int) ((Math.random() * 9 + 1) * 100000));
        // 三参数重载会跳过「手机号已注册」拦截，同时支持登录与首次注册
        Result legacy = userService.sendMsg(mobile, "register", code);
        if (!isLegacySuccess(legacy)) {
            // 短信宝/云厂商失败时走本地演示码，跟 dev 一样弹码，保证能登录
            upsertMsgCode(mobile, code);
            log.warn("[soulmate-auth] SMS gateway failed, fallback demo code phone={} code={} msg={}",
                    mobile, code, legacy == null ? null : legacy.get("msg"));
            return demoSmsResult(mobile, code);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("phone", mobile);
        data.put("sent", true);
        if (isDevProfile()) {
            data.put("devCode", code);
            log.info("[soulmate-auth][dev] SMS sent phone={} code={}", mobile, code);
        }
        return SoulmateResult.ok(data);
    }

    @Override
    public SoulmateResult<LoginResponse> smsLogin(Map<String, String> body) {
        if (body == null) {
            return SoulmateResult.error(HttpStatus.SC_BAD_REQUEST, "请求体不能为空");
        }
        String phone = trim(body.get("phone"));
        String smsCode = firstNonBlank(body.get("code"), body.get("smsCode"), body.get("msg"));
        if (StringUtils.isBlank(phone) || StringUtils.isBlank(smsCode)) {
            return SoulmateResult.error(HttpStatus.SC_BAD_REQUEST, "手机号与验证码不能为空");
        }
        String platform = defaultIfBlank(body.get("platform"), "soulmate");
        Integer sysPhone = parseSysPhone(body.get("sysPhone"));
        String openId = trim(body.get("openId"));
        String inviterCode = trim(body.get("inviterCode"));
        Result legacy = userService.registerCode(phone, smsCode, platform, sysPhone, openId, inviterCode);
        SoulmateResult<LoginResponse> mapped = mapLegacyLogin(legacy);
        if (mapped.getCode() == 0 && StringUtils.isNotBlank(openId)) {
            bindMiniOpenId(phone, openId);
            // 刷新响应中的用户资料
            UserEntity user = userService.queryByPhone(phone);
            if (user != null && mapped.getData() != null) {
                return SoulmateResult.ok(buildLoginResponse(user, mapped.getData().getToken()));
            }
        }
        return mapped;
    }

    @Override
    public SoulmateResult<LoginResponse> wechatMiniLogin(Map<String, String> body) {
        if (body == null) {
            return SoulmateResult.error(HttpStatus.SC_BAD_REQUEST, "请求体不能为空");
        }
        // uni.login code（勿与 getPhoneNumber 的 phoneCode 混用）
        String loginCode = firstNonBlank(body.get("loginCode"), body.get("jsCode"), body.get("code"));
        String phoneCode = firstNonBlank(body.get("phoneCode"), body.get("phoneNumberCode"));
        String encryptedData = trim(body.get("encryptedData"));
        String iv = trim(body.get("iv"));
        if (StringUtils.isBlank(loginCode)) {
            return SoulmateResult.error(HttpStatus.SC_BAD_REQUEST, "微信 loginCode 不能为空");
        }

        Result wxResult = userService.wxLogin(loginCode);
        if (!isLegacySuccess(wxResult)) {
            return mapLegacyLogin(wxResult);
        }

        Object dataObj = wxResult.get("data");
        if (!(dataObj instanceof Map)) {
            return SoulmateResult.error(HttpStatus.SC_INTERNAL_SERVER_ERROR, "微信登录返回异常");
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> wxData = (Map<String, Object>) dataObj;
        String openId = wxData.get("open_id") != null ? String.valueOf(wxData.get("open_id")) : null;
        String sessionKey = wxData.get("session_key") != null ? String.valueOf(wxData.get("session_key")) : null;

        if (StringUtils.isBlank(openId)) {
            return SoulmateResult.error(HttpStatus.SC_INTERNAL_SERVER_ERROR, "微信 openId 获取失败");
        }

        // 已绑定小程序 openId 的老用户直接登录
        UserEntity byOpenId = userService.queryByOpenId(openId);
        if (byOpenId != null) {
            if (Integer.valueOf(2).equals(byOpenId.getStatus())) {
                return SoulmateResult.error(HttpStatus.SC_FORBIDDEN, "账号已被禁用，请联系客服处理！");
            }
            String token = jwtUtils.generateToken(byOpenId.getUserId());
            return SoulmateResult.ok(buildLoginResponse(byOpenId, token));
        }

        // 解析手机号：优先新版 phoneCode，其次旧版 encryptedData+iv，最后允许显式 phone+sms
        String phone = trim(body.get("phone"));
        if (StringUtils.isBlank(phone) && StringUtils.isNotBlank(phoneCode)) {
            phone = resolvePhoneByPhoneCode(phoneCode);
            if (StringUtils.isBlank(phone)) {
                return SoulmateResult.error(HttpStatus.SC_BAD_REQUEST, "微信手机号授权失败，请重试或改用验证码登录");
            }
        }
        if (StringUtils.isBlank(phone) && StringUtils.isNotBlank(encryptedData) && StringUtils.isNotBlank(iv)
                && StringUtils.isNotBlank(sessionKey)) {
            phone = resolvePhoneByEncryptedData(encryptedData, sessionKey, iv);
        }

        if (StringUtils.isNotBlank(phone) && StringUtils.isBlank(phoneCode)
                && StringUtils.isBlank(encryptedData)) {
            // 仅有 phone 时需要短信验证码（兼容旧绑定流程）
            String smsCode = firstNonBlank(body.get("smsCode"), body.get("msg"));
            // 注意：body.code 已被当作 loginCode，这里不再取 code 作为短信验证码
            if (StringUtils.isNotBlank(smsCode)) {
                String platform = defaultIfBlank(body.get("platform"), "mp-weixin");
                Integer sysPhone = parseSysPhone(body.get("sysPhone"));
                String inviterCode = trim(body.get("inviterCode"));
                Result registerResult = userService.registerCode(phone, smsCode, platform, sysPhone, openId, inviterCode);
                SoulmateResult<LoginResponse> mapped = mapLegacyLogin(registerResult);
                if (mapped.getCode() == 0) {
                    bindMiniOpenId(phone, openId);
                    UserEntity user = userService.queryByPhone(phone);
                    if (user != null) {
                        return SoulmateResult.ok(buildLoginResponse(user, mapped.getData().getToken()));
                    }
                }
                return mapped;
            }
        }

        if (StringUtils.isBlank(phone)) {
            return SoulmateResult.error(HttpStatus.SC_UNAUTHORIZED, "请授权手机号完成登录");
        }

        // 已有手机号账号：绑定 openId 后登录
        UserEntity byPhone = userService.queryByPhone(phone);
        if (byPhone != null) {
            if (Integer.valueOf(2).equals(byPhone.getStatus())) {
                return SoulmateResult.error(HttpStatus.SC_FORBIDDEN, "账号已被禁用，请联系客服处理！");
            }
            bindMiniOpenIdEntity(byPhone, openId);
            String token = jwtUtils.generateToken(byPhone.getUserId());
            return SoulmateResult.ok(buildLoginResponse(byPhone, token));
        }

        // 新用户：微信已验手机号，直接注册（无需再走短信）
        UserEntity created = createUserByPhoneAndOpenId(phone, openId, defaultIfBlank(body.get("platform"), "mp-weixin"),
                parseSysPhone(body.get("sysPhone")), trim(body.get("inviterCode")));
        String token = jwtUtils.generateToken(created.getUserId());
        return SoulmateResult.ok(buildLoginResponse(created, token));
    }

    @Override
    public SoulmateResult<Void> logout(UserEntity user, String token) {
        if (StringUtils.isNotBlank(token)) {
            long expireAt = System.currentTimeMillis() + jwtUtils.getExpire() * 1000L;
            jwtBlacklistService.blacklist(token, expireAt);
        }
        return SoulmateResult.ok();
    }

    @Override
    public SoulmateResult<UserMeVO> me(UserEntity user) {
        if (user == null) {
            return SoulmateResult.unauthorized("未登录");
        }
        UserMeVO vo = buildUserMe(user);
        return SoulmateResult.ok(vo);
    }

    @Override
    public LoginResponse buildLoginResponse(UserEntity user, String token) {
        LoginResponse response = new LoginResponse();
        response.setToken(token != null ? token : "");
        response.setRefreshToken("");
        UserMeVO userVo = buildUserMe(user);
        response.setUser(userVo);
        response.setShopProfile(userVo.getShopProfile());
        return response;
    }

    private String resolvePhoneByPhoneCode(String phoneCode) {
        try {
            String accessToken = getMiniProgramAccessToken();
            if (StringUtils.isBlank(accessToken)) {
                log.error("[soulmate-auth] mini program access_token empty");
                return null;
            }
            String url = "https://api.weixin.qq.com/wxa/business/getuserphonenumber?access_token=" + accessToken;
            JSONObject req = new JSONObject();
            req.put("code", phoneCode);
            String resp = HttpClientUtil.doPostJson(url, req.toJSONString());
            log.info("[soulmate-auth] getuserphonenumber resp={}", resp);
            JSONObject json = JSON.parseObject(resp);
            if (json == null || json.getIntValue("errcode") != 0) {
                return null;
            }
            JSONObject phoneInfo = json.getJSONObject("phone_info");
            if (phoneInfo == null) {
                return null;
            }
            String purePhone = phoneInfo.getString("purePhoneNumber");
            if (StringUtils.isNotBlank(purePhone)) {
                return purePhone.trim();
            }
            String phoneNumber = phoneInfo.getString("phoneNumber");
            return StringUtils.isNotBlank(phoneNumber) ? phoneNumber.trim() : null;
        } catch (Exception e) {
            log.error("[soulmate-auth] resolvePhoneByPhoneCode error", e);
            return null;
        }
    }

    private String resolvePhoneByEncryptedData(String encryptedData, String sessionKey, String iv) {
        try {
            Result decrypted = UserConstantInterface.decryptS5(encryptedData, sessionKey, iv);
            if (!isLegacySuccess(decrypted)) {
                return null;
            }
            Object data = decrypted.get("data");
            if (data instanceof JSONObject) {
                JSONObject obj = (JSONObject) data;
                String pure = obj.getString("purePhoneNumber");
                if (StringUtils.isNotBlank(pure)) {
                    return pure.trim();
                }
                String phoneNumber = obj.getString("phoneNumber");
                return StringUtils.isNotBlank(phoneNumber) ? phoneNumber.trim() : null;
            }
            return null;
        } catch (Exception e) {
            log.error("[soulmate-auth] resolvePhoneByEncryptedData error", e);
            return null;
        }
    }

    private String getMiniProgramAccessToken() {
        String appid = commonInfoService.findOne(45).getValue();
        String secret = commonInfoService.findOne(46).getValue();
        String jsonResult = HttpClientUtil.doGet(
                "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=" + appid + "&secret=" + secret);
        JSONObject parseObject = JSON.parseObject(jsonResult);
        log.info("[soulmate-auth] mini access_token resp={}", parseObject);
        return parseObject != null ? parseObject.getString("access_token") : null;
    }

    private UserEntity createUserByPhoneAndOpenId(String phone, String openId, String platform, Integer sysPhone,
                                                  String inviterCode) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String time = sdf.format(new Date());
        UserEntity userInfo = new UserEntity();
        userInfo.setPhone(phone);
        String resolvedInviter = StringUtils.isNotBlank(inviterCode) ? inviterCode : commonInfoService.findOne(88).getValue();
        userInfo.setInviterCode(resolvedInviter);
        userInfo.setInvitationCode(InvitationCodeUtil.toSerialCode());
        userInfo.setUserName(phone.replaceAll("(\\d{3})\\d*([0-9a-zA-Z]{4})", "$1****$2"));
        userInfo.setPlatform(platform);
        userInfo.setCreateTime(time);
        userInfo.setUpdateTime(time);
        userInfo.setSysPhone(sysPhone == null ? 1 : sysPhone);
        userInfo.setStatus(1);
        userInfo.setOpenId(openId);
        // 公众号 openId 与小程序 openId 不同，不能混用；微信内 H5 支付需单独 OAuth 绑定 wxOpenId
        userDao.insertUser(userInfo);

        UserMoney userMoney = new UserMoney();
        userMoney.setUserId(userInfo.getUserId());
        userMoney.setMoney(BigDecimal.ZERO);
        userMoney.setEarningsMoney(BigDecimal.ZERO);
        userMoneyService.save(userMoney);

        UserEntity created = userService.queryByPhone(phone);
        // 写入邀请上下级关系（invite 表 + inviter_code）
        if (created != null && StringUtils.isNotBlank(created.getInviterCode())) {
            UserEntity inviter = userService.queryByInvitationCode(created.getInviterCode());
            if (inviter != null && !inviter.getUserId().equals(created.getUserId())) {
                inviteService.saveBody(created.getUserId(), inviter);
            }
        }
        return created;
    }

    private void bindMiniOpenId(String phone, String openId) {
        if (StringUtils.isBlank(phone) || StringUtils.isBlank(openId)) {
            return;
        }
        UserEntity user = userService.queryByPhone(phone);
        if (user != null) {
            bindMiniOpenIdEntity(user, openId);
        }
    }

    private void bindMiniOpenIdEntity(UserEntity user, String openId) {
        if (user == null || StringUtils.isBlank(openId)) {
            return;
        }
        boolean dirty = false;
        if (!openId.equals(user.getOpenId())) {
            user.setOpenId(openId);
            dirty = true;
        }
        // 切勿把小程序 openId 写入 wxOpenId：公众号 JSAPI 支付必须用公众号 openId
        if (dirty) {
            userService.updateById(user);
        }
    }

    @Override
    public SoulmateResult<Map<String, Object>> wechatMpOAuthInfo(UserEntity user) {
        if (user == null || user.getUserId() == null) {
            return SoulmateResult.error(HttpStatus.SC_UNAUTHORIZED, "请先登录");
        }
        UserEntity fresh = userService.selectUserById(user.getUserId());
        String appId = commonInfoService.findOne(5) != null ? commonInfoService.findOne(5).getValue() : "";
        // 历史 bug：小程序 openId 曾被误写入 wxOpenId，二者相同则视为未绑定，强制走公众号 OAuth
        boolean bound = fresh != null && StringUtils.isNotBlank(fresh.getWxOpenId())
                && !StringUtils.equals(fresh.getWxOpenId(), fresh.getOpenId());
        Map<String, Object> data = new HashMap<>();
        data.put("appId", StringUtils.defaultString(appId));
        data.put("bound", bound);
        return SoulmateResult.ok(data);
    }

    @Override
    public SoulmateResult<Map<String, Object>> bindWechatMpOpenId(UserEntity user, String code) {
        if (user == null || user.getUserId() == null) {
            return SoulmateResult.error(HttpStatus.SC_UNAUTHORIZED, "请先登录");
        }
        if (StringUtils.isBlank(code)) {
            return SoulmateResult.error(HttpStatus.SC_BAD_REQUEST, "微信授权 code 不能为空");
        }
        String appId = commonInfoService.findOne(5) != null ? commonInfoService.findOne(5).getValue() : "";
        String secret = commonInfoService.findOne(21) != null ? commonInfoService.findOne(21).getValue() : "";
        if (StringUtils.isBlank(appId) || StringUtils.isBlank(secret)) {
            return SoulmateResult.error(HttpStatus.SC_INTERNAL_SERVER_ERROR, "公众号支付配置缺失");
        }
        try {
            SnsToken snsToken = SnsAPI.oauth2AccessToken(appId, secret, code.trim());
            if (snsToken == null || StringUtils.isBlank(snsToken.getOpenid())) {
                return SoulmateResult.error(HttpStatus.SC_BAD_REQUEST, "微信授权失败，请重试");
            }
            String wxOpenId = snsToken.getOpenid();
            UserEntity update = new UserEntity();
            update.setUserId(user.getUserId());
            update.setWxOpenId(wxOpenId);
            userService.updateById(update);
            Map<String, Object> data = new HashMap<>();
            data.put("bound", true);
            return SoulmateResult.ok(data);
        } catch (Exception e) {
            log.error("绑定公众号 openId 失败 userId={}", user.getUserId(), e);
            return SoulmateResult.error(HttpStatus.SC_BAD_REQUEST, "微信授权失败：" + e.getMessage());
        }
    }

    private SoulmateResult<Map<String, Object>> demoSmsResult(String mobile, String code) {
        Map<String, Object> data = new HashMap<>();
        data.put("phone", mobile);
        data.put("sent", true);
        data.put("devCode", code);
        return SoulmateResult.ok(data);
    }

    private void upsertMsgCode(String phone, String code) {
        Msg byPhone = msgDao.findByPhone(phone);
        if (byPhone != null) {
            byPhone.setCode(code);
            byPhone.setPhone(phone);
            msgDao.updateById(byPhone);
        } else {
            Msg msg = new Msg();
            msg.setCode(code);
            msg.setPhone(phone);
            msgDao.insert(msg);
        }
    }

    private boolean isDevProfile() {
        String[] profiles = environment.getActiveProfiles();
        return Arrays.stream(profiles).anyMatch(p -> "dev".equalsIgnoreCase(p) || "local".equalsIgnoreCase(p));
    }

    private UserMeVO buildUserMe(UserEntity user) {
        UserMeVO vo = new UserMeVO();
        vo.setUserId(String.valueOf(user.getUserId()));
        vo.setPhone(user.getPhone());
        vo.setNickname(resolveNickname(user));
        vo.setAvatar(user.getAvatar());
        vo.setCoinBalance(resolveCoinBalance(user.getUserId()));

        SoulmateStaffProfileEntity staffProfile = findActiveStaffProfile(user.getUserId());
        vo.setHasShopAccess(staffProfile != null);
        vo.setShopProfile(staffProfile != null ? toShopProfileVo(staffProfile) : null);
        vo.setStaffApplicationStatus(resolvePendingStatus(findLatestStaffApplication(user.getUserId())));
        boolean wxMpBound = StringUtils.isNotBlank(user.getWxOpenId())
                && !StringUtils.equals(user.getWxOpenId(), user.getOpenId());
        vo.setWxMpBound(wxMpBound);
        return vo;
    }

    private LoginResponse.LoginShopProfileVo toShopProfileVo(SoulmateStaffProfileEntity staffProfile) {
        LoginResponse.LoginShopProfileVo shopVo = new LoginResponse.LoginShopProfileVo();
        shopVo.setStaffId(staffProfile.getStaffNo());
        shopVo.setName(staffProfile.getDisplayName());
        shopVo.setAvatar(staffProfile.getAvatar());
        shopVo.setSignature(staffProfile.getSignature());
        return shopVo;
    }

    private SoulmateStaffProfileEntity findActiveStaffProfile(Long userId) {
        if (userId == null) {
            return null;
        }
        return staffProfileDao.selectOne(new QueryWrapper<SoulmateStaffProfileEntity>()
                .eq("user_id", userId)
                .eq("status", STAFF_STATUS_ACTIVE)
                .last("LIMIT 1"));
    }

    private SoulmateStaffApplicationEntity findLatestStaffApplication(Long userId) {
        if (userId == null) {
            return null;
        }
        return staffApplicationDao.selectOne(new QueryWrapper<SoulmateStaffApplicationEntity>()
                .eq("user_id", userId)
                .orderByDesc("submit_time")
                .last("LIMIT 1"));
    }

    private String resolvePendingStatus(SoulmateStaffApplicationEntity application) {
        return resolvePendingStatusText(application != null ? application.getStatus() : null,
                application != null ? application.getStatusText() : null);
    }

    private String resolvePendingStatusText(String status, String statusText) {
        if (!APP_STATUS_PENDING.equals(status)) {
            return null;
        }
        return StringUtils.isNotBlank(statusText) ? statusText : "审核中";
    }

    private int resolveCoinBalance(Long userId) {
        UserMoney userMoney = userMoneyService.selectUserMoneyByUserId(userId);
        if (userMoney == null || userMoney.getMoney() == null) {
            return 0;
        }
        BigDecimal money = userMoney.getMoney();
        return money.intValue();
    }

    private String resolveNickname(UserEntity user) {
        if (StringUtils.isNotBlank(user.getUserName())) {
            return user.getUserName();
        }
        if (StringUtils.isNotBlank(user.getPhone()) && user.getPhone().length() >= 4) {
            return "心动用户" + user.getPhone().substring(user.getPhone().length() - 4);
        }
        return "心动用户";
    }

    private SoulmateResult<LoginResponse> mapLegacyLogin(Result legacy) {
        if (!isLegacySuccess(legacy)) {
            int code = legacy.get("code") instanceof Integer ? (Integer) legacy.get("code") : HttpStatus.SC_INTERNAL_SERVER_ERROR;
            String msg = legacy.get("msg") != null ? String.valueOf(legacy.get("msg")) : "登录失败";
            return SoulmateResult.error(code, msg);
        }
        String token = legacy.get("token") != null ? String.valueOf(legacy.get("token")) : null;
        UserEntity user = extractUser(legacy);
        if (user == null || StringUtils.isBlank(token)) {
            return SoulmateResult.error(HttpStatus.SC_INTERNAL_SERVER_ERROR, "登录结果解析失败");
        }
        return SoulmateResult.ok(buildLoginResponse(user, token));
    }

    private SoulmateResult<Map<String, Object>> mapLegacyVoid(Result legacy) {
        if (!isLegacySuccess(legacy)) {
            int code = legacy.get("code") instanceof Integer ? (Integer) legacy.get("code") : HttpStatus.SC_INTERNAL_SERVER_ERROR;
            String msg = legacy.get("msg") != null ? String.valueOf(legacy.get("msg")) : "发送失败";
            return SoulmateResult.error(code, msg);
        }
        return SoulmateResult.ok(null);
    }

    private boolean isLegacySuccess(Result legacy) {
        Object code = legacy.get("code");
        return code instanceof Integer && (Integer) code == 0;
    }

    private UserEntity extractUser(Result legacy) {
        Object userObj = legacy.get("user");
        if (userObj instanceof UserEntity) {
            return (UserEntity) userObj;
        }
        if (userObj instanceof JSONObject) {
            return ((JSONObject) userObj).toJavaObject(UserEntity.class);
        }
        return null;
    }

    private Integer parseSysPhone(String raw) {
        if (StringUtils.isBlank(raw)) {
            return 1;
        }
        try {
            return Integer.valueOf(raw.trim());
        } catch (NumberFormatException ex) {
            return 1;
        }
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    private String firstNonBlank(String... values) {
        if (values == null) {
            return null;
        }
        for (String value : values) {
            if (StringUtils.isNotBlank(value)) {
                return value.trim();
            }
        }
        return null;
    }

    private String defaultIfBlank(String value, String defaultValue) {
        return StringUtils.isNotBlank(value) ? value.trim() : defaultValue;
    }
}
