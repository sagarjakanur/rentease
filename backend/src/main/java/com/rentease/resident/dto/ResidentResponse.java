package com.rentease.resident.dto;

import com.rentease.resident.ResidentStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ResidentResponse(
        UUID id,
        String fullName,
        String phone,
        String email,
        String emergencyContact,
        String idProofType,
        String idProofReference,
        ResidentStatus status,
        boolean hasPortalLogin,
        UUID activeAllocationId,
        UUID activeBedId,
        String propertyName,
        String roomNumber,
        String bedCode,
        BigDecimal monthlyRent,
        BigDecimal securityDeposit,
        LocalDate checkInDate,
        LocalDate noticeDate,
        LocalDate expectedCheckoutDate,
        BigDecimal lastRefundAmount,
        LocalDate lastCheckOutDate
) {
}
