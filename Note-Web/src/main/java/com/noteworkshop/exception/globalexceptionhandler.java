package com.noteworkshop.exception;

import lombok.extern.slf4j.Slf4j;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;

import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class globalexceptionhandler {
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntime(RuntimeException e) {

        log.warn("业务异常：{}", e.getMessage());

        Map<String, Object> body = new HashMap<>();
        body.put("code", 400);
        body.put("msg", e.getMessage());

        return ResponseEntity.status(400).body(body);
    }

    /**
     * 静态资源找不到（最典型的是浏览器自动请求 /favicon.ico）
     * 这类不是业务错误，单独接住：返回 404，只记一行 warn，不打堆栈
     *
     * ★ Spring 按"继承关系最近"匹配：
     *   NoResourceFoundException 精确匹配这里，不会落到下面的 Exception 兜底
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNoResource(NoResourceFoundException e) {

        log.warn("静态资源不存在：{}", e.getResourcePath());

        Map<String, Object> body = new HashMap<>();
        body.put("code", 404);
        body.put("msg", "资源不存在");

        return ResponseEntity.status(404).body(body);
    }

    @ExceptionHandler(Exception.class)//兜底异常处理
    public ResponseEntity<Map<String, Object>> handleException(Exception e) {

        log.error("系统异常", e);

        Map<String, Object> body = new HashMap<>();
        body.put("code", 500);
        body.put("msg", "系统异常");

        return ResponseEntity.status(500).body(body);
    }
}