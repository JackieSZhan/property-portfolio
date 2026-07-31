package com.jackie.propertyportfolio.aop;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
public class LoggingAspect {

    // Step 1: Create an SLF4J logger for this aspect.
    // TODO: Declare a private static final Logger using LoggerFactory.
    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);

    // Step 2: Define a reusable pointcut for the service layer.
    // TODO: Match every public method in the service package and its subpackages.
    @Pointcut("execution(public * com.jackie.propertyportfolio.service..*(..))")
    public void serviceLayer (){
    }

    // Step 3: Log when a service method starts.
    // TODO: Use a before advice and log the target class name and method name.
    @Before("serviceLayer()")
    public void logMethodEntry(JoinPoint joinPoint) {
        log.info(">> Entering {}.{}()",
                joinPoint.getTarget().getClass().getSimpleName(),
                joinPoint.getSignature().getName());
    }

    // Step 4: Log when a service method completes successfully.
    // TODO: Use an after-returning advice without logging the returned value.
    @AfterReturning(pointcut = "serviceLayer()")
    public void logMethodExit(JoinPoint joinPoint) {
        log.info("<< Exiting {}.{}()",
                joinPoint.getTarget().getClass().getSimpleName(),
                joinPoint.getSignature().getName());
    }

    // Step 5: Log when a service method throws an exception.
    // TODO: Use an after-throwing advice and log only the exception type.
    @AfterThrowing(pointcut = "serviceLayer()", throwing = "exception")
    public void logMethodException(JoinPoint joinPoint, Exception exception){
        log.warn("!!Exception {}.{}()",
                joinPoint.getTarget().getClass().getSimpleName(),
                joinPoint.getSignature().getName());
    }
}
