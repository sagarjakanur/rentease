package com.rentease.security;

import java.util.UUID;

/**
 * Authenticated principal extracted from a verified JWT token.
 */
public record AuthenticatedUser(
        UUID userId,
        UUID organizationId,
        String email,
        String role,
        boolean platformAdmin
) {
}
