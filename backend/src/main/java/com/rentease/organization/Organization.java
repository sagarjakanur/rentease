package com.rentease.organization;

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
 * Multi-tenant PG or hostel business entity.
 */
@Entity
@Table(name = "organizations")
public class Organization extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, unique = true, length = 100)
    private String slug;

    @Column(length = 20)
    private String phone;

    @Column(length = 150)
    private String email;

    @Column(name = "upi_id", length = 100)
    private String upiId;

    @Column(name = "upi_payee_name", length = 150)
    private String upiPayeeName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrganizationStatus status = OrganizationStatus.ACTIVE;

    protected Organization() {
    }

    public Organization(String name, String slug, String phone, String email) {
        this.name = name;
        this.slug = slug;
        this.phone = phone;
        this.email = email;
        this.status = OrganizationStatus.ACTIVE;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getSlug() {
        return slug;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getUpiId() {
        return upiId;
    }

    public String getUpiPayeeName() {
        return upiPayeeName;
    }

    public OrganizationStatus getStatus() {
        return status;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setUpiId(String upiId) {
        this.upiId = upiId;
    }

    public void setUpiPayeeName(String upiPayeeName) {
        this.upiPayeeName = upiPayeeName;
    }

    public void setStatus(OrganizationStatus status) {
        this.status = status;
    }
}
