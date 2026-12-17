CREATE UNIQUE INDEX uq_active_bed_allocation
    ON allocations (bed_id)
    WHERE status = 'ACTIVE';

CREATE UNIQUE INDEX uq_active_resident_allocation
    ON allocations (resident_id)
    WHERE status = 'ACTIVE';
