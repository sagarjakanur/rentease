package com.rentease.room;

import com.rentease.common.entity.BaseAuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Room belonging to a PG/hostel property.
 */
@Entity
@Table(name = "rooms")
public class Room extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "property_id", nullable = false)
    private UUID propertyId;

    @Column(name = "room_number", nullable = false, length = 30)
    private String roomNumber;

    @Column(nullable = false)
    private int floor;

    @Column(name = "sharing_capacity", nullable = false)
    private int sharingCapacity;

    @Column(name = "base_rent", nullable = false, precision = 12, scale = 2)
    private BigDecimal baseRent;

    protected Room() {
    }

    public Room(
            UUID organizationId,
            UUID propertyId,
            String roomNumber,
            int floor,
            int sharingCapacity,
            BigDecimal baseRent
    ) {
        this.organizationId = organizationId;
        this.propertyId = propertyId;
        this.roomNumber = roomNumber;
        this.floor = floor;
        this.sharingCapacity = sharingCapacity;
        this.baseRent = baseRent;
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

    public String getRoomNumber() {
        return roomNumber;
    }

    public int getFloor() {
        return floor;
    }

    public int getSharingCapacity() {
        return sharingCapacity;
    }

    public BigDecimal getBaseRent() {
        return baseRent;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public void setFloor(int floor) {
        this.floor = floor;
    }

    public void setSharingCapacity(int sharingCapacity) {
        this.sharingCapacity = sharingCapacity;
    }

    public void setBaseRent(BigDecimal baseRent) {
        this.baseRent = baseRent;
    }
}
