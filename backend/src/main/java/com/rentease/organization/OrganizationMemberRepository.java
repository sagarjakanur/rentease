package com.rentease.organization;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrganizationMemberRepository extends JpaRepository<OrganizationMember, UUID> {
    Optional<OrganizationMember> findFirstByUserIdAndActiveTrueOrderByCreatedAtAsc(UUID userId);

    List<OrganizationMember> findByOrganizationIdAndRoleInOrderByCreatedAtAsc(
            UUID organizationId,
            Collection<OrganizationRole> roles
    );

    Optional<OrganizationMember> findByIdAndOrganizationId(UUID id, UUID organizationId);
}
