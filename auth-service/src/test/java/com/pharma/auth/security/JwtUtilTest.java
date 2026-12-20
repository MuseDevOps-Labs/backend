package com.pharma.auth.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class JwtUtilTest {

    private static final String SECRET =
            "test-secret-key-must-be-at-least-32-characters-long";

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "jwtSecret", SECRET);
        ReflectionTestUtils.setField(jwtUtil, "jwtExpirationMs", 86400000L);
    }

    @Test
    void generatesAndReadsTokenClaims() {
        String token = jwtUtil.generateToken("tester", "ADMIN");

        assertThat(jwtUtil.validateToken(token)).isTrue();
        assertThat(jwtUtil.getUsernameFromToken(token)).isEqualTo("tester");
        assertThat(jwtUtil.getRoleFromToken(token)).isEqualTo("ADMIN");
    }

    @Test
    void rejectsMalformedToken() {
        assertThat(jwtUtil.validateToken("not-a-valid-jwt")).isFalse();
    }

    @Test
    void rejectsExpiredToken() {
        ReflectionTestUtils.setField(jwtUtil, "jwtExpirationMs", -1000L);

        String token = jwtUtil.generateToken("tester", "ADMIN");

        assertThat(jwtUtil.validateToken(token)).isFalse();
    }

    @Test
    void rejectsTokenSignedWithAnotherSecret() {
        JwtUtil otherUtil = new JwtUtil();
        ReflectionTestUtils.setField(
                otherUtil, "jwtSecret", "another-secret-key-at-least-32-characters-long");
        ReflectionTestUtils.setField(otherUtil, "jwtExpirationMs", 86400000L);

        String token = otherUtil.generateToken("tester", "ADMIN");

        assertThat(jwtUtil.validateToken(token)).isFalse();
    }

    @Test
    void returnsConfiguredExpiration() {
        assertThat(jwtUtil.getExpirationMs()).isEqualTo(86400000L);
    }
}
