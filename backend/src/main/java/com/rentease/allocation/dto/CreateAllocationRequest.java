package com.rentease.allocation.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreateAllocationRequest(
        @NotNull(message = "Resident is required")
        UUID residentId,

        @NotNull(message = "Bed is required")
        UUID bedId,

        @NotNull(message = "Monthly rent is required")
        @DecimalMin(value = "0.00", message = "Monthly rent cannot be negative")
        BigDecimal monthlyRent,

        @NotNull(message = "Security deposit is required")
        @DecimalMin(value = "0.00", message = "Security deposit cannot be negative")
        BigDecimal securityDeposit,

        @NotNull(message = "Check-in date is required")
        LocalDate checkInDate
) {
}
