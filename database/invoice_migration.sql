ALTER TABLE invoices
 MODIFY COLUMN client_id BIGINT NULL,
 ADD COLUMN company_name VARCHAR(255) NULL,
 ADD COLUMN gstn_no VARCHAR(15) NULL,
 ADD COLUMN service_details VARCHAR(100) NULL,
 ADD COLUMN qty INT NULL,
 ADD COLUMN cost_per_qty DECIMAL(12,2) NULL,
 ADD COLUMN amount_payable DECIMAL(12,2) NULL,
 ADD COLUMN amount_paid DECIMAL(12,2) NOT NULL DEFAULT 0,
 ADD COLUMN balance DECIMAL(12,2) NULL,
 ADD COLUMN date_of_payment DATETIME NULL,
 ADD COLUMN date_of_service DATE NULL,
 ADD COLUMN delivery_details VARCHAR(100) NULL,
 ADD COLUMN email_id VARCHAR(50) NULL,
 ADD COLUMN is_active BOOLEAN NOT NULL DEFAULT TRUE,
 ADD COLUMN created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
 ADD COLUMN updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP;

ALTER TABLE payments
 MODIFY COLUMN invoice_id BIGINT NULL,
 ADD COLUMN estimate_id BIGINT NULL,
 ADD CONSTRAINT fk_payment_estimate FOREIGN KEY(estimate_id) REFERENCES estimates(estimate_id);

UPDATE invoices AS i
LEFT JOIN (
 SELECT invoice_id, SUM(amount) AS paid_amount, MAX(payment_date) AS last_payment_date
 FROM payments
 WHERE UPPER(status) = 'RECORDED'
 GROUP BY invoice_id
) AS p ON p.invoice_id = i.invoice_id
SET i.amount_payable = i.total_amount,
    i.amount_paid = COALESCE(p.paid_amount, 0),
    i.balance = GREATEST(i.total_amount - COALESCE(p.paid_amount, 0), 0),
    i.date_of_payment = p.last_payment_date,
    i.status = CASE
     WHEN COALESCE(p.paid_amount, 0) = 0 THEN 'UNPAID'
     WHEN COALESCE(p.paid_amount, 0) >= i.total_amount THEN 'PAID'
     ELSE 'PARTIAL'
    END
WHERE i.amount_payable IS NULL;

ALTER TABLE invoices
 MODIFY COLUMN amount_payable DECIMAL(12,2) NOT NULL,
 MODIFY COLUMN balance DECIMAL(12,2) NOT NULL;

CREATE INDEX idx_invoices_estimate_active ON invoices(estimate_id, is_active);
CREATE INDEX idx_payments_estimate_status ON payments(estimate_id, status);
