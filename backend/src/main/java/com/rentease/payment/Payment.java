package com.rentease.payment;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Verified rent payment record linked to a monthly rent invoice.
 */
@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "rent_invoice_id", nullable = false)
    private UUID rentInvoiceId;

    @Column(name = "resident_id", nullable = false)
    private UUID residentId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, length = 20)
    private PaymentMethod paymentMethod;

    @Column(name = "reference_number", length = 100)
    private String referenceNumber;

    @Column(name = "receipt_number", nullable = false, length = 50)
    private String receiptNumber;

    @Column(name = "payment_date", nullable = false)
    private LocalDate paymentDate;

    @Column(name = "verified_by_user_id", nullable = false)
    private UUID verifiedByUserId;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Payment() {
    }

    public Payment(
            UUID organizationId,
            UUID rentInvoiceId,
            UUID residentId,
            BigDecimal amount,
            PaymentMethod paymentMethod,
            String referenceNumber,
            String receiptNumber,
            LocalDate paymentDate,
            UUID verifiedByUserId,
            String notes
    ) {
        this.organizationId = organizationId;
        this.rentInvoiceId = rentInvoiceId;
        this.residentId = residentId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.referenceNumber = referenceNumber;
        this.receiptNumber = receiptNumber;
        this.paymentDate = paymentDate;
        this.verifiedByUserId = verifiedByUserId;
        this.notes = notes;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public UUID getRentInvoiceId() {
        return rentInvoiceId;
    }

    public UUID getResidentId() {
        return residentId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public String getReferenceNumber() {
        return referenceNumber;
    }

    public String getReceiptNumber() {
        return receiptNumber;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public UUID getVerifiedByUserId() {
        return verifiedByUserId;
    }

    public String getNotes() {
        return notes;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
