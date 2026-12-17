package com.rentease.organization.dto;

import com.rentease.organization.OrganizationStatus;

import java.util.UUID;

public record OrganizationSettingsResponse(
        UUID id,
        String name,
        String slug,
        String phone,
        String email,
        String upiId,
        String upiPayeeName,
        OrganizationStatus status
) {
}
