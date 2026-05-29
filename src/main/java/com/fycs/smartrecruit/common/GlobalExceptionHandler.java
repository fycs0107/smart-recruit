package com.fycs.smartrecruit.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(Exception.class)
    public ResultDTO<Void> handleException(Exception e) {
        log.error("系统运行中遭遇未捕获异常: ", e);
        return ResultDTO.error(500, "服务器开小差了，请稍后再试");
    }

    @ExceptionHandler(RuntimeException.class)
    public ResultDTO<Void> handleRuntimeException(RuntimeException e) {
        log.error("系统业务逻辑异常: {}", e.getMessage());
        return ResultDTO.error(500, e.getMessage());
    }
}