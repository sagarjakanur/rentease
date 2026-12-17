package com.rentease.organization.dto;

import com.rentease.organization.OrganizationStatus;

import java.time.Instant;
import java.util.UUID;

public record AdminOrganizationResponse(
        UUID id,
        String name,
        String slug,
        String phone,
        String email,
        OrganizationStatus status,
        Instant createdAt
) {
}
