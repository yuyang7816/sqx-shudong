package com.sqx.modules.soulmate.wallet.exception;

import lombok.Getter;

/**
 * Soulmate 钱包业务异常
 */
@Getter
public class SoulmateWalletException extends RuntimeException {

    private final int code;

    public SoulmateWalletException(int code, String message) {
        super(message);
        this.code = code;
    }
}
