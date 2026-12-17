package com.rentease.rent.dto;

import java.util.List;

public record GenerateRentInvoicesResult(
        String billingMonth,
        int createdCount,
        int skippedCount,
        List<RentInvoiceResponse> invoices
) {
}
