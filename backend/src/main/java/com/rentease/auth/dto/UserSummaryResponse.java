package com.rentease.auth.dto;

import java.util.UUID;

/**
 * Public-safe summary of the authenticated user and active organization.
 */
public record UserSummaryResponse(
        UUID id,
        String fullName,
        String email,
        String phone,
        String role,
        UUID organizationId,
        String organizationName
) {
}
