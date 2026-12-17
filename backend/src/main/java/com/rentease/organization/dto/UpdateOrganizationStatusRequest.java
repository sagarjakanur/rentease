package com.rentease.organization.dto;

import com.rentease.organization.OrganizationStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateOrganizationStatusRequest(
        @NotNull(message = "Status is required")
        OrganizationStatus status
) {
}
