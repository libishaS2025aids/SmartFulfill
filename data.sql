-- ===================================================================
-- SmartFulfill Autonomous Robotic Warehouse - Initial Baseline Data
-- ===================================================================

-- 1. Users
INSERT INTO users (user_id, name, email, password, role, status) VALUES
(1, 'Alex Director', 'admin@smartfulfill.com', 'admin123', 'ADMIN', 'ACTIVE'),
(2, 'Priya Sharma', 'operator@smartfulfill.com', 'operator123', 'OPERATOR', 'ACTIVE'),
(3, 'Rahul Verma', 'accountant@smartfulfill.com', 'accountant123', 'ACCOUNTANT', 'ACTIVE');

-- 2. Chart of Accounts
INSERT INTO accounts (account_id, account_code, account_name, account_type, description) VALUES
(1, '1010', 'Cash on Hand', 'ASSET', 'Physical liquid cash in facility'),
(2, '1030', 'Bank Account - Operations', 'ASSET', 'Main operational checking account'),
(3, '1200', 'Accounts Receivable', 'ASSET', 'Customer invoice receivables'),
(4, '1300', 'Inventory Asset', 'ASSET', 'Warehouse stored inventory valuation'),
(5, '1500', 'AMR Fleet & Hardware', 'ASSET', 'Autonomous mobile robots and dock stations'),
(6, '2010', 'Accounts Payable', 'LIABILITY', 'Vendor payables and supplier bills'),
(7, '3010', 'Retained Earnings & Capital', 'EQUITY', 'Business equity and accumulated reserves'),
(8, '4010', 'Fulfillment Revenue', 'INCOME', 'Pick and pack fee income'),
(9, '4020', 'Storage Fee Revenue', 'INCOME', 'Monthly micro-fulfillment rack storage'),
(10, '5010', 'AMR Fleet Maintenance', 'EXPENSE', 'Servicing, diagnostics and robot upkeep'),
(11, '5020', 'Warehouse Electricity', 'EXPENSE', 'Power, charging docks, cooling'),
(12, '5030', 'Spare Parts & Hardware', 'EXPENSE', 'Batteries, wheels, LiDAR sensors');

-- 3. Warehouse Bins (3x3 Matrix)
INSERT INTO bins (bin_id, bin_code, warehouse_name, zone, `row_number`, `column_number`, capacity, current_quantity, status) VALUES
(1, 'A1', 'SmartFulfill Central Hub', 'Zone A', 1, 1, 200, 50, 'OCCUPIED'),
(2, 'A2', 'SmartFulfill Central Hub', 'Zone A', 1, 2, 200, 100, 'OCCUPIED'),
(3, 'A3', 'SmartFulfill Central Hub', 'Zone A', 1, 3, 200, 0, 'AVAILABLE'),
(4, 'B1', 'SmartFulfill Central Hub', 'Zone B', 2, 1, 300, 200, 'OCCUPIED'),
(5, 'B2', 'SmartFulfill Central Hub', 'Zone B', 2, 2, 150, 40, 'OCCUPIED'),
(6, 'B3', 'SmartFulfill Central Hub', 'Zone B', 2, 3, 250, 0, 'AVAILABLE'),
(7, 'C1', 'SmartFulfill Central Hub', 'Zone C', 3, 1, 100, 15, 'OCCUPIED'),
(8, 'C2', 'SmartFulfill Central Hub', 'Zone C', 3, 2, 100, 20, 'OCCUPIED'),
(9, 'C3', 'SmartFulfill Central Hub', 'Zone C', 3, 3, 200, 0, 'AVAILABLE');

-- 4. AMR Robots
INSERT INTO amrs (amr_id, robot_code, robot_name, battery_percentage, status, current_location, total_picks) VALUES
(1, 'AMR001', 'Atlas One', 92, 'AVAILABLE', 'A1', 128),
(2, 'AMR002', 'Atlas Two', 67, 'PICKING', 'B2', 94),
(3, 'AMR003', 'Atlas Three', 18, 'CHARGING', 'CHARGING_DOCK', 61),
(4, 'AMR004', 'Atlas Four', 85, 'AVAILABLE', 'A3', 116),
(5, 'AMR005', 'Titan Flex', 95, 'AVAILABLE', 'BAY-1', 42),
(6, 'AMR006', 'Titan Scout', 45, 'MAINTENANCE', 'SERVICE_BAY', 88);

