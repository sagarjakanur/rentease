CREATE TABLE residents (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id),
    user_id UUID REFERENCES users(id),
    full_name VARCHAR(150) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    email VARCHAR(150),
    emergency_contact VARCHAR(100),
    id_proof_type VARCHAR(40),
    id_proof_reference VARCHAR(60),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_org_resident_phone UNIQUE (organization_id, phone),
    CONSTRAINT chk_residents_status CHECK (status IN ('ACTIVE', 'CHECKED_OUT'))
);

CREATE INDEX idx_residents_org_status ON residents (organization_id, status);

CREATE TABLE allocations (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id),
    property_id UUID NOT NULL REFERENCES properties(id),
    room_id UUID NOT NULL REFERENCES rooms(id),
    bed_id UUID NOT NULL REFERENCES beds(id),
    resident_id UUID NOT NULL REFERENCES residents(id),
    monthly_rent NUMERIC(12, 2) NOT NULL,
    security_deposit NUMERIC(12, 2) NOT NULL DEFAULT 0,
    check_in_date DATE NOT NULL,
    check_out_date DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_allocations_rent CHECK (monthly_rent >= 0),
    CONSTRAINT chk_allocations_deposit CHECK (security_deposit >= 0),
    CONSTRAINT chk_allocations_status CHECK (status IN ('ACTIVE', 'ENDED'))
);

CREATE INDEX idx_allocations_org_status ON allocations (organization_id, status);
CREATE INDEX idx_allocations_bed_status ON allocations (bed_id, status);
CREATE INDEX idx_allocations_resident_status ON allocations (resident_id, status);

CREATE TABLE rent_invoices (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id),
    allocation_id UUID NOT NULL REFERENCES allocations(id),
    resident_id UUID NOT NULL REFERENCES residents(id),
    billing_month VARCHAR(7) NOT NULL,
    due_date DATE NOT NULL,
    amount_due NUMERIC(12, 2) NOT NULL,
    amount_paid NUMERIC(12, 2) NOT NULL DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_allocation_billing_month UNIQUE (allocation_id, billing_month),
    CONSTRAINT chk_invoices_due CHECK (amount_due >= 0),
    CONSTRAINT chk_invoices_paid CHECK (amount_paid >= 0),
    CONSTRAINT chk_invoices_status CHECK (status IN ('PENDING', 'PARTIAL', 'PAID', 'OVERDUE'))
);

CREATE INDEX idx_invoices_org_month ON rent_invoices (organization_id, billing_month);
CREATE INDEX idx_invoices_org_status ON rent_invoices (organization_id, status);

CREATE TABLE payments (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id),
    rent_invoice_id UUID NOT NULL REFERENCES rent_invoices(id),
    resident_id UUID NOT NULL REFERENCES residents(id),
    amount NUMERIC(12, 2) NOT NULL,
    payment_method VARCHAR(20) NOT NULL,
    reference_number VARCHAR(100),
    receipt_number VARCHAR(50) NOT NULL,
    payment_date DATE NOT NULL,
    verified_by_user_id UUID NOT NULL REFERENCES users(id),
    notes TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_org_receipt_number UNIQUE (organization_id, receipt_number),
    CONSTRAINT chk_payments_amount CHECK (amount > 0),
    CONSTRAINT chk_payments_method CHECK (payment_method IN ('UPI', 'CASH', 'BANK_TRANSFER'))
);

CREATE INDEX idx_payments_org_date ON payments (organization_id, payment_date DESC);
