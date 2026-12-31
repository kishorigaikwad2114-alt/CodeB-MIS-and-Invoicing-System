CREATE DATABASE IF NOT EXISTS codeb_ims;
USE codeb_ims;

CREATE TABLE users (
 user_id BIGINT PRIMARY KEY AUTO_INCREMENT,
 full_name VARCHAR(100) NOT NULL,
 email VARCHAR(100) NOT NULL UNIQUE,
 password_hash VARCHAR(255) NOT NULL,
 role ENUM('ADMIN','SALES_PERSON') NOT NULL DEFAULT 'SALES_PERSON',
 status ENUM('active','inactive') NOT NULL DEFAULT 'active',
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE  client_groups (
 group_id BIGINT PRIMARY KEY AUTO_INCREMENT,
 group_name VARCHAR(255) NOT NULL UNIQUE,
 description VARCHAR(255),
 is_active BOOLEAN NOT NULL DEFAULT TRUE,
 created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
 updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
CREATE TABLE  chains (
 chain_id BIGINT PRIMARY KEY AUTO_INCREMENT,
 company_name VARCHAR(255) NOT NULL,
 gstn_no VARCHAR(15) NOT NULL UNIQUE,
 group_id BIGINT NOT NULL,
 is_active BOOLEAN NOT NULL DEFAULT TRUE,
 created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
 updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
 CONSTRAINT fk_chain_group FOREIGN KEY(group_id) REFERENCES client_groups(group_id)
);
CREATE TABLE  brands (
 brand_id BIGINT PRIMARY KEY AUTO_INCREMENT,
 brand_name VARCHAR(50) NOT NULL,
 chain_id BIGINT NOT NULL,
 is_active BOOLEAN NOT NULL DEFAULT TRUE,
 created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
 updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
 CONSTRAINT fk_brand_chain FOREIGN KEY(chain_id) REFERENCES chains(chain_id)
);
CREATE TABLE  subzones (
 subzone_id BIGINT PRIMARY KEY AUTO_INCREMENT,
 subzone_name VARCHAR(50) NOT NULL,
 region VARCHAR(120),
 brand_id BIGINT NOT NULL,
 is_active BOOLEAN NOT NULL DEFAULT TRUE,
 created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
 updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
 CONSTRAINT fk_subzone_brand FOREIGN KEY(brand_id) REFERENCES brands(brand_id)
);
CREATE TABLE clients (
 client_id BIGINT PRIMARY KEY AUTO_INCREMENT,
 client_name VARCHAR(150) NOT NULL,
 contact_person VARCHAR(120),
 email VARCHAR(120),
 phone VARCHAR(30),
 address TEXT,
 gst_number VARCHAR(20),
 group_id BIGINT,
 chain_id BIGINT,
 brand_id BIGINT,
 subzone_id BIGINT,
 CONSTRAINT fk_client_group FOREIGN KEY(group_id) REFERENCES client_groups(group_id),
 CONSTRAINT fk_client_chain FOREIGN KEY(chain_id) REFERENCES chains(chain_id),
 CONSTRAINT fk_client_brand FOREIGN KEY(brand_id) REFERENCES brands(brand_id),
 CONSTRAINT fk_client_subzone FOREIGN KEY(subzone_id) REFERENCES subzones(subzone_id)
);
CREATE TABLE IF NOT EXISTS estimates (
 estimate_id BIGINT PRIMARY KEY AUTO_INCREMENT,
 estimate_number VARCHAR(40) NOT NULL UNIQUE,
 client_id BIGINT,
 chain_id BIGINT NOT NULL,
 group_id BIGINT NOT NULL,
 brand_id BIGINT NOT NULL,
 subzone_id BIGINT NOT NULL,
 group_name VARCHAR(255) NOT NULL,
 brand_name VARCHAR(50) NOT NULL,
 zone_name VARCHAR(50) NOT NULL,
 service VARCHAR(100) NOT NULL,
 qty INT NOT NULL,
 cost_per_unit DECIMAL(12,2) NOT NULL DEFAULT 0,
 total_cost DECIMAL(12,2) NOT NULL DEFAULT 0,
 delivery_date DATE NOT NULL,
 delivery_details VARCHAR(100),
 estimate_date DATE,
 valid_until DATE,
 description TEXT,
 subtotal DECIMAL(12,2) NOT NULL DEFAULT 0,
 tax_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
 total_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
 status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
 is_active BOOLEAN NOT NULL DEFAULT TRUE,
 created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
 updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
 CONSTRAINT fk_estimate_client FOREIGN KEY(client_id) REFERENCES clients(client_id),
 CONSTRAINT fk_estimate_chain FOREIGN KEY(chain_id) REFERENCES chains(chain_id),
 CONSTRAINT fk_estimate_group FOREIGN KEY(group_id) REFERENCES client_groups(group_id),
 CONSTRAINT fk_estimate_brand FOREIGN KEY(brand_id) REFERENCES brands(brand_id),
 CONSTRAINT fk_estimate_subzone FOREIGN KEY(subzone_id) REFERENCES subzones(subzone_id)
);
CREATE TABLE IF NOT EXISTS invoices (
 invoice_id BIGINT PRIMARY KEY AUTO_INCREMENT,
 invoice_number VARCHAR(40) NOT NULL UNIQUE,
 estimate_id BIGINT,
 client_id BIGINT,
 chain_id BIGINT NOT NULL,
 company_name VARCHAR(255),
 gstn_no VARCHAR(15),
 service_details VARCHAR(100),
 qty INT,
 cost_per_qty DECIMAL(12,2),
 amount_payable DECIMAL(12,2) NOT NULL,
 amount_paid DECIMAL(12,2) NOT NULL DEFAULT 0,
 balance DECIMAL(12,2) NOT NULL,
 date_of_payment DATETIME,
 date_of_service DATE,
 delivery_details VARCHAR(100),
 email_id VARCHAR(50),
 invoice_date DATE,
 due_date DATE,
 subtotal DECIMAL(12,2) DEFAULT 0,
 gst_amount DECIMAL(12,2) DEFAULT 0,
 total_amount DECIMAL(12,2) DEFAULT 0,
 status VARCHAR(30) NOT NULL DEFAULT 'UNPAID',
 is_active BOOLEAN NOT NULL DEFAULT TRUE,
 created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
 updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
 CONSTRAINT fk_invoice_estimate FOREIGN KEY(estimate_id) REFERENCES estimates(estimate_id),
 CONSTRAINT fk_invoice_client FOREIGN KEY(client_id) REFERENCES clients(client_id),
 CONSTRAINT fk_invoice_chain FOREIGN KEY(chain_id) REFERENCES chains(chain_id)
);
CREATE TABLE IF NOT EXISTS payments (
 payment_id BIGINT PRIMARY KEY AUTO_INCREMENT,
 invoice_id BIGINT,
 estimate_id BIGINT,
 amount DECIMAL(12,2) NOT NULL,
 payment_date DATE NOT NULL,
 payment_method VARCHAR(40),
 reference_number VARCHAR(100),
 status VARCHAR(30) NOT NULL DEFAULT 'RECORDED',
 CONSTRAINT fk_payment_invoice FOREIGN KEY(invoice_id) REFERENCES invoices(invoice_id),
 CONSTRAINT fk_payment_estimate FOREIGN KEY(estimate_id) REFERENCES estimates(estimate_id)
);
