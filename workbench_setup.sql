-- ===================================================================
-- SmartFulfill Autonomous Robotic Warehouse - MySQL Workbench Setup
-- Target Database: MySQL 8.0+
-- Description: Creates the 'smartfulfill_db' database, relational
--              schema, foreign key constraints, indexes, and full seed data.
-- ===================================================================

-- Step 1: Create and select database
CREATE DATABASE IF NOT EXISTS smartfulfill_db 
    CHARACTER SET utf8mb4 
    COLLATE utf8mb4_unicode_ci;

USE smartfulfill_db;

-- Step 2: Disable foreign key checks for clean recreation
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS audit_logs;
DROP TABLE IF EXISTS journal_transactions;
DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS invoice_items;
DROP TABLE IF EXISTS invoices;
DROP TABLE IF EXISTS vendor_bills;
DROP TABLE IF EXISTS purchase_order_items;
DROP TABLE IF EXISTS purchase_orders;
DROP TABLE IF EXISTS pick_order_items;
DROP TABLE IF EXISTS pick_orders;
DROP TABLE IF EXISTS budgets;
DROP TABLE IF EXISTS inventory;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS merchants;
DROP TABLE IF EXISTS vendors;
DROP TABLE IF EXISTS amrs;
DROP TABLE IF EXISTS bins;
DROP TABLE IF EXISTS accounts;
DROP TABLE IF EXISTS users;

SET FOREIGN_KEY_CHECKS = 1;

-- ===================================================================
-- Table Definitions
-- ===================================================================

