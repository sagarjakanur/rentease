ALTER TABLE allocations ADD COLUMN notice_date DATE;
ALTER TABLE allocations ADD COLUMN expected_checkout_date DATE;
ALTER TABLE allocations ADD COLUMN deduction_amount NUMERIC(12, 2) NOT NULL DEFAULT 0;
ALTER TABLE allocations ADD COLUMN refund_amount NUMERIC(12, 2);
ALTER TABLE allocations ADD COLUMN settlement_notes TEXT;
