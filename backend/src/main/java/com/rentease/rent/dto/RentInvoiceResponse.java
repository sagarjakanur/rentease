package com.rentease.rent.dto;

import com.rentease.rent.InvoiceStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record RentInvoiceResponse(
        UUID id,
        UUID allocationId,
        UUID residentId,
        String residentName,
        String residentPhone,
        String propertyName,
        String roomNumber,
        String bedCode,
        String billingMonth,
        LocalDate dueDate,
        BigDecimal amountDue,
        BigDecimal amountPaid,
        BigDecimal balanceDue,
        InvoiceStatus status,
        String organizationUpiId,
        String organizationUpiPayeeName
) {
}
