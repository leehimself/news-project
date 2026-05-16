package com.news.recommend.utils;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", "test-secret-key-2024");
        ReflectionTestUtils.setField(jwtUtil, "expiration", 86400000L);
    }

    @Test
    void shouldGenerateTokenWithUserIdAndUsername() {
        String token = jwtUtil.generateToken(1L, "testUser");

        assertNotNull(token);
        assertTrue(token.split("\\.").length == 3);
    }

    @Test
    void shouldValidateGeneratedToken() {
        String token = jwtUtil.generateToken(1L, "testUser");

        assertTrue(jwtUtil.validateToken(token));
    }

    @Test
    void shouldRejectTamperedToken() {
        String token = jwtUtil.generateToken(1L, "testUser");
        String tamperedToken = token.substring(0, token.length() - 5) + "xxxxx";

        assertFalse(jwtUtil.validateToken(tamperedToken));
    }

    @Test
    void shouldRejectEmptyToken() {
        assertFalse(jwtUtil.validateToken(""));
    }

    @Test
    void shouldExtractUserIdAfterVerification() {
        String token = jwtUtil.generateToken(42L, "testUser");

        Long userId = jwtUtil.getUserId(token);

        assertEquals(42L, userId);
    }

    @Test
    void shouldExtractUsernameAfterVerification() {
        String token = jwtUtil.generateToken(1L, "helloWorld");

        String username = jwtUtil.getUsername(token);

        assertEquals("helloWorld", username);
    }

    @Test
    void shouldFailOnInvalidTokenForGetUserId() {
        assertThrows(Exception.class, () -> jwtUtil.getUserId("invalid.token.here"));
    }

    @Test
    void shouldEncryptPasswordWithBCrypt() {
        String hash = jwtUtil.encryptPassword("myPassword123");

        assertNotNull(hash);
        assertTrue(hash.startsWith("$2a$"));
    }

    @Test
    void shouldVerifyBCryptPassword() {
        String hash = jwtUtil.encryptPassword("myPassword123");

        assertTrue(jwtUtil.checkPassword("myPassword123", hash));
        assertFalse(jwtUtil.checkPassword("wrongPassword", hash));
    }

    @Test
    void shouldRejectNullPassword() {
        assertFalse(jwtUtil.checkPassword("anything", null));
    }

    @Test
    void shouldGenerateUniqueHashesForSamePassword() {
        String hash1 = jwtUtil.encryptPassword("samePassword");
        String hash2 = jwtUtil.encryptPassword("samePassword");

        assertNotEquals(hash1, hash2);
        assertTrue(jwtUtil.checkPassword("samePassword", hash1));
        assertTrue(jwtUtil.checkPassword("samePassword", hash2));
    }
}
