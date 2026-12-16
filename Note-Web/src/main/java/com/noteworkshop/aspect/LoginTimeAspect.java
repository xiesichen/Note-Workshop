package com.noteworkshop.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component

public class LoginTimeAspect {
@Around("execution(* com.noteworkshop.service.impl.UserServiceImpl.login(..))")
public Object around(ProceedingJoinPoint pjp) throws Throwable{
    long t=System.currentTimeMillis();
    Object r=pjp.proceed();
    log.info("[登录耗时] 耗时={}ms", System.currentTimeMillis() - t);
    return  r;
}


}
