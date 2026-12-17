package com.rentease.rent;

import com.rentease.common.entity.BaseAuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Monthly rent obligation linked to an allocation and resident.
 */
@Entity
@Table(name = "rent_invoices")
public class RentInvoice extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "allocation_id", nullable = false)
    private UUID allocationId;

    @Column(name = "resident_id", nullable = false)
    private UUID residentId;

    @Column(name = "billing_month", nullable = false, length = 7)
    private String billingMonth;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "amount_due", nullable = false, precision = 12, scale = 2)
    private BigDecimal amountDue;

    @Column(name = "amount_paid", nullable = false, precision = 12, scale = 2)
    private BigDecimal amountPaid = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InvoiceStatus status = InvoiceStatus.PENDING;

    protected RentInvoice() {
    }

    public RentInvoice(
            UUID organizationId,
            UUID allocationId,
            UUID residentId,
            String billingMonth,
            LocalDate dueDate,
            BigDecimal amountDue
    ) {
        this.organizationId = organizationId;
        this.allocationId = allocationId;
        this.residentId = residentId;
        this.billingMonth = billingMonth;
        this.dueDate = dueDate;
        this.amountDue = amountDue;
        this.amountPaid = BigDecimal.ZERO;
        this.status = InvoiceStatus.PENDING;
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public UUID getAllocationId() {
        return allocationId;
    }

    public UUID getResidentId() {
        return residentId;
    }

    public String getBillingMonth() {
        return billingMonth;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public BigDecimal getAmountDue() {
        return amountDue;
    }

    public BigDecimal getAmountPaid() {
        return amountPaid;
    }

    public InvoiceStatus getStatus() {
        return status;
    }

    public void setAmountPaid(BigDecimal amountPaid) {
        this.amountPaid = amountPaid;
    }

    public void setStatus(InvoiceStatus status) {
        this.status = status;
    }
}
