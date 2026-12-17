package com.rentease.expense.dto;

import com.rentease.expense.ExpenseCategory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ExpenseResponse(
        UUID id,
        UUID propertyId,
        String propertyName,
        ExpenseCategory category,
        BigDecimal amount,
        LocalDate expenseDate,
        String description
) {
}
