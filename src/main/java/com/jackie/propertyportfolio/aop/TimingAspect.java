package com.jackie.propertyportfolio.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class TimingAspect {
    private static final Logger log =
            LoggerFactory.getLogger(TimingAspect.class);

    @Around("@annotation(com.jackie.propertyportfolio.aop.LogExecutionTime)")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            long durationNanos = System.nanoTime() - startTime;
            long durationMillis = durationNanos/1_000_000;

            log.info("{}.{}() executed in {} ms",
                    joinPoint.getTarget().getClass().getSimpleName(),
                    joinPoint.getSignature().getName(),
                    durationMillis
                    );
        }
    }





}
