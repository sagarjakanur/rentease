package com.rentease.room.dto;

import com.rentease.room.BedStatus;

import java.util.UUID;

public record BedResponse(
        UUID id,
        UUID roomId,
        String bedCode,
        BedStatus status
) {
}
