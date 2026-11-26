package com.sqx.modules.soulmate.wallet.handler;

import com.sqx.modules.soulmate.common.exception.SoulmateBizException;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.wallet.exception.SoulmateWalletException;
import org.springframework.core.annotation.Order;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Soulmate 模块统一异常 → SoulmateResult
 */
@Order(0)
@RestControllerAdvice(basePackages = "com.sqx.modules.soulmate")
public class SoulmateExceptionHandler {

    @ExceptionHandler(SoulmateWalletException.class)
    public SoulmateResult<Void> handleWallet(SoulmateWalletException e) {
        return SoulmateResult.error(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(SoulmateBizException.class)
    public SoulmateResult<Void> handleBiz(SoulmateBizException e) {
        // 业务拒绝（如无店员权限）不打 ERROR 堆栈，避免普通用户误拉 shop 接口刷屏
        return SoulmateResult.error(e.getCode(), e.getMessage());
    }
}
