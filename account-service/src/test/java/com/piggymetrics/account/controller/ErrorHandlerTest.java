package com.piggymetrics.account.controller;


import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class ErrorHandlerTest {

    private ErrorHandler errorHandler;

    @BeforeEach
    void setUp() {
        errorHandler = new ErrorHandler();
    }

    @Test
    void testProcessValidationError_doesNotThrowException() {
        IllegalArgumentException exception = new IllegalArgumentException("Invalid argument");
        assertDoesNotThrow(() -> errorHandler.processValidationError(exception));
    }

    @Test
    void testProcessValidationError_withNullMessage_doesNotThrow() {
        IllegalArgumentException exception = new IllegalArgumentException((String) null);
        assertDoesNotThrow(() -> errorHandler.processValidationError(exception));
    }

    @Test
    void testProcessValidationError_withEmptyMessage_doesNotThrow() {
        IllegalArgumentException exception = new IllegalArgumentException("");
        assertDoesNotThrow(() -> errorHandler.processValidationError(exception));
    }

    @Test
    void testProcessValidationError_withDetailedMessage_doesNotThrow() {
        IllegalArgumentException exception = new IllegalArgumentException("Account name must not be null or empty");
        assertDoesNotThrow(() -> errorHandler.processValidationError(exception));
    }

    @Test
    void testProcessValidationError_withCause_doesNotThrow() {
        Throwable cause = new RuntimeException("root cause");
        IllegalArgumentException exception = new IllegalArgumentException("Invalid argument with cause", cause);
        assertDoesNotThrow(() -> errorHandler.processValidationError(exception));
    }

    @Test
    void testErrorHandlerClassHasControllerAdviceAnnotation() {
        ControllerAdvice annotation = ErrorHandler.class.getAnnotation(ControllerAdvice.class);
        assertNotNull(annotation, "ErrorHandler should be annotated with @ControllerAdvice");
    }

    @Test
    void testProcessValidationErrorMethodHasExceptionHandlerAnnotation() throws NoSuchMethodException {
        Method method = ErrorHandler.class.getMethod("processValidationError", IllegalArgumentException.class);
        ExceptionHandler annotation = method.getAnnotation(ExceptionHandler.class);
        assertNotNull(annotation, "processValidationError should be annotated with @ExceptionHandler");
        assertEquals(IllegalArgumentException.class, annotation.value()[0],
                "ExceptionHandler should handle IllegalArgumentException");
    }

    @Test
    void testProcessValidationErrorMethodHasResponseStatusAnnotation() throws NoSuchMethodException {
        Method method = ErrorHandler.class.getMethod("processValidationError", IllegalArgumentException.class);
        ResponseStatus annotation = method.getAnnotation(ResponseStatus.class);
        assertNotNull(annotation, "processValidationError should be annotated with @ResponseStatus");
        assertEquals(HttpStatus.BAD_REQUEST, annotation.value(),
                "ResponseStatus should be HTTP 400 BAD_REQUEST");
    }

    @Test
    void testProcessValidationErrorMethodReturnsVoid() throws NoSuchMethodException {
        Method method = ErrorHandler.class.getMethod("processValidationError", IllegalArgumentException.class);
        assertEquals(void.class, method.getReturnType(),
                "processValidationError should return void");
    }

    @Test
    void testProcessValidationError_calledMultipleTimes_doesNotThrow() {
        assertDoesNotThrow(() -> {
            errorHandler.processValidationError(new IllegalArgumentException("first"));
            errorHandler.processValidationError(new IllegalArgumentException("second"));
            errorHandler.processValidationError(new IllegalArgumentException("third"));
        });
    }

    @Test
    void testErrorHandlerCanBeInstantiated() {
        ErrorHandler handler = new ErrorHandler();
        assertNotNull(handler, "ErrorHandler should be instantiatable with no-arg constructor");
    }

    @Test
    void testProcessValidationError_exceptionMessageIsPreserved() {
        String expectedMessage = "test validation error message";
        IllegalArgumentException exception = new IllegalArgumentException(expectedMessage);
        assertDoesNotThrow(() -> errorHandler.processValidationError(exception));
        assertEquals(expectedMessage, exception.getMessage(),
                "Exception message should remain unchanged after handling");
    }
}