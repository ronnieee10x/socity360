package com.society360.security;

import com.society360.domain.auth.Role;
import com.society360.domain.auth.UserAccount;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenProviderTest {

    @Test
    void constructorFailsWhenSecretIsMissingOrBlank() {
        assertThrows(IllegalStateException.class,
                () -> new JwtTokenProvider("", 3600000L, 604800000L));
        assertThrows(IllegalStateException.class,
                () -> new JwtTokenProvider("   ", 3600000L, 604800000L));
        assertThrows(IllegalStateException.class,
                () -> new JwtTokenProvider(null, 3600000L, 604800000L));
    }

    @Test
    void constructorFailsWhenSecretIsNotValidBase64() {
        assertThrows(IllegalStateException.class,
                () -> new JwtTokenProvider("not-valid-base64!!!@@@", 3600000L, 604800000L));
    }

    @Test
    void constructorFailsWhenDecodedSecretIsFewerThan32Bytes() {
        String shortBase64 = Base64.getEncoder().encodeToString("too-short-31-bytes-secret-key!!".getBytes(StandardCharsets.UTF_8));
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> new JwtTokenProvider(shortBase64, 3600000L, 604800000L));
        assertTrue(ex.getMessage().contains("at least 32 bytes"));
    }

    @Test
    void constructorAcceptsValidBase64SecretWithAtLeast32Bytes() {
        String validSecret = Base64.getEncoder().encodeToString(new byte[48]);
        JwtTokenProvider provider = new JwtTokenProvider(validSecret, 3600000L, 604800000L);

        UserAccount user = new UserAccount(
                UUID.randomUUID(),
                "Test User",
                "user@example.com",
                "+919999999999",
                "hash",
                Role.FLAT_OWNER
        );
        user.setId(UUID.randomUUID());

        String token = provider.generateAccessToken(user);
        assertTrue(provider.validateToken(token));
        assertEquals(user.getId(), provider.getUserIdFromToken(token));
    }
}
