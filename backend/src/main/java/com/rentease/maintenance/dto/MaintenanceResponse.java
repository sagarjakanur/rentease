package com.rentease.maintenance.dto;

import com.rentease.maintenance.MaintenancePriority;
import com.rentease.maintenance.MaintenanceStatus;

import java.time.Instant;
import java.util.UUID;

public record MaintenanceResponse(
        UUID id,
        UUID propertyId,
        String propertyName,
        UUID roomId,
        String roomNumber,
        UUID residentId,
        String residentName,
        String title,
        String description,
        MaintenancePriority priority,
        MaintenanceStatus status,
        UUID assignedToUserId,
        Instant resolvedAt,
        Instant createdAt
) {
}
