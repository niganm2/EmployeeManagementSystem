package com.yule.exception;

import com.yule.pojo.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AiBizException.class)
    public Result handleAiBizException(AiBizException e) {
        log.error("AI业务异常：code={}, message={}", e.getCode(), e.getMessage(), e);
        return Result.error(e.getMessage());
    }

    @ExceptionHandler
    public Result handleException(Exception e) {
        log.error("服务器发生异常：{}", e.getMessage(), e);
        return Result.error("服务器发生异常,请联系管理员");
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public Result handleDuplicateKeyException(DuplicateKeyException e) {
        log.error("数据重复异常：", e);
        String message = e.getMessage();
        if (message != null && message.contains("Duplicate entry")) {
            String[] parts = message.split("'");
            if (parts.length >= 2) {
                String duplicateValue = parts[1];
                return Result.error(duplicateValue + " 已存在");
            }
        }
        return Result.error("数据重复，无法保存");
    }
}
