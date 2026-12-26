package com.pharma.auth.dto;

import com.pharma.auth.model.User;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AuthDtoTest {

    private final Validator validator =
            Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void loginRequestRequiresUsernameAndPassword() {
        LoginRequest request = new LoginRequest();

        assertThat(validator.validate(request)).hasSize(2);

        request.setUsername("tester");
        request.setPassword("password");

        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    void registerRequestValidatesRequiredFields() {
        RegisterRequest request = new RegisterRequest();

        assertThat(validator.validate(request)).isNotEmpty();

        request.setUsername("tester");
        request.setEmail("tester@example.com");
        request.setPassword("password123");

        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    void registerRequestDefaultsRoleToViewer() {
        RegisterRequest request = new RegisterRequest();

        assertThat(request.getRole()).isEqualTo(User.Role.VIEWER);
    }

    @Test
    void loginResponseDefaultsTokenTypeToBearer() {
        LoginResponse response =
                new LoginResponse("token", "tester", "ADMIN", 1000L);

        assertThat(response.getTokenType()).isEqualTo("Bearer");
        assertThat(response.getUsername()).isEqualTo("tester");
        assertThat(response.getRole()).isEqualTo("ADMIN");
    }
}
