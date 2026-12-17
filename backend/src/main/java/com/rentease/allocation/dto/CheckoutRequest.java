package com.rentease.allocation.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CheckoutRequest(
        @NotNull(message = "Check-out date is required")
        LocalDate checkOutDate,

        @DecimalMin(value = "0.00", message = "Deduction amount cannot be negative")
        BigDecimal deductionAmount,

        @Size(max = 500)
        String settlementNotes
) {
    public CheckoutRequest(LocalDate checkOutDate) {
        this(checkOutDate, BigDecimal.ZERO, null);
    }
}
