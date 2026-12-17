package com.rentease.room;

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
 * Individual allocatable bed inside a room.
 */
@Entity
@Table(name = "beds")
public class Bed extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "room_id", nullable = false)
    private UUID roomId;

    @Column(name = "bed_code", nullable = false, length = 20)
    private String bedCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BedStatus status = BedStatus.AVAILABLE;

    protected Bed() {
    }

    public Bed(UUID organizationId, UUID roomId, String bedCode) {
        this.organizationId = organizationId;
        this.roomId = roomId;
        this.bedCode = bedCode;
        this.status = BedStatus.AVAILABLE;
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public UUID getRoomId() {
        return roomId;
    }

    public String getBedCode() {
        return bedCode;
    }

    public BedStatus getStatus() {
        return status;
    }

    public void setStatus(BedStatus status) {
        this.status = status;
    }
}
