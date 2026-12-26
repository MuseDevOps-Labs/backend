package com.pharma.auth.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import static org.assertj.core.api.Assertions.assertThat;

class AuthConfigurationTest {

    private final SecurityConfig config = new SecurityConfig();

    @Test
    void passwordEncoderHashesAndMatchesPassword() {
        PasswordEncoder encoder = config.passwordEncoder();

        String encoded = encoder.encode("test-password");

        assertThat(encoded).isNotEqualTo("test-password");
        assertThat(encoder.matches("test-password", encoded)).isTrue();
        assertThat(encoder.matches("wrong-password", encoded)).isFalse();
    }

    @Test
    void corsConfigurationAllowsConfiguredMethodsAndHeaders() {
        CorsConfigurationSource source = config.corsConfigurationSource();
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/auth/login");

        CorsConfiguration cors = source.getCorsConfiguration(request);

        assertThat(cors).isNotNull();
        assertThat(cors.getAllowedOriginPatterns()).contains("*");
        assertThat(cors.getAllowedMethods())
                .contains("GET", "POST", "PUT", "DELETE", "OPTIONS");
        assertThat(cors.getAllowedHeaders()).contains("*");
        assertThat(cors.getAllowCredentials()).isTrue();
    }
}
