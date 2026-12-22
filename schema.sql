-- ===================================================================
-- SmartFulfill Autonomous Robotic Warehouse - Database Schema
-- Compatible with MySQL 8.0+ and H2 Database Engine
-- ===================================================================

CREATE TABLE IF NOT EXISTS users (
    user_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS accounts (
    account_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_code VARCHAR(50) NOT NULL UNIQUE,
    account_name VARCHAR(255) NOT NULL,
    account_type VARCHAR(50) NOT NULL,
    description VARCHAR(500)
);

CREATE TABLE IF NOT EXISTS bins (
    bin_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    bin_code VARCHAR(50) NOT NULL UNIQUE,
    warehouse_name VARCHAR(255) NOT NULL DEFAULT 'SmartFulfill Central Hub',
    zone VARCHAR(50) DEFAULT 'Zone A',
    `row_number` INT,
    `column_number` INT,
    capacity INT NOT NULL DEFAULT 100,
    current_quantity INT DEFAULT 0,
    status VARCHAR(50) NOT NULL DEFAULT 'AVAILABLE'
);

CREATE TABLE IF NOT EXISTS amrs (
    amr_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    robot_code VARCHAR(50) NOT NULL UNIQUE,
    robot_name VARCHAR(255) NOT NULL,
    battery_percentage INT NOT NULL DEFAULT 100,
    status VARCHAR(50) NOT NULL DEFAULT 'AVAILABLE',
    current_location VARCHAR(50) DEFAULT 'A1',
    last_service_date DATE DEFAULT (CURRENT_DATE),
    total_picks INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS products (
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
);

CREATE TABLE IF NOT EXISTS inventory (
    inventory_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    bin_id BIGINT NOT NULL,
    quantity INT NOT NULL DEFAULT 0,
    reserved_quantity INT DEFAULT 0,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_inv_product FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE,
    CONSTRAINT fk_inv_bin FOREIGN KEY (bin_id) REFERENCES bins(bin_id)
);

CREATE TABLE IF NOT EXISTS merchants (
    merchant_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_name VARCHAR(255) NOT NULL,
    contact_person VARCHAR(255),
    phone VARCHAR(50),
    email VARCHAR(255),
    address VARCHAR(500),
    city VARCHAR(100),
    status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS vendors (
    vendor_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    vendor_name VARCHAR(255) NOT NULL,
    contact_person VARCHAR(255),
    phone VARCHAR(50),
    email VARCHAR(255),
    address VARCHAR(500),
    city VARCHAR(100),
    status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS budgets (
    budget_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    hub_name VARCHAR(255) NOT NULL,
    category VARCHAR(100) NOT NULL,
    budget_month VARCHAR(20) NOT NULL,
    planned_amount DOUBLE NOT NULL,
    actual_amount DOUBLE DEFAULT 0.0,
    variance_amount DOUBLE DEFAULT 0.0,
    status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS pick_orders (
    pick_order_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    merchant_id BIGINT NOT NULL,
    assigned_amr_id BIGINT,
    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(50) NOT NULL DEFAULT 'CREATED',
    priority VARCHAR(50) DEFAULT 'NORMAL',
    total_items INT DEFAULT 0,
    completed_at TIMESTAMP,
    CONSTRAINT fk_order_merchant FOREIGN KEY (merchant_id) REFERENCES merchants(merchant_id),
    CONSTRAINT fk_order_amr FOREIGN KEY (assigned_amr_id) REFERENCES amrs(amr_id)
);

CREATE TABLE IF NOT EXISTS pick_order_items (
    item_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pick_order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    bin_id BIGINT,
    quantity INT NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    CONSTRAINT fk_item_order FOREIGN KEY (pick_order_id) REFERENCES pick_orders(pick_order_id) ON DELETE CASCADE,
    CONSTRAINT fk_item_product FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE,
    CONSTRAINT fk_item_bin FOREIGN KEY (bin_id) REFERENCES bins(bin_id)
);

CREATE TABLE IF NOT EXISTS customer_invoices (
    invoice_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    invoice_number VARCHAR(100) NOT NULL UNIQUE,
    merchant_id BIGINT NOT NULL,
    pick_order_id BIGINT,
    invoice_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    due_date DATE,
    subtotal DOUBLE DEFAULT 0.0,
    tax DOUBLE DEFAULT 0.0,
    total_amount DOUBLE DEFAULT 0.0,
    paid_amount DOUBLE DEFAULT 0.0,
    status VARCHAR(50) NOT NULL DEFAULT 'ISSUED',
    CONSTRAINT fk_inv_merchant FOREIGN KEY (merchant_id) REFERENCES merchants(merchant_id) ON DELETE CASCADE,
    CONSTRAINT fk_inv_order FOREIGN KEY (pick_order_id) REFERENCES pick_orders(pick_order_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS customer_invoice_items (
    invoice_item_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    invoice_id BIGINT NOT NULL,
    product_id BIGINT,
    description VARCHAR(255) NOT NULL,
    quantity INT NOT NULL,
    unit_price DOUBLE NOT NULL,
    amount DOUBLE NOT NULL,
    CONSTRAINT fk_invitem_invoice FOREIGN KEY (invoice_id) REFERENCES customer_invoices(invoice_id) ON DELETE CASCADE,
    CONSTRAINT fk_invitem_product FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS purchase_orders (
    purchase_order_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    po_number VARCHAR(100) NOT NULL UNIQUE,
    vendor_id BIGINT NOT NULL,
    po_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expected_date DATE,
    total_amount DOUBLE DEFAULT 0.0,
    status VARCHAR(50) NOT NULL DEFAULT 'ORDERED',
    CONSTRAINT fk_po_vendor FOREIGN KEY (vendor_id) REFERENCES vendors(vendor_id)
);

CREATE TABLE IF NOT EXISTS purchase_order_items (
    po_item_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    purchase_order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price DOUBLE NOT NULL,
    total_price DOUBLE NOT NULL,
    CONSTRAINT fk_poitem_order FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders(purchase_order_id) ON DELETE CASCADE,
    CONSTRAINT fk_poitem_product FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS vendor_bills (
    vendor_bill_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    bill_number VARCHAR(100) NOT NULL UNIQUE,
    vendor_id BIGINT NOT NULL,
    purchase_order_id BIGINT,
    bill_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    due_date DATE,
    total_amount DOUBLE NOT NULL,
    paid_amount DOUBLE DEFAULT 0.0,
    status VARCHAR(50) NOT NULL DEFAULT 'ISSUED',
    CONSTRAINT fk_bill_vendor FOREIGN KEY (vendor_id) REFERENCES vendors(vendor_id),
    CONSTRAINT fk_bill_po FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders(purchase_order_id)
);

CREATE TABLE IF NOT EXISTS payments (
    payment_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    payment_type VARCHAR(50) NOT NULL,
    reference_type VARCHAR(50) NOT NULL,
    reference_id BIGINT NOT NULL,
    amount DOUBLE NOT NULL,
    payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    payment_method VARCHAR(50) NOT NULL,
    transaction_reference VARCHAR(100) NOT NULL UNIQUE,
    notes VARCHAR(500)
);

CREATE TABLE IF NOT EXISTS transactions (
    transaction_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    transaction_type VARCHAR(50) NOT NULL,
    reference_type VARCHAR(50) NOT NULL,
    reference_id BIGINT,
    account_id BIGINT,
    debit DOUBLE DEFAULT 0.0,
    credit DOUBLE DEFAULT 0.0,
    description VARCHAR(500),
    CONSTRAINT fk_tx_account FOREIGN KEY (account_id) REFERENCES accounts(account_id)
);

CREATE TABLE IF NOT EXISTS audit_logs (
    log_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    user_id BIGINT,
    user_email VARCHAR(255),
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(100) NOT NULL,
    entity_id BIGINT,
    description VARCHAR(1000)
);
