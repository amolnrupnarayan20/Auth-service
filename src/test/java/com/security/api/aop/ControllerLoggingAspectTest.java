package com.security.api.aop;

import com.security.api.common.aop.UnifiedLoggingAspect;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class ControllerLoggingAspectTest {

    private UnifiedLoggingAspect aspect;
    private ProceedingJoinPoint joinPoint;
    private Signature signature;

    @BeforeEach
    void setup() {
        aspect = new UnifiedLoggingAspect();
        joinPoint = mock(ProceedingJoinPoint.class);
        signature = mock(Signature.class);
    }

    @Test
    void shouldLogMethodSuccessfully() throws Throwable {
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getDeclaringType()).thenReturn(this.getClass());
        when(signature.getDeclaringTypeName()).thenReturn("TestClass");
        when(signature.getName()).thenReturn("testMethod");
        when(joinPoint.getArgs()).thenReturn(new Object[] { "arg1", 42 });
        when(joinPoint.proceed()).thenReturn("Success");

        Object result = aspect.logControllerMethods(joinPoint);

        assertEquals("Success", result);
    }

    @Test
    void shouldLogMethodFailure() {
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getDeclaringType()).thenReturn(this.getClass());
        when(signature.getDeclaringTypeName()).thenReturn("TestClass");
        when(signature.getName()).thenReturn("failMethod");
        when(joinPoint.getArgs()).thenReturn(new Object[] {});
        try {
            when(joinPoint.proceed()).thenThrow(new RuntimeException("Boom!"));
            aspect.logControllerMethods(joinPoint);
            fail("Expected exception not thrown");
        } catch (Throwable ex) {
            assertTrue(ex instanceof RuntimeException);
            assertEquals("Boom!", ex.getMessage());
        }
    }
}
