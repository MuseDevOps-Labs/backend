package com.pharma.auth.controller;

import com.pharma.auth.dto.LoginRequest;
import com.pharma.auth.dto.LoginResponse;
import com.pharma.auth.dto.RegisterRequest;
import com.pharma.auth.model.User;
import com.pharma.auth.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class AuthControllerTest {

    private final AuthService authService = mock(AuthService.class);
    private final AuthController controller = new AuthController(authService);

    @Test
    void loginReturnsServiceResponse() {
        LoginRequest request = new LoginRequest();
        LoginResponse response = new LoginResponse("token", "tester", "ADMIN", 1000L);
        when(authService.login(request)).thenReturn(response);

        var result = controller.login(request);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isSameAs(response);
    }

    @Test
    void registerReturnsCreatedUser() {
        RegisterRequest request = new RegisterRequest();
        User user = new User();
        user.setUsername("tester");
        when(authService.register(request)).thenReturn(user);

        var result = controller.register(request);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isSameAs(user);
    }

    @Test
    void validateReturnsTokenValidity() {
        when(authService.validateToken("token")).thenReturn(true);

        var result = controller.validate("token");

        assertThat(result.getBody()).isEqualTo(Map.of("valid", true));
    }

    @Test
    void healthReturnsServiceStatus() {
        var result = controller.health();

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody())
                .containsEntry("status", "UP")
                .containsEntry("service", "auth-service");
    }
}
