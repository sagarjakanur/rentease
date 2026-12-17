package com.rentease.maintenance.dto;

import com.rentease.maintenance.MaintenanceStatus;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record UpdateMaintenanceStatusRequest(
        @NotNull(message = "Status is required")
        MaintenanceStatus status,
        UUID assignedToUserId
) {
}
