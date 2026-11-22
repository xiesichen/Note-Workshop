package com.noteworkshop.exception;

import lombok.extern.slf4j.Slf4j;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;

import org.springframework.web.bind.annotation.RestControllerAdvice;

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

    @ExceptionHandler(Exception.class)//兜底异常处理
    public ResponseEntity<Map<String, Object>> handleException(Exception e) {

        log.error("系统异常", e);

        Map<String, Object> body = new HashMap<>();
        body.put("code", 500);
        body.put("msg", "系统异常");

        return ResponseEntity.status(500).body(body);
    }
}