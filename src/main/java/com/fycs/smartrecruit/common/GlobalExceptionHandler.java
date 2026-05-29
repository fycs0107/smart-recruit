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
        // 注意这里的日志打印加上了 e，能在 IDEA 控制台看到具体的报错行数
        log.error("系统业务逻辑异常: ", e);

        // 如果是空指针，e.getMessage() 会是 null，我们给它一个兜底提示
        String errorMsg = e.getMessage() == null ? "系统发生空指针异常，请检查后端控制台日志" : e.getMessage();
        return ResultDTO.error(500, errorMsg);
    }
}