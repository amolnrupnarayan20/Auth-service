package com.security.api.exception;

import com.security.api.common.exception.GlobalExceptionHandler;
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
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertNotNull(body.get("timestamp"));
        assertEquals("Simulated error", body.get("message"));
    }



}