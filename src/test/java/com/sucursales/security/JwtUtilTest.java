package com.sucursales.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        String secret = "c3VjdXJzYWxlcy1vcmRlbmVzLWNvbXByYS1zZWNyZXQta2V5LXZlcnktbG9uZy1mb3Itc2VjdXJpdHk=";
        jwtUtil = new JwtUtil(secret, 3600000L);
    }

    @Test
    void generateTokenReturnsNonNullToken() {
        String token = jwtUtil.generateToken("admin");
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void extractUsernameReturnsCorrectUsername() {
        String token = jwtUtil.generateToken("admin");
        String username = jwtUtil.extractUsername(token);
        assertEquals("admin", username);
    }

    @Test
    void isTokenValidReturnsTrueForValidToken() {
        String token = jwtUtil.generateToken("admin");
        assertTrue(jwtUtil.isTokenValid(token, "admin"));
    }

    @Test
    void isTokenValidReturnsFalseForWrongUsername() {
        String token = jwtUtil.generateToken("admin");
        assertFalse(jwtUtil.isTokenValid(token, "other-user"));
    }

    @Test
    void isTokenValidReturnsFalseForExpiredToken() throws InterruptedException {
        JwtUtil shortLivedJwt = new JwtUtil(
                "c3VjdXJzYWxlcy1vcmRlbmVzLWNvbXByYS1zZWNyZXQta2V5LXZlcnktbG9uZy1mb3Itc2VjdXJpdHk=",
                1L
        );
        String token = shortLivedJwt.generateToken("admin");
        Thread.sleep(50);
        assertFalse(shortLivedJwt.isTokenValid(token, "admin"));
    }

    @Test
    void invalidTokenThrowsException() {
        assertThrows(Exception.class, () -> jwtUtil.extractUsername("invalid-token"));
    }

    @Test
    void differentUsersGetDifferentTokens() {
        String token1 = jwtUtil.generateToken("admin");
        String token2 = jwtUtil.generateToken("user");
        assertFalse(token1.equals(token2));
    }
}
