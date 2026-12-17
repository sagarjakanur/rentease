package com.rentease.resident;

import com.rentease.common.entity.BaseAuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

/**
 * PG or hostel resident scoped to an organization.
 */
@Entity
@Table(name = "residents")
public class Resident extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(nullable = false, length = 20)
    private String phone;

    @Column(length = 150)
    private String email;

    @Column(name = "emergency_contact", length = 100)
    private String emergencyContact;

    @Column(name = "id_proof_type", length = 40)
    private String idProofType;

    @Column(name = "id_proof_reference", length = 60)
    private String idProofReference;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ResidentStatus status = ResidentStatus.ACTIVE;

    protected Resident() {
    }

    public Resident(
            UUID organizationId,
            UUID userId,
            String fullName,
            String phone,
            String email,
            String emergencyContact,
            String idProofType,
            String idProofReference
    ) {
        this.organizationId = organizationId;
        this.userId = userId;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.emergencyContact = emergencyContact;
        this.idProofType = idProofType;
        this.idProofReference = idProofReference;
        this.status = ResidentStatus.ACTIVE;
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getEmergencyContact() {
        return emergencyContact;
    }

    public String getIdProofType() {
        return idProofType;
    }

    public String getIdProofReference() {
        return idProofReference;
    }

    public ResidentStatus getStatus() {
        return status;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public void setStatus(ResidentStatus status) {
        this.status = status;
    }
}
