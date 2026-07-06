package com.sucursales.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoggingAspectTest {

    @InjectMocks
    private LoggingAspect loggingAspect;

    @Mock
    private ProceedingJoinPoint joinPoint;

    @Mock
    private Signature signature;

    @Test
    void logExecutionTimeReturnsResult() throws Throwable {
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.toShortString()).thenReturn("OrdenController.crearOrden(..)");
        when(joinPoint.proceed()).thenReturn("result");

        Object result = loggingAspect.logExecutionTime(joinPoint);

        assertEquals("result", result);
        verify(joinPoint).proceed();
    }

    @Test
    void logExecutionTimePropagatesException() throws Throwable {
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.toShortString()).thenReturn("OrdenController.crearOrden(..)");
        when(joinPoint.proceed()).thenThrow(new RuntimeException("Error"));

        assertThrows(RuntimeException.class, () -> loggingAspect.logExecutionTime(joinPoint));
    }

    @Test
    void logExecutionTimeHandlesNullReturn() throws Throwable {
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.toShortString()).thenReturn("OrdenController.obtenerOrden(..)");
        when(joinPoint.proceed()).thenReturn(null);

        Object result = loggingAspect.logExecutionTime(joinPoint);

        assertEquals(null, result);
    }
}
