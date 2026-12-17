package com.rentease.organization.dto;

import com.rentease.organization.OrganizationRole;

import java.util.UUID;

public record StaffMemberResponse(
        UUID memberId,
        UUID userId,
        String fullName,
        String email,
        String phone,
        OrganizationRole role,
        boolean active
) {
}
