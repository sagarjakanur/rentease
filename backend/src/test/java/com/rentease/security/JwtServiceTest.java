package com.rentease.security;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceTest {

    private static final String TEST_SECRET = "test-only-rentease-jwt-signing-key-minimum-32-bytes-long";

    @Test
    void generatesAndParsesValidTokenClaims() {
        JwtService jwtService = new JwtService(TEST_SECRET, 60000);
        UUID userId = UUID.randomUUID();
        UUID orgId = UUID.randomUUID();

        AuthenticatedUser user = new AuthenticatedUser(userId, orgId, "owner@pg.in", "OWNER", false);
        String token = jwtService.generateToken(user);
        AuthenticatedUser parsed = jwtService.parseToken(token);

        assertEquals(userId, parsed.userId());
        assertEquals(orgId, parsed.organizationId());
        assertEquals("owner@pg.in", parsed.email());
        assertEquals("OWNER", parsed.role());
    }

    @Test
    void rejectsTamperedToken() {
        JwtService jwtService = new JwtService(TEST_SECRET, 60000);
        AuthenticatedUser user = new AuthenticatedUser(UUID.randomUUID(), UUID.randomUUID(), "a@b.com", "OWNER", false);
        String token = jwtService.generateToken(user) + "tamper";

        assertThrows(JwtException.class, () -> jwtService.parseToken(token));
    }

    @Test
    void rejectsWeakSecretUnder32Bytes() {
        assertThrows(IllegalStateException.class, () -> new JwtService("too-short-secret", 60000));
    }
}
