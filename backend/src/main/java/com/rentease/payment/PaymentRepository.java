package com.rentease.payment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {
    List<Payment> findByOrganizationIdOrderByPaymentDateDescCreatedAtDesc(UUID organizationId);

    List<Payment> findByOrganizationIdAndResidentIdOrderByPaymentDateDescCreatedAtDesc(
            UUID organizationId,
            UUID residentId
    );

    Optional<Payment> findByIdAndOrganizationId(UUID id, UUID organizationId);

    long countByOrganizationId(UUID organizationId);
}
