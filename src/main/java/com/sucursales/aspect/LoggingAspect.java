package com.sucursales.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);

    @Around("execution(* com.sucursales.controller..*(..))")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        String methodName = joinPoint.getSignature().toShortString();

        logger.info("Iniciando ejecucion: {}", methodName);

        Object result = joinPoint.proceed();

        long duration = System.currentTimeMillis() - start;
        logger.info("Finalizando ejecucion: {} - Tiempo: {} ms", methodName, duration);

        return result;
    }
}
