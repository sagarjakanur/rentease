package com.rentease.allocation.dto;

import com.rentease.allocation.AllocationStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record AllocationResponse(
        UUID id,
        UUID residentId,
        String residentName,
        UUID propertyId,
        String propertyName,
        UUID roomId,
        String roomNumber,
        UUID bedId,
        String bedCode,
        BigDecimal monthlyRent,
        BigDecimal securityDeposit,
        LocalDate checkInDate,
        LocalDate noticeDate,
        LocalDate expectedCheckoutDate,
        LocalDate checkOutDate,
        BigDecimal deductionAmount,
        BigDecimal refundAmount,
        String settlementNotes,
        AllocationStatus status
) {
}
