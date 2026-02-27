package com.news.recommend.exception;

import com.news.recommend.pojo.Result;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public Result<String> handleRuntimeException(RuntimeException e) {
        return Result.error(e.getMessage());
    }

    @ExceptionHandler(SQLException.class)
    public Result<String> handleSQLException(SQLException e) {
        e.printStackTrace();
        return Result.error("数据库操作失败：" + e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public Result<String> handleException(Exception e) {
        e.printStackTrace();
        return Result.error("服务器内部错误：" + e.getClass().getSimpleName() + " - " + e.getMessage());
    }
}
