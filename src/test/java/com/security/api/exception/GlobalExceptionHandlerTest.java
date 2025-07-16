package com.security.api.exception;

import com.security.api.common.exception.GlobalExceptionHandler;
import com.security.api.dtos.response.ErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    @Test
    void testHandleGenericExceptionDirectly() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        Exception ex = new RuntimeException("Simulated error");
        ResponseEntity<?> response = handler.handleGeneric(ex);

        assertEquals(500, response.getStatusCodeValue());

        ErrorResponse body = (ErrorResponse) response.getBody();
        assertEquals("Simulated error", body.message());
    }




}