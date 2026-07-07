package com.yule.aop;

import com.yule.pojo.OperateLog;
import com.yule.mapper.OperateLogMapper;
import com.yule.utils.CurrentHolder;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.Arrays;

@Slf4j
@Aspect
@Component
public class OperateLogAspect {

    // 注入日志Mapper
    @Autowired
    private OperateLogMapper operateLogMapper;

    /**
     * 切点：
     * 1. 匹配 com.itheima.controller 包下所有类的所有方法
     * 2. 方法上必须标注 @LogOperate 注解
     */
    @Pointcut("@annotation(com.yule.anno.Log)")
    public void logPointCut() {}

    /**
     * 环绕通知：拦截目标方法，记录完整操作日志
     */
    @Around("logPointCut()")
    public Object recordOperateLog(ProceedingJoinPoint joinPoint) throws Throwable {
        // 1. 记录开始时间
        long startTime = System.currentTimeMillis();

        // 2. 执行目标方法
        Object result = null;
        try {
            result = joinPoint.proceed();
        } finally {
            // 3. 方法执行完毕，封装日志数据（finally保证异常也能记录日志）
            long costTime = System.currentTimeMillis() - startTime;
            OperateLog operateLog = new OperateLog(); // 操作日志对象

            // 3.1 操作人ID
            operateLog.setOperateEmpId(getCurrentOperateEmpId());
            // 3.2 操作时间
            operateLog.setOperateTime(LocalDateTime.now());
            // 3.3 类名
            operateLog.setClassName(joinPoint.getTarget().getClass().getName());
            // 3.4 方法名
            operateLog.setMethodName(joinPoint.getSignature().getName());
            // 3.5 方法参数
            operateLog.setMethodParams(Arrays.toString(joinPoint.getArgs()));
            // 3.6 方法返回值
            operateLog.setReturnValue(result != null ? result.toString() : "void");
            // 3.7 耗时
            operateLog.setCostTime(costTime);

            log.info("操作日志：{}", operateLog);

            // 4. 调用Mapper插入日志
            operateLogMapper.insert(operateLog);
        }

        // 5. 返回目标方法结果
        return result;
    }

    /**
     * 工具方法：获取当前登录操作人员ID
     * 【重点】根据你项目实际登录体系修改（Token/ThreadLocal/Session）
     */
    private Integer getCurrentOperateEmpId() {
        return CurrentHolder.getCurrentId();
    }
}