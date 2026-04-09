package com.epam.rd.autocode.assessment.appliances.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
@Slf4j
public class LoggingServices {
    @Before("@annotation(Loggable)")
    public void logBefore(JoinPoint joinPoint) {
        log.info("Entering method: {}", joinPoint.getSignature().toShortString());
    }

    @AfterReturning(pointcut = "@annotation(Loggable)", returning = "result")
    public void logAfter(JoinPoint joinPoint, Object result) {
        log.info("Method executed: {}", joinPoint.getSignature().toShortString());
        log.debug("Arguments: {}", Arrays.toString(joinPoint.getArgs()));
        if (result != null) {
            log.debug("Result: {}", result);
        }
    }

    @AfterThrowing(pointcut = "@annotation(Loggable)", throwing = "ex")
    public void logError(JoinPoint joinPoint, Throwable ex) {
        log.debug("Arguments: {}", Arrays.toString(joinPoint.getArgs()));
        log.error("Exception in method: {}", joinPoint.getSignature().toShortString());
        log.error("Message: {}", ex.getMessage());
    }
}
