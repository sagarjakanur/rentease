package com.rentease.dashboard.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record DashboardSummaryResponse(
        long totalBeds,
        long occupiedBeds,
        long availableBeds,
        long openComplaints,
        String currentMonth,
        BigDecimal currentMonthBilled,
        BigDecimal currentMonthCollected,
        int collectionPercentage,
        BigDecimal totalPendingRent,
        List<PendingPaymentSummary> pendingPayments
) {
    public record PendingPaymentSummary(
            UUID invoiceId,
            UUID residentId,
            String residentName,
            String roomNumber,
            String billingMonth,
            BigDecimal balanceDue
    ) {
    }
}
