package com.project.hospitalmanagementsystem.security;

import com.project.hospitalmanagementsystem.entity.User;
import com.project.hospitalmanagementsystem.entity.type.RoleType;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class AuthUtilTest {

    private AuthUtil authUtil;

    @BeforeEach
    void setUp() {
        authUtil = new AuthUtil();
        ReflectionTestUtils.setField(authUtil, "jwtSecretKey", "test-secret-key-that-is-at-least-32-characters-long");
    }

    @Test
    void generatesAndParsesUsernameFromToken() {
        User user = User.builder()
                .id(1L)
                .username("alice")
                .password("encoded")
                .roles(Set.of(RoleType.PATIENT))
                .build();

        String token = authUtil.generateAccessToken(user);

        assertNotNull(token);
        assertEquals("alice", authUtil.getUserNameFromToken(token));
    }

    @Test
    void throwsJwtExceptionForMalformedToken() {
        assertThrows(JwtException.class, () -> authUtil.getUserNameFromToken("not-a-valid-jwt"));
    }
}
