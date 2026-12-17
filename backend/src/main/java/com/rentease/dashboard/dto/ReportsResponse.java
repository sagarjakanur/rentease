package com.rentease.dashboard.dto;

import java.math.BigDecimal;
import java.util.List;

public record ReportsResponse(
        BigDecimal totalCollectedAllTime,
        BigDecimal totalExpensesAllTime,
        BigDecimal netOperatingIncome,
        int occupancyRatePercent,
        List<MonthlyFinancialPoint> monthlySeries
) {
    public record MonthlyFinancialPoint(
            String month,
            BigDecimal collected,
            BigDecimal expenses
    ) {
    }
}
