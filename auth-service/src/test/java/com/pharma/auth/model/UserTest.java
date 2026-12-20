package com.pharma.auth.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UserTest {

    @Test
    void userHasExpectedDefaultsAndSupportsFieldUpdates() {
        User user = new User();

        assertThat(user.isEnabled()).isTrue();
        assertThat(user.getCreatedAt()).isNotNull();

        user.setUsername("tester");
        user.setEmail("tester@example.com");
        user.setPassword("encoded");
        user.setRole(User.Role.PHARMACIST);

        assertThat(user.getUsername()).isEqualTo("tester");
        assertThat(user.getEmail()).isEqualTo("tester@example.com");
        assertThat(user.getPassword()).isEqualTo("encoded");
        assertThat(user.getRole()).isEqualTo(User.Role.PHARMACIST);
    }
}
