package com.sqx.modules.soulmate.common.exception;

import lombok.Getter;

/**
 * Soulmate 业务异常
 */
@Getter
public class SoulmateBizException extends RuntimeException {

    private final int code;

    public SoulmateBizException(int code, String message) {
        super(message);
        this.code = code;
    }
}
