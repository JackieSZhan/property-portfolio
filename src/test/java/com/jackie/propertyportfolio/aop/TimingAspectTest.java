package com.jackie.propertyportfolio.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TimingAspectTest {

    private TimingAspect timingAspect;
    private ProceedingJoinPoint joinPoint;

    @BeforeEach
    void setUp() {
        timingAspect = new TimingAspect();

        joinPoint = mock(ProceedingJoinPoint.class);
        Signature signature = mock(Signature.class);

        when(joinPoint.getTarget()).thenReturn(this);
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getName()).thenReturn("sampleMethod");
    }

    @Test
    void returnOriginalResultAndCallsProceed() throws Throwable {
        when(joinPoint.proceed()).thenReturn("success");
        Object result = timingAspect.logExecutionTime(joinPoint);
        assertEquals("success", result);
        verify(joinPoint).proceed();
    }

    @Test
    void rethrowsOriginalExceptionAndCallsProceed() throws Throwable {
        RuntimeException expectedException =
                new RuntimeException("something went wrong");

        when(joinPoint.proceed()).thenThrow(expectedException);

        RuntimeException actualException = assertThrows(
                RuntimeException.class,
                () -> timingAspect.logExecutionTime(joinPoint)
        );

        assertSame(expectedException, actualException);
        verify(joinPoint).proceed();
    }
}