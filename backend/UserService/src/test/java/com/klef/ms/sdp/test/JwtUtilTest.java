package com.klef.ms.sdp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.klef.ms.sdp.security.JwtUtil;

public class JwtUtilTest {

    private JwtUtil jwtUtil;
    private final String secret = "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970";
    private final long expiration = 86400000L;

    @BeforeEach
    void setUp() {
        System.out.println("*** Setting Up JwtUtil Test ***");
        jwtUtil = new JwtUtil(secret, expiration);
    }

    @Test
    void testcase1_GenerateTokenNotNull() {
        String token = jwtUtil.generateToken(1L, "user@urbanride.local", "PASSENGER");
        assertNotNull(token);
        assertFalse(token.isBlank());
        System.out.println("TC-1 Passed: Generated JWT token is valid and non-blank");
    }

    @Test
    void testcase2_ExtractUsernameFromToken() {
        String email = "testdriver@urbanride.local";
        String token = jwtUtil.generateToken(2L, email, "DRIVER");

        String extractedUsername = jwtUtil.extractUsername(token);
        assertEquals(email, extractedUsername);
        System.out.println("TC-2 Passed: Extracted username matches subject email");
    }

    @Test
    void testcase3_TokenWithAdminRole() {
        String token = jwtUtil.generateToken(3L, "admin@urbanride.local", "ROLE_ADMIN");
        assertNotNull(token);
        assertEquals("admin@urbanride.local", jwtUtil.extractUsername(token));
        System.out.println("TC-3 Passed: Token generation with ROLE_ADMIN prefix works");
    }

    @Test
    void testcase4_InvalidTokenThrowsException() {
        String malformedToken = "invalid.token.here";
        assertThrows(Exception.class, () -> jwtUtil.extractUsername(malformedToken));
        System.out.println("TC-4 Passed: Malformed token correctly throws parsing exception");
    }
}
