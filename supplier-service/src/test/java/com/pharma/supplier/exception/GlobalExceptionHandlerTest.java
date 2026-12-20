package com.pharma.supplier.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler =
            new GlobalExceptionHandler();

    @Test
    void shouldHandleRuntimeExceptionAsNotFound() {
        var response = handler.handleRuntimeException(
                new RuntimeException("Supplier not found"));

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Supplier not found",
                response.getBody().get("error"));
        assertNotNull(response.getBody().get("timestamp"));
    }

    @Test
    void shouldHandleIllegalArgumentAsBadRequest() {
        var response = handler.handleIllegalArgument(
                new IllegalArgumentException("Invalid supplier"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Invalid supplier",
                response.getBody().get("error"));
        assertNotNull(response.getBody().get("timestamp"));
    }
}
