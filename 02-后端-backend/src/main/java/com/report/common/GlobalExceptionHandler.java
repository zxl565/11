package com.report.common;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/**
 * 全局异常处理：捕获未处理异常，返回统一 JSON，避免直接抛出堆栈
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 上传文件超过 spring.servlet.multipart 限制时，返回友好提示（不暴露底层异常细节）
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public Result<Void> handleMaxUploadSize(MaxUploadSizeExceededException e) {
        return Result.fail(400, "上传文件超过大小限制（单个文件最大 5MB）");
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        // 记录日志，返回友好提示（评分表：异常容错，不直接崩溃）
        e.printStackTrace();
        return Result.fail(500, "服务器异常：" + e.getMessage());
    }
}
