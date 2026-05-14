package com.ugomall.common.exception;

import com.ugomall.common.result.ResultCode;
import lombok.Getter;

import java.io.Serial;

/**
 * 业务异常。Service 层校验失败时抛出此异常,由全局异常处理器统一翻译为 Result.fail。
 * 注意:不要把它当成普通运行时异常乱抛,只在"业务规则不通过"时使用。
 */
@Getter
public class BusinessException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    private final int code;

    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
    }

    public BusinessException(ResultCode resultCode, String message) {
        super(message);
        this.code = resultCode.getCode();
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