-- 1. Users & RBAC
CREATE TABLE users (
    user_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 2. Chart of Accounts (COA)
CREATE TABLE accounts (
    account_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_code VARCHAR(50) NOT NULL UNIQUE,
    account_name VARCHAR(255) NOT NULL,
    account_type VARCHAR(50) NOT NULL,
    description VARCHAR(500)
) ENGINE=InnoDB;

-- 3. Warehouse 3x3 Storage Bins
CREATE TABLE bins (
    bin_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    bin_code VARCHAR(50) NOT NULL UNIQUE,
    warehouse_name VARCHAR(255) NOT NULL DEFAULT 'SmartFulfill Central Hub',
    zone VARCHAR(50) DEFAULT 'Zone A',
    `row_number` INT,
    `column_number` INT,
    capacity INT NOT NULL DEFAULT 100,
    current_quantity INT DEFAULT 0,
    status VARCHAR(50) NOT NULL DEFAULT 'AVAILABLE'
) ENGINE=InnoDB;

-- 4. Autonomous Mobile Robots (AMR Fleet)
CREATE TABLE amrs (
    amr_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    robot_code VARCHAR(50) NOT NULL UNIQUE,
    robot_name VARCHAR(255) NOT NULL,
    battery_percentage INT NOT NULL DEFAULT 100,
    status VARCHAR(50) NOT NULL DEFAULT 'AVAILABLE',
    current_location VARCHAR(50) DEFAULT 'A1',
    last_service_date DATE DEFAULT (CURRENT_DATE),
    total_picks INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 5. Products Catalog
CREATE TABLE products (
    product_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_code VARCHAR(50) NOT NULL UNIQUE,
    product_name VARCHAR(255) NOT NULL,
    product_type VARCHAR(50) NOT NULL DEFAULT 'GOODS',
    category VARCHAR(100),
    description VARCHAR(500),
    unit_price DOUBLE NOT NULL,
    stock_quantity INT DEFAULT 0,
    reorder_level INT DEFAULT 0,
    status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 6. Inventory Allocations (Product to Bin Mapping)
CREATE TABLE inventory (
    inventory_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    bin_id BIGINT NOT NULL,
    quantity INT NOT NULL DEFAULT 0,
    reserved_quantity INT DEFAULT 0,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_inv_product FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE,
    CONSTRAINT fk_inv_bin FOREIGN KEY (bin_id) REFERENCES bins(bin_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 7. Client Merchants
CREATE TABLE merchants (
    merchant_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_name VARCHAR(255) NOT NULL,
    contact_person VARCHAR(255),
    phone VARCHAR(50),
    email VARCHAR(255),
    address VARCHAR(500),
    city VARCHAR(100),
    status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 8. Vendor Suppliers
CREATE TABLE vendors (
    vendor_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    vendor_name VARCHAR(255) NOT NULL,
    contact_person VARCHAR(255),
    phone VARCHAR(50),
    email VARCHAR(255),
    address VARCHAR(500),
    city VARCHAR(100),
    status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 9. Operational Budgets
CREATE TABLE budgets (
    budget_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    hub_name VARCHAR(255) NOT NULL,
    category VARCHAR(100) NOT NULL,
    allocated_amount DOUBLE NOT NULL,
    spent_amount DOUBLE DEFAULT 0,
    fiscal_year VARCHAR(20) NOT NULL,
    status VARCHAR(50) DEFAULT 'ACTIVE'
) ENGINE=InnoDB;

-- 10. Pick Orders
CREATE TABLE pick_orders (
    pick_order_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    merchant_id BIGINT NOT NULL,
    assigned_amr_id BIGINT,
    status VARCHAR(50) NOT NULL DEFAULT 'CREATED',
    priority VARCHAR(50) DEFAULT 'NORMAL',
    total_items INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP NULL,
    CONSTRAINT fk_po_merchant FOREIGN KEY (merchant_id) REFERENCES merchants(merchant_id),
    CONSTRAINT fk_po_amr FOREIGN KEY (assigned_amr_id) REFERENCES amrs(amr_id)
) ENGINE=InnoDB;

-- 11. Pick Order Items
CREATE TABLE pick_order_items (
    pick_item_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pick_order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    bin_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    picked_quantity INT DEFAULT 0,
    status VARCHAR(50) DEFAULT 'PENDING',
    CONSTRAINT fk_poi_order FOREIGN KEY (pick_order_id) REFERENCES pick_orders(pick_order_id) ON DELETE CASCADE,
    CONSTRAINT fk_poi_product FOREIGN KEY (product_id) REFERENCES products(product_id),
    CONSTRAINT fk_poi_bin FOREIGN KEY (bin_id) REFERENCES bins(bin_id)
) ENGINE=InnoDB;

-- 12. Purchase Orders
CREATE TABLE purchase_orders (
    purchase_order_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    vendor_id BIGINT NOT NULL,
    order_date DATE DEFAULT (CURRENT_DATE),
    expected_delivery_date DATE,
    total_amount DOUBLE DEFAULT 0,
    status VARCHAR(50) NOT NULL DEFAULT 'ISSUED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_po_vendor FOREIGN KEY (vendor_id) REFERENCES vendors(vendor_id)
) ENGINE=InnoDB;

-- 13. Purchase Order Items
CREATE TABLE purchase_order_items (
    purchase_item_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    purchase_order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price DOUBLE NOT NULL,
    total_price DOUBLE NOT NULL,
    received_quantity INT DEFAULT 0,
    CONSTRAINT fk_poi_porder FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders(purchase_order_id) ON DELETE CASCADE,
    CONSTRAINT fk_poi_prod FOREIGN KEY (product_id) REFERENCES products(product_id)
) ENGINE=InnoDB;

-- 14. Customer Invoices
CREATE TABLE invoices (
    invoice_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    invoice_number VARCHAR(100) NOT NULL UNIQUE,
    merchant_id BIGINT NOT NULL,
    pick_order_id BIGINT,
    issue_date DATE DEFAULT (CURRENT_DATE),
    due_date DATE,
    subtotal DOUBLE DEFAULT 0,
    tax_amount DOUBLE DEFAULT 0,
    total_amount DOUBLE DEFAULT 0,
    status VARCHAR(50) NOT NULL DEFAULT 'ISSUED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_inv_merchant FOREIGN KEY (merchant_id) REFERENCES merchants(merchant_id),
    CONSTRAINT fk_inv_pickorder FOREIGN KEY (pick_order_id) REFERENCES pick_orders(pick_order_id)
) ENGINE=InnoDB;

-- 15. Customer Invoice Items
CREATE TABLE invoice_items (
    invoice_item_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    invoice_id BIGINT NOT NULL,
    description VARCHAR(255) NOT NULL,
    quantity INT NOT NULL,
    unit_price DOUBLE NOT NULL,
    total_price DOUBLE NOT NULL,
    CONSTRAINT fk_ii_invoice FOREIGN KEY (invoice_id) REFERENCES invoices(invoice_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 16. Vendor Bills
CREATE TABLE vendor_bills (
    bill_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    bill_number VARCHAR(100) NOT NULL UNIQUE,
    vendor_id BIGINT NOT NULL,
    purchase_order_id BIGINT,
    bill_date DATE DEFAULT (CURRENT_DATE),
    due_date DATE,
    total_amount DOUBLE DEFAULT 0,
    status VARCHAR(50) NOT NULL DEFAULT 'UNPAID',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_vb_vendor FOREIGN KEY (vendor_id) REFERENCES vendors(vendor_id),
    CONSTRAINT fk_vb_po FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders(purchase_order_id)
) ENGINE=InnoDB;

-- 17. Financial Payments
CREATE TABLE payments (
    payment_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    payment_number VARCHAR(100) NOT NULL UNIQUE,
    payment_type VARCHAR(50) NOT NULL,
    reference_type VARCHAR(50) NOT NULL,
    reference_id BIGINT NOT NULL,
    amount DOUBLE NOT NULL,
    payment_date DATE DEFAULT (CURRENT_DATE),
    payment_method VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'COMPLETED',
    notes VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 18. General Ledger Journal Transactions
CREATE TABLE journal_transactions (
    transaction_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    transaction_type VARCHAR(50) NOT NULL,
    reference_type VARCHAR(50),
    reference_id BIGINT,
    account_id BIGINT NOT NULL,
    debit DOUBLE DEFAULT 0,
    credit DOUBLE DEFAULT 0,
    description VARCHAR(500),
    CONSTRAINT fk_jt_account FOREIGN KEY (account_id) REFERENCES accounts(account_id)
) ENGINE=InnoDB;

-- 19. Security & Audit Trail
CREATE TABLE audit_logs (
    log_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_email VARCHAR(255),
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(100) NOT NULL,
    entity_id BIGINT,
    description VARCHAR(1000),
    ip_address VARCHAR(100),
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ===================================================================
-- Initial Seed Data
-- ===================================================================

-- Users
INSERT INTO users (name, email, password, role, status) VALUES
('Alex Director', 'admin@smartfulfill.com', 'password123', 'ADMIN', 'ACTIVE'),
('Warehouse Operator', 'operator@smartfulfill.com', 'password123', 'OPERATOR', 'ACTIVE'),
('Finance Lead', 'finance@smartfulfill.com', 'password123', 'ACCOUNTANT', 'ACTIVE');

-- Chart of Accounts
INSERT INTO accounts (account_code, account_name, account_type, description) VALUES
('1010', 'Operating Cash Account', 'ASSET', 'Primary commercial bank checking account'),
('1020', 'Accounts Receivable (Merchants)', 'ASSET', 'Pending invoice receivables from merchants'),
('1030', 'Warehouse Inventory Asset', 'ASSET', 'Capital value of stored product stock'),
('1510', 'Autonomous Robot Fleet Capital', 'ASSET', 'Capital equipment valuation of AMR fleet'),
('2010', 'Accounts Payable (Vendors)', 'LIABILITY', 'Pending liabilities to parts/service vendors'),
('3010', 'Retained Earnings & Reserves', 'EQUITY', 'Accumulated operational earnings'),
('4010', 'Fulfillment Pick & Pack Revenue', 'REVENUE', 'Income earned per item picked and dispatched'),
('4020', 'Micro-Fulfillment Storage Revenue', 'REVENUE', 'Monthly bin holding and volume storage fees'),
('5010', 'AMR Maintenance & Repair Expense', 'EXPENSE', 'Servicing, wheels, and sensor replacement'),
('5020', 'Warehouse Electricity & Dock Power', 'EXPENSE', 'Continuous 48V charging dock power expenses');

-- 3x3 Storage Racks
INSERT INTO bins (bin_code, warehouse_name, zone, `row_number`, `column_number`, capacity, current_quantity, status) VALUES
('A1', 'SmartFulfill Central Hub', 'Zone A', 1, 1, 100, 65, 'AVAILABLE'),
('A2', 'SmartFulfill Central Hub', 'Zone A', 1, 2, 100, 40, 'AVAILABLE'),
('A3', 'SmartFulfill Central Hub', 'Zone A', 1, 3, 100, 80, 'AVAILABLE'),
('B1', 'SmartFulfill Central Hub', 'Zone B', 2, 1, 100, 30, 'AVAILABLE'),
('B2', 'SmartFulfill Central Hub', 'Zone B', 2, 2, 100, 95, 'AVAILABLE'),
('B3', 'SmartFulfill Central Hub', 'Zone B', 2, 3, 100, 20, 'AVAILABLE'),
('C1', 'SmartFulfill Central Hub', 'Zone C', 3, 1, 100, 50, 'AVAILABLE'),
('C2', 'SmartFulfill Central Hub', 'Zone C', 3, 2, 100, 15, 'AVAILABLE'),
('C3', 'SmartFulfill Central Hub', 'Zone C', 3, 3, 100, 30, 'AVAILABLE');

-- AMR Fleet
INSERT INTO amrs (robot_code, robot_name, battery_percentage, status, current_location, total_picks) VALUES
('AMR001', 'Atlas Prime Picker', 92, 'AVAILABLE', 'A1', 142),
('AMR002', 'Hermes High-Speed Tug', 78, 'AVAILABLE', 'B2', 98),
('AMR003', 'Titan Heavy Transporter', 45, 'AVAILABLE', 'C1', 64),
('AMR004', 'Kiva Swarm Dispatcher', 18, 'CHARGING', 'BAY-DOCK', 210),
('AMR005', 'Echo Micro-Runner', 88, 'AVAILABLE', 'A3', 115),
('AMR006', 'Vanguard Heavy Hauler', 95, 'AVAILABLE', 'B3', 53);

-- Products
INSERT INTO products (product_code, product_name, product_type, category, description, unit_price, stock_quantity, reorder_level, status) VALUES
('PROD-LAPTOP-14', 'UltraBook Pro 14 (16GB, 512GB)', 'GOODS', 'Electronics', 'High-performance laptop for enterprise computing', 65000.00, 65, 10, 'ACTIVE'),
('PROD-HEADSET-PRO', 'AcousticNoise Wireless Headset', 'GOODS', 'Audio Accessories', 'Active noise cancelling wireless headset', 8500.00, 40, 15, 'ACTIVE'),
('PROD-SMARTWATCH', 'Apex Pulse Smart Tracker', 'GOODS', 'Wearables', 'Health telemetry and fitness smart monitor', 12000.00, 80, 20, 'ACTIVE'),
('PROD-POWERBANK', '20000mAh Dual Fast PowerBank', 'GOODS', 'Mobile Accessories', 'High capacity lithium-polymer mobile powerbank', 2200.00, 30, 25, 'ACTIVE'),
('PROD-CAM-4K', 'VisionStream 4K Cinema Webcam', 'GOODS', 'Peripherals', 'Ultra-HD video conferencing camera with mic array', 14500.00, 95, 10, 'ACTIVE'),
('PROD-ROUTER-WIFI6', 'NextGen WiFi-6 Mesh Router', 'GOODS', 'Networking', 'Tri-band gigabit low-latency wireless router', 9800.00, 20, 10, 'ACTIVE');

-- Inventory Allocations
INSERT INTO inventory (product_id, bin_id, quantity, reserved_quantity) VALUES
(1, 1, 65, 2),
(2, 2, 40, 0),
(3, 3, 80, 5),
(4, 4, 30, 0),
(5, 5, 95, 1),
(6, 6, 20, 0);

-- Merchants
INSERT INTO merchants (company_name, contact_person, phone, email, address, city, status) VALUES
('Nexora Retail Solutions', 'Kavita Menon', '+91 9845012345', 'kavita@nexora.com', 'Tech Park Block B, Outer Ring Rd', 'Bengaluru', 'ACTIVE'),
('OmniStore Global Electronics', 'Vikramaditya Rao', '+91 9988776655', 'orders@omnistore.com', 'Industrial Area Phase 2', 'Hyderabad', 'ACTIVE'),
('UrbanGear Direct D2C', 'Priya Sunder', '+91 9822334455', 'ops@urbangear.in', 'MIDC Estate, Andheri East', 'Mumbai', 'ACTIVE');

-- Vendors
INSERT INTO vendors (vendor_name, contact_person, phone, email, address, city, status) VALUES
('RoboTech Systems & Hardware', 'Deepak Joshi', '+91 9123456789', 'supplies@robotech.com', 'Electronics Zone, Sector 62', 'Noida', 'ACTIVE'),
('Precision Motors & Wheels Ltd', 'Sneha Patil', '+91 9445566778', 'sneha@precisionmotors.com', 'Ambattur Industrial Estate', 'Chennai', 'ACTIVE');

-- Budgets
INSERT INTO budgets (hub_name, category, allocated_amount, spent_amount, fiscal_year, status) VALUES
('BLR-01', 'AMR Hardware Maintenance & Spares', 500000.00, 320000.00, 'FY2026-27', 'ACTIVE'),
('BLR-01', 'Warehouse Electricity & Power', 300000.00, 245000.00, 'FY2026-27', 'ACTIVE'),
('BLR-01', 'Software Infrastructure & Hosting', 200000.00, 110000.00, 'FY2026-27', 'ACTIVE');

-- Pick Orders & Order Items
INSERT INTO pick_orders (merchant_id, assigned_amr_id, status, priority, total_items) VALUES
(1, 1, 'ASSIGNED', 'HIGH', 2),
(2, 2, 'CREATED', 'NORMAL', 1),
(3, 5, 'COMPLETED', 'NORMAL', 3);

INSERT INTO pick_order_items (pick_order_id, product_id, bin_id, quantity, picked_quantity, status) VALUES
(1, 1, 1, 2, 0, 'PENDING'),
(2, 5, 5, 1, 0, 'PENDING'),
(3, 3, 3, 3, 3, 'PICKED');

-- Purchase Orders & Items
INSERT INTO purchase_orders (vendor_id, expected_delivery_date, total_amount, status) VALUES
(1, DATE_ADD(CURRENT_DATE, INTERVAL 7 DAY), 150000.00, 'ISSUED'),
(2, DATE_ADD(CURRENT_DATE, INTERVAL 14 DAY), 75000.00, 'ISSUED');

INSERT INTO purchase_order_items (purchase_order_id, product_id, quantity, unit_price, total_price, received_quantity) VALUES
(1, 1, 25, 6000.00, 150000.00, 0),
(2, 4, 50, 1500.00, 75000.00, 0);

-- Customer Invoices & Items
INSERT INTO invoices (invoice_number, merchant_id, pick_order_id, due_date, subtotal, tax_amount, total_amount, status) VALUES
('INV-2026-001', 3, 3, DATE_ADD(CURRENT_DATE, INTERVAL 30 DAY), 36000.00, 6480.00, 42480.00, 'ISSUED');

INSERT INTO invoice_items (invoice_id, description, quantity, unit_price, total_price) VALUES
(1, 'Autonomous Pick & Pack Service (Apex Pulse Smart Tracker)', 3, 12000.00, 36000.00);

-- Payments
INSERT INTO payments (payment_number, payment_type, reference_type, reference_id, amount, payment_method, status, notes) VALUES
('PAY-2026-001', 'CUSTOMER', 'INVOICE', 1, 42480.00, 'BANK_TRANSFER', 'COMPLETED', 'NEFT Settlement from UrbanGear Direct');

-- Journal Transactions
INSERT INTO journal_transactions (transaction_type, reference_type, reference_id, account_id, debit, credit, description) VALUES
('ORDER_PICK', 'PICK_ORDER', 3, 7, 0.00, 36000.00, 'Fulfillment revenue earned on Pick Order #3'),
('INVOICE_ISSUE', 'INVOICE', 1, 2, 42480.00, 0.00, 'Accounts Receivable booked for Invoice #INV-2026-001'),
('PAYMENT_RECEIVED', 'PAYMENT', 1, 1, 42480.00, 0.00, 'Cash received in Operating Account for Invoice #1');

-- Audit Logs
INSERT INTO audit_logs (user_email, action, entity_type, entity_id, description) VALUES
('admin@smartfulfill.com', 'DATABASE_INITIALIZATION', 'SYSTEM', 1, 'Initial database schema and warehouse assets initialized'),
('admin@smartfulfill.com', 'FLEET_ONLINE', 'AMR', 1, 'AMR001 Atlas Prime telemetry connected to BLR-01 micro-hub grid'),
('operator@smartfulfill.com', 'ORDER_DISPATCH', 'PICK_ORDER', 1, 'Autonomous picking mission assigned to AMR001 at Bin A1');

-- ===================================================================
-- Verification
-- ===================================================================
SELECT 'Database smartfulfill_db created successfully!' AS Status,
       (SELECT COUNT(*) FROM bins) AS Total_Bins,
       (SELECT COUNT(*) FROM amrs) AS Total_Robots,
       (SELECT COUNT(*) FROM products) AS Total_Products,
       (SELECT COUNT(*) FROM pick_orders) AS Total_Orders;
