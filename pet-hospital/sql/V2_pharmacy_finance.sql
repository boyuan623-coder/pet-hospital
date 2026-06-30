-- Pharmacy/finance migration for VeterinaryHospital
-- Run in MySQL Workbench or: mysql -uroot -p VeterinaryHospital < V2_pharmacy_finance.sql

ALTER TABLE prescription
    ADD COLUMN IF NOT EXISTS status VARCHAR(20) NOT NULL DEFAULT 'PENDING' AFTER total_amount;

ALTER TABLE prescription
    ADD COLUMN IF NOT EXISTS dispensed_at DATETIME NULL AFTER status;

ALTER TABLE prescription
    ADD COLUMN IF NOT EXISTS dispensed_by BIGINT NULL AFTER dispensed_at;

UPDATE prescription
SET status = 'DISPENSED'
WHERE is_deleted = 0
  AND status = 'PENDING';

CREATE TABLE IF NOT EXISTS invoice (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    invoice_no VARCHAR(32) NOT NULL,
    prescription_id BIGINT NOT NULL,
    owner_id BIGINT NOT NULL,
    pet_id BIGINT NOT NULL,
    total_amount DECIMAL(10, 2) NOT NULL,
    pay_method VARCHAR(20) NULL,
    pay_time DATETIME NULL,
    operator_id BIGINT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'UNPAID',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_deleted TINYINT NOT NULL DEFAULT 0,
    UNIQUE KEY uk_invoice_no (invoice_no),
    KEY idx_prescription_id (prescription_id),
    KEY idx_pay_time (pay_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
