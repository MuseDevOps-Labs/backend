package com.pharma.auth.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handlesBadCredentials() {
        var result = handler.handleBadCredentials(
                new BadCredentialsException("Incorrect password"));

        assertThat(result).containsEntry("message", "Invalid username or password");
    }

    @Test
    void handlesIllegalArgument() {
        var result = handler.handleIllegalArgument(
                new IllegalArgumentException("Username already taken"));

        assertThat(result).containsEntry("message", "Username already taken");
    }
}
