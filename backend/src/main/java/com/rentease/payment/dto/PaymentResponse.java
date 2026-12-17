package com.rentease.payment.dto;

import com.rentease.payment.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record PaymentResponse(
        UUID id,
        UUID rentInvoiceId,
        UUID residentId,
        String residentName,
        String billingMonth,
        BigDecimal amount,
        PaymentMethod paymentMethod,
        String referenceNumber,
        String receiptNumber,
        LocalDate paymentDate,
        String notes
) {
}
