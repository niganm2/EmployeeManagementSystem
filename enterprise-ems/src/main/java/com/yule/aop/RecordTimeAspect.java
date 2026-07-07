package com.yule.aop;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

@Slf4j
//@Aspect // 表示当前类是一个切面类
@Component
public class RecordTimeAspect {
//    @Pointcut("execution(* com.yule.controller.*.*(..))")
//    public void pointcut() {}
//    @Around("pointcut()")

    @Around("@annotation( com.yule.anno.Log)")
    public Object recordTime(ProceedingJoinPoint pjp) throws Throwable {
        // 记录方法开始时间
        long start = System.currentTimeMillis();

        // 执行目标方法
        Object result = pjp.proceed();

        // 记录方法结束时间
        long end = System.currentTimeMillis();
        log.info("方法{}耗时：{}ms",pjp.getSignature(),end - start);
        return result;
    }
}
