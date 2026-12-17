package com.rentease.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

/**
 * Issues and verifies stateless HMAC-SHA256 JWT tokens.
 */
@Service
public class JwtService {

    private final SecretKey signingKey;
    private final long expirationMs;

    public JwtService(
            @Value("${rentease.security.jwt-secret:}") String jwtSecret,
            @Value("${rentease.security.jwt-expiration-ms:86400000}") long expirationMs
    ) {
        if (jwtSecret == null || jwtSecret.isBlank()) {
            throw new IllegalStateException("JWT_SECRET must be configured before starting RentEase");
        }
        byte[] keyBytes = jwtSecret.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            throw new IllegalStateException("JWT_SECRET must be at least 32 bytes for HS256");
        }
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        this.expirationMs = expirationMs;
    }

    public String generateToken(AuthenticatedUser user) {
        Date now = new Date();
        Date expiresAt = new Date(now.getTime() + expirationMs);

        var builder = Jwts.builder()
                .subject(user.userId().toString())
                .claim("email", user.email())
                .claim("role", user.role())
                .claim("platformAdmin", user.platformAdmin())
                .issuedAt(now)
                .expiration(expiresAt)
                .signWith(signingKey);

        if (user.organizationId() != null) {
            builder.claim("orgId", user.organizationId().toString());
        }

        return builder.compact();
    }

    public AuthenticatedUser parseToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        UUID userId = UUID.fromString(claims.getSubject());
        String orgClaim = claims.get("orgId", String.class);
        UUID organizationId = orgClaim != null && !orgClaim.isBlank() ? UUID.fromString(orgClaim) : null;
        String email = claims.get("email", String.class);
        String role = claims.get("role", String.class);
        Boolean platformAdmin = claims.get("platformAdmin", Boolean.class);

        if (role == null || role.isBlank()) {
            throw new JwtException("Missing role claim");
        }

        return new AuthenticatedUser(
                userId,
                organizationId,
                email,
                role,
                Boolean.TRUE.equals(platformAdmin)
        );
    }
}
