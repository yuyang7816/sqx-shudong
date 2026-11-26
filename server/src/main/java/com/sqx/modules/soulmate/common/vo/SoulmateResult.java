package com.sqx.modules.soulmate.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.http.HttpStatus;

/**
 * Soulmate REST 统一响应体
 */
@Data
@ApiModel("Soulmate 统一响应")
public class SoulmateResult<T> {

    @ApiModelProperty("业务码，0 表示成功")
    private int code;

    @ApiModelProperty("提示信息")
    private String msg;

    @ApiModelProperty("业务数据")
    private T data;

    public static <T> SoulmateResult<T> ok(T data) {
        SoulmateResult<T> result = new SoulmateResult<>();
        result.setCode(0);
        result.setMsg("success");
        result.setData(data);
        return result;
    }

    public static <T> SoulmateResult<T> ok() {
        return ok(null);
    }

    public static <T> SoulmateResult<T> error(int code, String msg) {
        SoulmateResult<T> result = new SoulmateResult<>();
        result.setCode(code);
        result.setMsg(msg);
        return result;
    }

    public static <T> SoulmateResult<T> unauthorized(String msg) {
        return error(HttpStatus.SC_UNAUTHORIZED, msg);
    }
}
