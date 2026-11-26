package com.sqx.modules.soulmate.share.controller;

import com.sqx.modules.app.annotation.Login;
import com.sqx.modules.app.annotation.LoginUser;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.banner.entity.Banner;
import com.sqx.modules.banner.service.BannerService;
import com.sqx.modules.common.entity.CommonInfo;
import com.sqx.modules.common.service.CommonInfoService;
import com.sqx.modules.invite.service.InviteService;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.share.vo.CustomerServiceVO;
import com.sqx.modules.soulmate.share.vo.ShareMetaVO;
import com.sqx.modules.utils.InvitationCodeUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang.StringUtils;
import org.apache.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Soulmate 分享好友 / 客服
 */
@RestController
@RequestMapping("/share")
@Api(value = "Soulmate分享", tags = {"Soulmate分享"})
public class SoulmateShareController {

    /** 首页装修 · 背景图 */
    private static final int BANNER_CLASSIFY_BG = 5;

    @Autowired
    private BannerService bannerService;
    @Autowired
    private CommonInfoService commonInfoService;
    @Autowired
    private InviteService inviteService;
    @Autowired
    private UserService userService;

    @Login
    @GetMapping("/meta")
    @ApiOperation("分享好友页元数据（海报背景 + 邀请码 + 分享文案）")
    public SoulmateResult<ShareMetaVO> meta(@LoginUser UserEntity user) {
        if (user == null) {
            return SoulmateResult.error(HttpStatus.SC_UNAUTHORIZED, "请先登录");
        }
        // 老用户可能没有邀请码，首次进入分享页时补齐
        if (StringUtils.isBlank(user.getInvitationCode())) {
            String code = InvitationCodeUtil.toSerialCode();
            user.setInvitationCode(code);
            userService.updateById(user);
        }

        ShareMetaVO vo = new ShareMetaVO();
        vo.setNickname(StringUtils.defaultIfBlank(user.getUserName(), "星尘用户"));
        vo.setAvatar(StringUtils.defaultString(user.getAvatar()));
        vo.setInvitationCode(StringUtils.defaultString(user.getInvitationCode()));
        vo.setInviterCode(StringUtils.defaultString(user.getInviterCode()));
        Integer count = inviteService.selectInviteCount(-1, user.getUserId());
        vo.setInviteCount(count == null ? 0 : count);

        List<Banner> banners = bannerService.selectBannerList(BANNER_CLASSIFY_BG);
        if (banners != null && !banners.isEmpty() && StringUtils.isNotBlank(banners.get(0).getImageUrl())) {
            vo.setPosterBgUrl(banners.get(0).getImageUrl());
        } else {
            vo.setPosterBgUrl(valueOf(313));
        }

        String h5Domain = valueOf(19);
        String code = vo.getInvitationCode();
        // 扫码进入首页（表白墙），邀请码由 App.vue / 登录流程落库
        String sharePath = "/#/pages/confession/index?inviterCode=" + code;
        if (StringUtils.isBlank(h5Domain)) {
            vo.setH5ShareUrl(sharePath);
        } else if (h5Domain.endsWith("/")) {
            vo.setH5ShareUrl(h5Domain.substring(0, h5Domain.length() - 1) + sharePath);
        } else {
            vo.setH5ShareUrl(h5Domain + sharePath);
        }
        vo.setMpQrUrl("/app/invite/mpCreateQr?invitationCode=" + code);
        vo.setH5QrUrl("/app/invite/createQr?invitationCode=" + code);

        String shareText = valueOf(103);
        if (StringUtils.isBlank(shareText)) {
            shareText = valueOf(116);
        }
        if (StringUtils.isBlank(shareText)) {
            shareText = "一起来星尘树洞，遇见懂你的人～";
        }
        vo.setShareText(shareText);
        String appName = valueOf(12);
        vo.setShareTitle(StringUtils.isNotBlank(appName) ? appName : "星尘树洞");
        return SoulmateResult.ok(vo);
    }

    @GetMapping("/customer-service")
    @ApiOperation("联系客服配置（618：1企业微信 2微信号）")
    public SoulmateResult<CustomerServiceVO> customerService() {
        CustomerServiceVO vo = new CustomerServiceVO();
        String mode = valueOf(618);
        if (StringUtils.isBlank(mode)) {
            mode = "2";
        }
        vo.setMode(mode.trim());
        vo.setCorpLink(valueOf(616));
        vo.setCorpAppId(valueOf(617));
        vo.setWechatId(valueOf(44));
        return SoulmateResult.ok(vo);
    }

    private String valueOf(int type) {
        CommonInfo info = commonInfoService.findOne(type);
        if (info == null || info.getValue() == null) {
            return "";
        }
        return info.getValue().trim();
    }
}
