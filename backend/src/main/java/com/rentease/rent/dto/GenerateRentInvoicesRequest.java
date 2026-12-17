package com.rentease.rent.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

public record GenerateRentInvoicesRequest(
        @NotBlank(message = "Billing month is required")
        @Pattern(regexp = "^\\d{4}-\\d{2}$", message = "Billing month must be in YYYY-MM format")
        String billingMonth,

        @NotNull(message = "Due date is required")
        LocalDate dueDate
) {
}
