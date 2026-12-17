package com.rentease.room.dto;

import com.rentease.room.BedStatus;
import jakarta.validation.constraints.NotNull;

public record BedStatusUpdateRequest(
        @NotNull(message = "Bed status is required")
        BedStatus status
) {
}
