ALTER TABLE customers
    ADD COLUMN kyc_verified_at DATETIME NULL,
    ADD COLUMN kyc_expires_at DATETIME NULL,
    ADD COLUMN kyc_reviewed_by VARCHAR(100) NULL,
    ADD COLUMN kyc_rejection_reason VARCHAR(500) NULL;

CREATE TABLE IF NOT EXISTS kyc_verifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL,
    evidence_reference VARCHAR(255) NULL,
    evidence_type VARCHAR(50) NULL,
    source VARCHAR(100) NULL,
    reviewed_by VARCHAR(100) NULL,
    rejection_reason VARCHAR(500) NULL,
    submitted_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    verified_at DATETIME NULL,
    expires_at DATETIME NULL,
    CONSTRAINT fk_kyc_customer FOREIGN KEY (customer_id) REFERENCES customers(id)
);

CREATE TABLE IF NOT EXISTS customer_change_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    change_type VARCHAR(50) NOT NULL,
    field_name VARCHAR(100) NULL,
    old_value VARCHAR(1000) NULL,
    new_value VARCHAR(1000) NULL,
    actor VARCHAR(100) NULL,
    change_reason VARCHAR(500) NULL,
    changed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_customer_history FOREIGN KEY (customer_id) REFERENCES customers(id)
);

CREATE INDEX idx_kyc_customer ON kyc_verifications(customer_id);
CREATE INDEX idx_kyc_status ON kyc_verifications(status);
CREATE INDEX idx_customer_history_customer ON customer_change_history(customer_id);
