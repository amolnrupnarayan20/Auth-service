package com.security.api.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
public class ControllerLoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(ControllerLoggingAspect.class);

    @Pointcut("execution(* com.security.api.controller..*(..))")
    public void controllerLayer() {}

    @Around("controllerLayer()")
    public Object logControllerMethods(ProceedingJoinPoint joinPoint) throws Throwable {
        String method = getMethodName(joinPoint);
        Object[] args = joinPoint.getArgs();

        logMethodEntry(method, args);

        long start = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            logMethodSuccess(method, result, System.currentTimeMillis() - start);
            return result;
        } catch (Throwable ex) {
            logMethodFailure(method, ex, System.currentTimeMillis() - start);
            throw ex;
        }
    }

    private void logMethodEntry(String method, Object[] args) {
        logger.info("Entering {} with args: {}", method, Arrays.toString(args));
    }

    private void logMethodSuccess(String method, Object result, long duration) {
        logger.info("{} completed in {} ms with result: {}", method, duration, result);
    }

    private void logMethodFailure(String method, Throwable ex, long duration) {
        logger.error("{} failed after {} ms | Error: {}", method, duration, ex.getMessage(), ex);
    }

    private String getMethodName(ProceedingJoinPoint joinPoint) {
        return joinPoint.getSignature().getDeclaringType().getSimpleName() +
                "." + joinPoint.getSignature().getName() + "()";
    }
}
