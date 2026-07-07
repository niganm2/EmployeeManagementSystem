package com.yule.exception;

import lombok.Getter;

@Getter
public class AiBizException extends RuntimeException {

    private final Integer code;
    private final AiBizExceptionEnum exceptionEnum;

    public AiBizException(AiBizExceptionEnum exceptionEnum) {
        super(exceptionEnum.getMessage());
        this.code = exceptionEnum.getCode();
        this.exceptionEnum = exceptionEnum;
    }

    public AiBizException(AiBizExceptionEnum exceptionEnum, String message) {
        super(message);
        this.code = exceptionEnum.getCode();
        this.exceptionEnum = exceptionEnum;
    }

    public AiBizException(AiBizExceptionEnum exceptionEnum, Throwable cause) {
        super(exceptionEnum.getMessage(), cause);
        this.code = exceptionEnum.getCode();
        this.exceptionEnum = exceptionEnum;
    }

    public AiBizException(AiBizExceptionEnum exceptionEnum, String message, Throwable cause) {
        super(message, cause);
        this.code = exceptionEnum.getCode();
        this.exceptionEnum = exceptionEnum;
    }
}
