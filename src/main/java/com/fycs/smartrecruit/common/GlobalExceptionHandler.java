package com.fycs.smartrecruit.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BizException.class)
    public ResultDTO<Void> handleBizException(BizException e) {
        log.warn("Business exception: {}", e.getMessage());
        Integer code = e.getCode() == null ? ApiErrorCode.INTERNAL_ERROR : e.getCode();
        String message = e.getMessage() == null ? "Business error." : e.getMessage();
        return ResultDTO.error(code, message);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResultDTO<Void> handleRuntimeException(RuntimeException e) {
        log.warn("Runtime exception: {}", e.getMessage(), e);
        String errorMsg = e.getMessage() == null ? "Server runtime error." : e.getMessage();
        return ResultDTO.error(resolveRuntimeCode(errorMsg), errorMsg);
    }

    @ExceptionHandler(Exception.class)
    public ResultDTO<Void> handleException(Exception e) {
        log.error("Unhandled server exception: ", e);
        return ResultDTO.error(ApiErrorCode.INTERNAL_ERROR, "Server error, please try again later.");
    }

    private int resolveRuntimeCode(String message) {
        if (message == null || message.isBlank()) {
            return ApiErrorCode.INTERNAL_ERROR;
        }
        String msg = message.toLowerCase();
        if (msg.contains("access denied") || msg.contains("login expired") || msg.contains("token")) {
            return ApiErrorCode.UNAUTHORIZED;
        }
        if (msg.contains("permission denied") || msg.contains("no permission")) {
            return ApiErrorCode.FORBIDDEN;
        }
        if (msg.contains("not found")) {
            return ApiErrorCode.NOT_FOUND;
        }
        if (msg.contains("already exists") || msg.contains("duplicate")) {
            return ApiErrorCode.CONFLICT;
        }
        if (msg.contains("required") || msg.contains("invalid") || msg.contains("must be")
                || msg.contains("format") || msg.contains("cannot be")) {
            return ApiErrorCode.BAD_REQUEST;
        }
        if (msg.contains("deepseek request failed")) {
            return ApiErrorCode.EXTERNAL_DEPENDENCY_ERROR;
        }
        return ApiErrorCode.INTERNAL_ERROR;
    }
}
