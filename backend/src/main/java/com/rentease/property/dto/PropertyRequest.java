package com.rentease.property.dto;

import com.rentease.property.PropertyType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PropertyRequest(
        @NotBlank(message = "Property name is required")
        @Size(max = 150)
        String name,

        @NotBlank(message = "Address is required")
        String address,

        @NotBlank(message = "City is required")
        @Size(max = 80)
        String city,

        @NotNull(message = "Property type is required")
        PropertyType propertyType
) {
}
