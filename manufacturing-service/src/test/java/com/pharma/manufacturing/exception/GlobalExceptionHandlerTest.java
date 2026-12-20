package com.pharma.manufacturing.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void runtimeExceptionReturnsNotFound() {
        ResponseEntity<Map<String, Object>> response =
                handler.handleRuntimeException(new RuntimeException("Record not found"));

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Record not found", response.getBody().get("error"));
        assertNotNull(response.getBody().get("timestamp"));
    }

    @Test
    void illegalArgumentReturnsBadRequest() {
        ResponseEntity<Map<String, Object>> response =
                handler.handleIllegalArgument(
                        new IllegalArgumentException("Invalid input"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Invalid input", response.getBody().get("error"));
        assertNotNull(response.getBody().get("timestamp"));
    }
}
