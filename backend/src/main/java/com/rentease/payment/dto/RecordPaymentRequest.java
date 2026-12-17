package com.rentease.payment.dto;

import com.rentease.payment.PaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record RecordPaymentRequest(
        @NotNull(message = "Rent invoice is required")
        UUID rentInvoiceId,

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Payment amount must be greater than zero")
        BigDecimal amount,

        @NotNull(message = "Payment method is required")
        PaymentMethod paymentMethod,

        @Size(max = 100)
        String referenceNumber,

        @NotNull(message = "Payment date is required")
        LocalDate paymentDate,

        @Size(max = 500)
        String notes
) {
}
