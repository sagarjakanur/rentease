package com.rentease.allocation.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record NoticeRequest(
        @NotNull(message = "Expected checkout date is required")
        LocalDate expectedCheckoutDate
) {
}
