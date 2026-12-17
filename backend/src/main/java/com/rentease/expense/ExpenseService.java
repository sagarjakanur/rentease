package com.rentease.expense;

import com.rentease.common.audit.AuditService;
import com.rentease.common.exception.ResourceNotFoundException;
import com.rentease.expense.dto.CreateExpenseRequest;
import com.rentease.expense.dto.ExpenseResponse;
import com.rentease.property.Property;
import com.rentease.property.PropertyRepository;
import com.rentease.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Tracks property and organization operating expenses.
 */
@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final PropertyRepository propertyRepository;
    private final AuditService auditService;

    public ExpenseService(
            ExpenseRepository expenseRepository,
            PropertyRepository propertyRepository,
            AuditService auditService
    ) {
        this.expenseRepository = expenseRepository;
        this.propertyRepository = propertyRepository;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> listExpenses() {
        UUID orgId = TenantContext.requireOrganizationId();
        Map<UUID, String> propertyNames = propertyRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId)
                .stream().collect(Collectors.toMap(Property::getId, Property::getName));

        return expenseRepository.findByOrganizationIdOrderByExpenseDateDescCreatedAtDesc(orgId)
                .stream()
                .map(e -> new ExpenseResponse(
                        e.getId(),
                        e.getPropertyId(),
                        e.getPropertyId() != null ? propertyNames.getOrDefault(e.getPropertyId(), "Property") : "All Properties",
                        e.getCategory(),
                        e.getAmount(),
                        e.getExpenseDate(),
                        e.getDescription()
                ))
                .toList();
    }

    @Transactional
    public ExpenseResponse createExpense(CreateExpenseRequest request) {
        UUID orgId = TenantContext.requireOrganizationId();
        UUID userId = TenantContext.requireUserId();

        String propertyName = "All Properties";
        if (request.propertyId() != null) {
            Property prop = propertyRepository.findByIdAndOrganizationId(request.propertyId(), orgId)
                    .orElseThrow(() -> new ResourceNotFoundException("Property not found"));
            propertyName = prop.getName();
        }

        Expense saved = expenseRepository.save(new Expense(
                orgId,
                request.propertyId(),
                request.category(),
                request.amount().setScale(2, RoundingMode.HALF_UP),
                request.expenseDate(),
                request.description().trim(),
                userId
        ));

        auditService.record("EXPENSE_RECORDED", "EXPENSE", saved.getId(),
                "Recorded " + saved.getCategory() + " expense of " + saved.getAmount());

        return new ExpenseResponse(
                saved.getId(),
                saved.getPropertyId(),
                propertyName,
                saved.getCategory(),
                saved.getAmount(),
                saved.getExpenseDate(),
                saved.getDescription()
        );
    }
}
