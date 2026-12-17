package com.rentease.property.dto;

import com.rentease.property.PropertyType;

import java.util.UUID;

public record PropertyResponse(
        UUID id,
        String name,
        String address,
        String city,
        PropertyType propertyType,
        boolean active
) {
}