-- 5. Products
INSERT INTO products (product_id, product_code, product_name, product_type, category, description, unit_price, stock_quantity, reorder_level, status) VALUES
(1, 'P001', 'Autonomous Pick & Pack Service', 'SERVICE', 'Fulfillment', 'Automated robot item picking and carton packing', 20.0, 0, 0, 'ACTIVE'),
(2, 'P002', 'Micro-Fulfillment Bin Storage', 'SERVICE', 'Storage', 'High-density automated bin slot holding fee', 500.0, 0, 0, 'ACTIVE'),
(3, 'P101', 'Laptop Pro 14', 'GOODS', 'Electronics', 'High performance ultrabook for business', 65000.0, 50, 10, 'ACTIVE'),
(4, 'P102', 'Wireless Keyboard', 'GOODS', 'Accessories', 'Low-latency wireless mechanical keyboard', 3500.0, 100, 20, 'ACTIVE'),
(5, 'P103', 'Wireless Mouse', 'GOODS', 'Accessories', 'Ergonomic multi-device optical mouse', 1800.0, 200, 35, 'ACTIVE'),
(6, 'P104', '4K Monitor 27\"', 'GOODS', 'Electronics', 'IPS UHD color-calibrated display panel', 28000.0, 40, 10, 'ACTIVE'),
(7, 'P105', 'AMR Battery Cell', 'GOODS', 'Spare Parts', 'LiFePO4 modular replacement battery cell', 12500.0, 15, 8, 'ACTIVE'),
(8, 'P106', 'Robot Wheel', 'GOODS', 'Spare Parts', 'High-traction omnidirectional mecanum wheel', 4200.0, 20, 6, 'ACTIVE');

-- 6. Inventory Allocation
INSERT INTO inventory (inventory_id, product_id, bin_id, quantity, reserved_quantity) VALUES
(1, 3, 1, 50, 5),
(2, 4, 2, 100, 12),
(3, 5, 4, 200, 15),
(4, 6, 5, 40, 4),
(5, 7, 7, 15, 2),
(6, 8, 8, 20, 0);

-- 7. Merchants
INSERT INTO merchants (merchant_id, company_name, contact_person, phone, email, address, city) VALUES
(1, 'ABC Online Store', 'Rajesh Kumar', '+91 98765 43210', 'orders@abconline.in', 'Tech Park, Whitefield', 'Bengaluru'),
(2, 'XYZ E-Commerce', 'Anita Desai', '+91 98220 11223', 'contact@xyzecom.com', 'Andheri Commercial Hub', 'Mumbai'),
(3, 'QuickCart Retail', 'Vikram Malhotra', '+91 99440 55667', 'support@quickcart.in', 'OMR IT Corridor', 'Chennai');

-- 8. Vendors
INSERT INTO vendors (vendor_id, vendor_name, contact_person, phone, email, address, city) VALUES
(1, 'RoboDynamics India Ltd', 'Suresh Menon', '+91 98111 22334', 'sales@robodynamics.in', 'MIDC Bhosari', 'Pune'),
(2, 'VoltGrid Power Solutions', 'Meera Nair', '+91 98333 44556', 'support@voltgrid.com', 'HITEC City Phase 2', 'Hyderabad'),
(3, 'Apex Components & Spares', 'Karan Johar', '+91 98777 88990', 'supplies@apexspares.com', 'Okhla Industrial Phase 3', 'Delhi');

-- 9. Budgets
INSERT INTO budgets (budget_id, hub_name, category, budget_month, planned_amount, actual_amount, variance_amount) VALUES
(1, 'Bengaluru Micro-Hub', 'AMR Fleet Maintenance', '2026-09', 150000.0, 115000.0, 35000.0),
(2, 'Bengaluru Micro-Hub', 'Warehouse Electricity', '2026-09', 80000.0, 68500.0, 11500.0),
(3, 'Bengaluru Micro-Hub', 'Spare Parts & Hardware', '2026-09', 120000.0, 94000.0, 26000.0),
(4, 'Bengaluru Micro-Hub', 'Warehouse Operations', '2026-09', 100000.0, 82000.0, 18000.0);
