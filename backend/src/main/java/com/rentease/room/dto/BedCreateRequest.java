package com.rentease.room.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BedCreateRequest(
        @NotBlank(message = "Bed code is required")
        @Size(max = 20)
        String bedCode
) {
}
