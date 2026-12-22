# SmartFulfill | Autonomous Robotic Warehouse & Micro-Fulfillment System

[![Java](https://img.shields.io/badge/Java-21%20LTS-orange.svg)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.1-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Database](https://img.shields.io/badge/Database-H2%20%7C%20MySQL-blue.svg)](https://www.h2database.com/)
[![License](https://img.shields.io/badge/License-Apache%202.0-lightgrey.svg)](LICENSE)

An enterprise-grade **Autonomous Robotic Warehouse, Inventory, and Micro-Fulfillment Operations Management System** built with **Spring Boot** and modern **Single Page Architecture (SPA)**. SmartFulfill synchronizes Autonomous Mobile Robots (AMRs) with real-time slotting, multi-tier SKU inventories, automated pick simulation, supplier replenishment, customer billing, and double-entry financial ledgers.

---

## 🚀 Key Modules & Architecture

### 1. Operations Control Center (Dashboard)
- **Live Fleet & Order Telemetry**: Real-time throughput metrics, fulfillment success rate, active robots count, and warehouse asset valuation.
- **7-Day Fulfillment Trend**: Visual throughput analytics tracking autonomous picks and completed order handoffs.
- **AMR Fleet Status Widget**: Live battery gauges, location indicators, and state machines (`AVAILABLE`, `PICKING`, `CHARGING`, `MAINTENANCE`).

### 2. High-Density Inventory Management
- **SKU Allocation by Bin**: Live quantity on hand, reserved stock, reorder thresholds, and unit valuations.
- **Dynamic Stock Adjustment**: Real-time bin adjustments with automatic reconciliation of product inventory balances and audit logging.
- **Low Stock Intelligent Alerting**: Instant detection of items falling below minimum safety stock levels.

### 3. Warehouse 3x3 Coordinate Matrix Map
- **Live Rack Occupancy**: Visual heat map of storage sectors (A1..C3) with capacity utilization bars.
- **Interactive Bin Inspector**: Instant drill-down into stored products, unit pricing, quantities, and current robot positions.

### 4. Autonomous Mobile Robot (AMR) Fleet Swarm
- **Dynamic Robot Dispatch**: Automatic assignment of the best robot based on battery level (`>= 30%`), state, and physical proximity.
- **Telemetry & Docking**: One-click dispatch to automated charging docks (`< 20%` auto-dock trigger) or service bays.

### 5. Fulfillment Pick Orders & Autonomous Simulation
- **End-to-End Orchestration**: Creation of merchant orders, itemized lines, and pick task generation.
- **Interactive Simulation Engine**: Visual animation of AMR navigation across the 3x3 grid, gripper pick execution, physical stock deduction, battery drain, and order completion.

### 6. Inbound Purchasing & Replenishment
- **Supplier Purchase Orders (PO)**: Vendor replenishment workflows.
- **Automated Receiving Dock**: Inbound receiving immediately updates warehouse bin stocks and automatically generates itemized Vendor Bills.

### 7. Invoicing & Billing
- **Autonomous Billing Engine**: Generation of customer invoices for completed pick orders, combining pick-and-pack fulfillment fees (₹20/unit) and monthly micro-fulfillment bin storage fees (₹500/bin).

### 8. Financial Accounting & General Ledger
- **Standard Chart of Accounts (COA)**: Assets, Liabilities, Equity, Revenue, and Operating Expenses.
- **Automated Double-Entry Ledger**: Real-time balanced journal postings for every payment received, vendor expense, and maintenance disbursement.

### 9. Business Intelligence & Reports
- **Dynamic Profit & Loss (P&L)**: Real-time revenue breakdown vs. AMR maintenance, spare parts, electricity, and net margin.
- **Balance Sheet**: Full balance sheet calculating AMR fleet machinery valuation, infrastructure, cash reserves, inventory valuation, receivables, payables, and retained equity.

### 10. Security & Immutable Audit Trail
- Sequential, cryptographically structured audit logs recording every order dispatch, stock movement, user login, and financial transaction.

---

## 🛠️ Technology Stack

- **Backend**: Java 21 LTS, Spring Boot 4.1.1, Spring Data JPA, Hibernate, Bean Validation
- **Database**: H2 In-Memory (Zero-config out of the box with MySQL compatibility mode) & MySQL 8.0 support
- **Frontend**: Vanilla CSS Design System, Responsive Glassmorphism UI, Outfit & Inter Typography, Native ES6 JavaScript SPA Client
- **Build Tool**: Apache Maven Wrapper (`mvnw`)

---

## 🏃 Quick Start Guide

### 1. Run with Maven Wrapper
Open a terminal in the project directory and execute:
```bash
./mvnw spring-boot:run
```
*(On Windows PowerShell, use `.\mvnw spring-boot:run`)*

### 2. Access the Application
- **Web UI & Operations Portal**: [http://localhost:8080](http://localhost:8080)
- **H2 Database Console**: [http://localhost:8080/h2-console](http://localhost:8080/h2-console)
  - JDBC URL: `jdbc:h2:mem:smartfulfill_db`
  - User Name: `sa`
  - Password: *(blank)*

### 3. Default Demo Credentials
- **Admin**: `admin@smartfulfill.com` / `admin123`
- **Operator**: `operator@smartfulfill.com` / `operator123`
- **Accountant**: `accountant@smartfulfill.com` / `accountant123`

---

## 📡 REST API Endpoints Overview

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/dashboard/summary` | Real-time operations KPIs & metrics |
| `GET` | `/api/inventory` | All warehouse stock allocations |
| `POST` | `/api/inventory/adjust` | Adjust stock in specific bin |
| `GET` | `/api/warehouse/bins` | 3x3 warehouse bin coordinate layout |
| `GET` | `/api/amrs` | AMR fleet swarm status & telemetry |
| `GET` | `/api/amrs/best-available` | Auto-discover highest battery ready robot |
| `GET` | `/api/orders` | Pick orders list |
| `POST` | `/api/orders` | Create new customer pick order |
| `POST` | `/api/orders/{id}/auto-assign` | Automatically assign optimal AMR |
| `POST` | `/api/orders/{id}/simulate` | Execute autonomous pick simulation |
| `GET` | `/api/purchases` | Supplier replenishment orders |
| `POST` | `/api/purchases/{id}/receive` | Receive goods, update inventory, & bill |
| `GET` | `/api/invoices` | Customer invoices |
| `POST` | `/api/invoices/generate/{id}` | Auto-generate invoice for pick order |
| `GET` | `/api/payments` | Payment ledger records |
| `POST` | `/api/payments` | Process payment & update accounting ledger |
| `GET` | `/api/accounting/accounts` | Chart of accounts |
| `GET` | `/api/accounting/transactions` | General ledger transactions |
| `GET` | `/api/reports/profit-loss` | P&L statement |
| `GET` | `/api/reports/balance-sheet` | Balance sheet |
| `GET` | `/api/audit/logs` | Sequential audit logs |
