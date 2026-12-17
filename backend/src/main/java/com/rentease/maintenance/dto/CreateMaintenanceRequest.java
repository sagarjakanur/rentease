package com.rentease.maintenance.dto;

import com.rentease.maintenance.MaintenancePriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateMaintenanceRequest(
        UUID propertyId,
        UUID roomId,
        UUID residentId,

        @NotBlank(message = "Title is required")
        @Size(max = 150)
        String title,

        @NotBlank(message = "Description is required")
        @Size(max = 1000)
        String description,

        @NotNull(message = "Priority is required")
        MaintenancePriority priority
) {
}
