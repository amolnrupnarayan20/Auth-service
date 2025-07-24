package com.security.api.common.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.security.api.common.constants.AOPConstants;

import java.util.Arrays;

@Aspect
@Component
public class UnifiedLoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(UnifiedLoggingAspect.class);

    @Pointcut(AOPConstants.CONTROLLER_LAYER_EXECUTION)
    public void controllerLayer() {}

    @Pointcut(AOPConstants.SERVICE_LAYER_EXECUTION)
    public void serviceLayer() {}

    @Around("controllerLayer() || serviceLayer()")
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
        logger.info(AOPConstants.LOG_ENTRY_TEMPLATE, method, Arrays.toString(args));
    }

    private void logMethodSuccess(String method, Object result, long duration) {
        Object sanitizedResult = sanitizeSensitiveData(result);
        logger.info(AOPConstants.LOG_SUCCESS_TEMPLATE, method, duration, sanitizedResult);
    }

    private void logMethodFailure(String method, Throwable ex, long duration) {
        logger.error(AOPConstants.LOG_FAILURE_TEMPLATE, method, duration, ex.getMessage(), ex);
    }

    private String getMethodName(ProceedingJoinPoint joinPoint) {
        return joinPoint.getSignature().getDeclaringType().getSimpleName() +
                "." + joinPoint.getSignature().getName() + "()";
    }

    private Object sanitizeSensitiveData(Object result) {
        if (result == null) return null;

        String resultStr = result.toString();
        resultStr = resultStr.replaceAll(AOPConstants.DATA_SANITIZE_REGEX1, AOPConstants.DATA_SANITIZE_REGEX2);
        return resultStr;
    }

}
