package com.rentease.room.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record RoomRequest(
        @NotNull(message = "Property is required")
        UUID propertyId,

        @NotBlank(message = "Room number is required")
        @Size(max = 30)
        String roomNumber,

        int floor,

        @Min(value = 1, message = "Sharing capacity must be at least 1")
        int sharingCapacity,

        @NotNull(message = "Base rent is required")
        @DecimalMin(value = "0.00", message = "Base rent cannot be negative")
        BigDecimal baseRent,

        boolean autoCreateBeds
) {
}
