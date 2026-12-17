package com.rentease.rent;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RentInvoiceRepository extends JpaRepository<RentInvoice, UUID> {
    List<RentInvoice> findByOrganizationIdOrderByBillingMonthDescCreatedAtDesc(UUID organizationId);

    List<RentInvoice> findByOrganizationIdAndBillingMonthOrderByCreatedAtDesc(UUID organizationId, String billingMonth);

    List<RentInvoice> findByOrganizationIdAndResidentIdOrderByBillingMonthDesc(UUID organizationId, UUID residentId);

    Optional<RentInvoice> findByIdAndOrganizationId(UUID id, UUID organizationId);

    boolean existsByAllocationIdAndBillingMonth(UUID allocationId, String billingMonth);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM RentInvoice r WHERE r.id = :id AND r.organizationId = :orgId")
    Optional<RentInvoice> findByIdAndOrganizationIdForUpdate(@Param("id") UUID id, @Param("orgId") UUID orgId);
}
