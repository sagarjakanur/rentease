package com.rentease.allocation;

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
 * Assignment of a resident to a specific bed with agreed rent, deposit, notice, and checkout settlement.
 */
@Entity
@Table(name = "allocations")
public class Allocation extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "property_id", nullable = false)
    private UUID propertyId;

    @Column(name = "room_id", nullable = false)
    private UUID roomId;

    @Column(name = "bed_id", nullable = false)
    private UUID bedId;

    @Column(name = "resident_id", nullable = false)
    private UUID residentId;

    @Column(name = "monthly_rent", nullable = false, precision = 12, scale = 2)
    private BigDecimal monthlyRent;

    @Column(name = "security_deposit", nullable = false, precision = 12, scale = 2)
    private BigDecimal securityDeposit;

    @Column(name = "check_in_date", nullable = false)
    private LocalDate checkInDate;

    @Column(name = "notice_date")
    private LocalDate noticeDate;

    @Column(name = "expected_checkout_date")
    private LocalDate expectedCheckoutDate;

    @Column(name = "check_out_date")
    private LocalDate checkOutDate;

    @Column(name = "deduction_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal deductionAmount = BigDecimal.ZERO;

    @Column(name = "refund_amount", precision = 12, scale = 2)
    private BigDecimal refundAmount;

    @Column(name = "settlement_notes", columnDefinition = "TEXT")
    private String settlementNotes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AllocationStatus status = AllocationStatus.ACTIVE;

    protected Allocation() {
    }

    public Allocation(
            UUID organizationId,
            UUID propertyId,
            UUID roomId,
            UUID bedId,
            UUID residentId,
            BigDecimal monthlyRent,
            BigDecimal securityDeposit,
            LocalDate checkInDate
    ) {
        this.organizationId = organizationId;
        this.propertyId = propertyId;
        this.roomId = roomId;
        this.bedId = bedId;
        this.residentId = residentId;
        this.monthlyRent = monthlyRent;
        this.securityDeposit = securityDeposit;
        this.checkInDate = checkInDate;
        this.deductionAmount = BigDecimal.ZERO;
        this.status = AllocationStatus.ACTIVE;
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public UUID getPropertyId() {
        return propertyId;
    }

    public UUID getRoomId() {
        return roomId;
    }

    public UUID getBedId() {
        return bedId;
    }

    public UUID getResidentId() {
        return residentId;
    }

    public BigDecimal getMonthlyRent() {
        return monthlyRent;
    }

    public BigDecimal getSecurityDeposit() {
        return securityDeposit;
    }

    public LocalDate getCheckInDate() {
        return checkInDate;
    }

    public LocalDate getNoticeDate() {
        return noticeDate;
    }

    public LocalDate getExpectedCheckoutDate() {
        return expectedCheckoutDate;
    }

    public LocalDate getCheckOutDate() {
        return checkOutDate;
    }

    public BigDecimal getDeductionAmount() {
        return deductionAmount;
    }

    public BigDecimal getRefundAmount() {
        return refundAmount;
    }

    public String getSettlementNotes() {
        return settlementNotes;
    }

    public AllocationStatus getStatus() {
        return status;
    }

    public void setNoticeDate(LocalDate noticeDate) {
        this.noticeDate = noticeDate;
    }

    public void setExpectedCheckoutDate(LocalDate expectedCheckoutDate) {
        this.expectedCheckoutDate = expectedCheckoutDate;
    }

    public void setCheckOutDate(LocalDate checkOutDate) {
        this.checkOutDate = checkOutDate;
    }

    public void setDeductionAmount(BigDecimal deductionAmount) {
        this.deductionAmount = deductionAmount;
    }

    public void setRefundAmount(BigDecimal refundAmount) {
        this.refundAmount = refundAmount;
    }

    public void setSettlementNotes(String settlementNotes) {
        this.settlementNotes = settlementNotes;
    }

    public void setStatus(AllocationStatus status) {
        this.status = status;
    }
}
