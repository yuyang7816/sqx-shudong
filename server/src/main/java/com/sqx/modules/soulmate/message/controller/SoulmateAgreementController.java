package com.sqx.modules.soulmate.message.controller;

import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.message.service.SoulmateMessageService;
import com.sqx.modules.soulmate.message.vo.AgreementVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Soulmate 通用文档（协议/隐私）
 */
@RestController
@RequestMapping("/common")
@Api(value = "Soulmate通用", tags = {"Soulmate通用"})
public class SoulmateAgreementController {

    @Autowired
    private SoulmateMessageService messageService;

    @GetMapping("/agreement")
    @ApiOperation("协议文档（type=user|privacy|recharge，CMS 来源 common_info 协议配置）")
    public SoulmateResult<AgreementVO> agreement(
            @RequestParam(defaultValue = "user") String type) {
        return SoulmateResult.ok(messageService.getAgreement(type));
    }
}
