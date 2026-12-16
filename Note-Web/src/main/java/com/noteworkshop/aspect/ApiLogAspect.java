package com.noteworkshop.aspect;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Slf4j
@Aspect
@Component

public class ApiLogAspect {
    @Around("execution(* com.noteworkshop.controller.*.*(..))")
    public Object aroundapi(ProceedingJoinPoint pjd) throws Throwable {
        ServletRequestAttributes attrs =(ServletRequestAttributes)  RequestContextHolder.getRequestAttributes();
        String method = "-";
        String uri = "-";
        String user = "未知";

        if (attrs != null) {
            HttpServletRequest req = attrs.getRequest();
            method = req.getMethod();
            uri = req.getRequestURI();
            Object uid = req.getAttribute("userId");
            user = (uid == null) ? "匿名" : String.valueOf(uid);
        }

        long t = System.currentTimeMillis();
        try {
            Object result = pjd.proceed();
            long cost = System.currentTimeMillis() - t;

            log.info("[API] {} {}  用户={}  耗时={}ms  结果=成功", method, uri, user, cost);

            return result;

        } catch (Throwable e) {
            long cost = System.currentTimeMillis() - t;
            log.info("[API] {} {}  用户={}  耗时={}ms  结果=异常({}: {})",
                    method, uri, user, cost, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }


    }


}
