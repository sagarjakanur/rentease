package com.rentease.room.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record RoomResponse(
        UUID id,
        UUID propertyId,
        String propertyName,
        String roomNumber,
        int floor,
        int sharingCapacity,
        BigDecimal baseRent,
        List<BedResponse> beds
) {
}
