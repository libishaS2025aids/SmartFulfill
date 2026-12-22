package libi.example.Autonomous.robotic.warehouse.config;

import libi.example.Autonomous.robotic.warehouse.entity.*;
import libi.example.Autonomous.robotic.warehouse.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final AmrRepository amrRepository;
    private final WarehouseBinRepository binRepository;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final MerchantRepository merchantRepository;
    private final VendorRepository vendorRepository;
    private final BudgetRepository budgetRepository;
    private final PickOrderRepository pickOrderRepository;
    private final PickOrderItemRepository pickOrderItemRepository;
    private final CustomerInvoiceRepository customerInvoiceRepository;
    private final CustomerInvoiceItemRepository customerInvoiceItemRepository;
    private final VendorBillRepository vendorBillRepository;
    private final TransactionRepository transactionRepository;
    private final AuditLogRepository auditLogRepository;

    public DataInitializer(UserRepository userRepository,
                           AccountRepository accountRepository,
                           AmrRepository amrRepository,
                           WarehouseBinRepository binRepository,
                           ProductRepository productRepository,
                           InventoryRepository inventoryRepository,
                           MerchantRepository merchantRepository,
                           VendorRepository vendorRepository,
                           BudgetRepository budgetRepository,
                           PickOrderRepository pickOrderRepository,
                           PickOrderItemRepository pickOrderItemRepository,
                           CustomerInvoiceRepository customerInvoiceRepository,
                           CustomerInvoiceItemRepository customerInvoiceItemRepository,
                           VendorBillRepository vendorBillRepository,
                           TransactionRepository transactionRepository,
                           AuditLogRepository auditLogRepository) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.amrRepository = amrRepository;
        this.binRepository = binRepository;
        this.productRepository = productRepository;
        this.inventoryRepository = inventoryRepository;
        this.merchantRepository = merchantRepository;
        this.vendorRepository = vendorRepository;
        this.budgetRepository = budgetRepository;
        this.pickOrderRepository = pickOrderRepository;
        this.pickOrderItemRepository = pickOrderItemRepository;
        this.customerInvoiceRepository = customerInvoiceRepository;
        this.customerInvoiceItemRepository = customerInvoiceItemRepository;
        this.vendorBillRepository = vendorBillRepository;
        this.transactionRepository = transactionRepository;
        this.auditLogRepository = auditLogRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        // 1. Users
        userRepository.save(new User("Alex Director", "admin@smartfulfill.com", "admin123", "ADMIN"));
        userRepository.save(new User("Priya Sharma", "operator@smartfulfill.com", "operator123", "OPERATOR"));
        userRepository.save(new User("Rahul Verma", "accountant@smartfulfill.com", "accountant123", "ACCOUNTANT"));

        // 2. Chart of Accounts
        Account a1010 = accountRepository.save(new Account("1010", "Cash on Hand", "ASSET", "Physical liquid cash in facility"));
        Account a1030 = accountRepository.save(new Account("1030", "Bank Account - Operations", "ASSET", "Main operational checking account"));
        Account a1200 = accountRepository.save(new Account("1200", "Accounts Receivable", "ASSET", "Customer invoice receivables"));
        Account a1300 = accountRepository.save(new Account("1300", "Inventory Asset", "ASSET", "Warehouse stored inventory valuation"));
        Account a1500 = accountRepository.save(new Account("1500", "AMR Fleet & Hardware", "ASSET", "Autonomous mobile robots and dock stations"));
        Account a2010 = accountRepository.save(new Account("2010", "Accounts Payable", "LIABILITY", "Vendor payables and supplier bills"));
        Account a3010 = accountRepository.save(new Account("3010", "Retained Earnings & Capital", "EQUITY", "Business equity and accumulated reserves"));
        Account a4010 = accountRepository.save(new Account("4010", "Fulfillment Revenue", "INCOME", "Pick and pack fee income"));
        Account a4020 = accountRepository.save(new Account("4020", "Storage Fee Revenue", "INCOME", "Monthly micro-fulfillment rack storage"));
        Account a5010 = accountRepository.save(new Account("5010", "AMR Fleet Maintenance", "EXPENSE", "Servicing, diagnostics and robot upkeep"));
        Account a5020 = accountRepository.save(new Account("5020", "Warehouse Electricity", "EXPENSE", "Power, charging docks, cooling"));
        Account a5030 = accountRepository.save(new Account("5030", "Spare Parts & Hardware", "EXPENSE", "Batteries, wheels, LiDAR sensors"));

        // 3. Warehouse Bins (3x3 Grid: A1..C3)
        WarehouseBin bA1 = binRepository.save(new WarehouseBin("A1", "SmartFulfill Central Hub", "Zone A", 1, 1, 200, 50, "OCCUPIED"));
        WarehouseBin bA2 = binRepository.save(new WarehouseBin("A2", "SmartFulfill Central Hub", "Zone A", 1, 2, 200, 100, "OCCUPIED"));
        WarehouseBin bA3 = binRepository.save(new WarehouseBin("A3", "SmartFulfill Central Hub", "Zone A", 1, 3, 200, 0, "AVAILABLE"));

        WarehouseBin bB1 = binRepository.save(new WarehouseBin("B1", "SmartFulfill Central Hub", "Zone B", 2, 1, 300, 200, "OCCUPIED"));
        WarehouseBin bB2 = binRepository.save(new WarehouseBin("B2", "SmartFulfill Central Hub", "Zone B", 2, 2, 150, 40, "OCCUPIED"));
        WarehouseBin bB3 = binRepository.save(new WarehouseBin("B3", "SmartFulfill Central Hub", "Zone B", 2, 3, 250, 0, "AVAILABLE"));

        WarehouseBin bC1 = binRepository.save(new WarehouseBin("C1", "SmartFulfill Central Hub", "Zone C", 3, 1, 100, 15, "OCCUPIED"));
        WarehouseBin bC2 = binRepository.save(new WarehouseBin("C2", "SmartFulfill Central Hub", "Zone C", 3, 2, 100, 20, "OCCUPIED"));
        WarehouseBin bC3 = binRepository.save(new WarehouseBin("C3", "SmartFulfill Central Hub", "Zone C", 3, 3, 200, 0, "AVAILABLE"));

        // 4. Autonomous Mobile Robots (AMR Fleet)
        Amr amr1 = amrRepository.save(new Amr("AMR001", "Atlas One", 92, "AVAILABLE", "A1"));
        amr1.setTotalPicks(128);
        amrRepository.save(amr1);

        Amr amr2 = amrRepository.save(new Amr("AMR002", "Atlas Two", 67, "PICKING", "B2"));
        amr2.setTotalPicks(94);
        amrRepository.save(amr2);

        Amr amr3 = amrRepository.save(new Amr("AMR003", "Atlas Three", 18, "CHARGING", "CHARGING_DOCK"));
        amr3.setTotalPicks(61);
        amrRepository.save(amr3);

        Amr amr4 = amrRepository.save(new Amr("AMR004", "Atlas Four", 85, "AVAILABLE", "A3"));
        amr4.setTotalPicks(116);
        amrRepository.save(amr4);

        Amr amr5 = amrRepository.save(new Amr("AMR005", "Titan Flex", 95, "AVAILABLE", "BAY-1"));
        amr5.setTotalPicks(42);
        amrRepository.save(amr5);

        Amr amr6 = amrRepository.save(new Amr("AMR006", "Titan Scout", 45, "MAINTENANCE", "SERVICE_BAY"));
        amr6.setTotalPicks(88);
        amrRepository.save(amr6);

        // 5. Products (Goods and Services)
        Product p001 = productRepository.save(new Product("P001", "Autonomous Pick & Pack Service", "SERVICE", "Fulfillment", "Automated robot item picking and carton packing", 20.0, 0, 0));
        Product p002 = productRepository.save(new Product("P002", "Micro-Fulfillment Bin Storage", "SERVICE", "Storage", "High-density automated bin slot holding fee", 500.0, 0, 0));

        Product p101 = productRepository.save(new Product("P101", "Laptop Pro 14", "GOODS", "Electronics", "High performance ultrabook for business", 65000.0, 50, 10));
        Product p102 = productRepository.save(new Product("P102", "Wireless Keyboard", "GOODS", "Accessories", "Low-latency wireless mechanical keyboard", 3500.0, 100, 20));
        Product p103 = productRepository.save(new Product("P103", "Wireless Mouse", "GOODS", "Accessories", "Ergonomic multi-device optical mouse", 1800.0, 200, 35));
        Product p104 = productRepository.save(new Product("P104", "4K Monitor 27\"", "GOODS", "Electronics", "IPS UHD color-calibrated display panel", 28000.0, 40, 10));
        Product p105 = productRepository.save(new Product("P105", "AMR Battery Cell", "GOODS", "Spare Parts", "LiFePO4 modular replacement battery cell", 12500.0, 15, 8));
        Product p106 = productRepository.save(new Product("P106", "Robot Wheel", "GOODS", "Spare Parts", "High-traction omnidirectional mecanum wheel", 4200.0, 20, 6));

        // 6. Inventory Mapping (Product in Bins)
        inventoryRepository.save(new Inventory(p101, bA1, 50, 5));
        inventoryRepository.save(new Inventory(p102, bA2, 100, 12));
        inventoryRepository.save(new Inventory(p103, bB1, 200, 15));
        inventoryRepository.save(new Inventory(p104, bB2, 40, 4));
        inventoryRepository.save(new Inventory(p105, bC1, 15, 2));
        inventoryRepository.save(new Inventory(p106, bC2, 20, 0));

        // 7. Merchants
        Merchant m1 = merchantRepository.save(new Merchant("ABC Online Store", "Rajesh Kumar", "+91 98765 43210", "orders@abconline.in", "Tech Park, Whitefield", "Bengaluru"));
        Merchant m2 = merchantRepository.save(new Merchant("XYZ E-Commerce", "Anita Desai", "+91 98220 11223", "contact@xyzecom.com", "Andheri Commercial Hub", "Mumbai"));
        Merchant m3 = merchantRepository.save(new Merchant("QuickCart Retail", "Vikram Malhotra", "+91 99440 55667", "support@quickcart.in", "OMR IT Corridor", "Chennai"));

        // 8. Vendors
        Vendor v1 = vendorRepository.save(new Vendor("RoboDynamics India Ltd", "Suresh Menon", "+91 98111 22334", "sales@robodynamics.in", "MIDC Bhosari", "Pune"));
        Vendor v2 = vendorRepository.save(new Vendor("VoltGrid Power Solutions", "Meera Nair", "+91 98333 44556", "support@voltgrid.com", "HITEC City Phase 2", "Hyderabad"));
        Vendor v3 = vendorRepository.save(new Vendor("Apex Components & Spares", "Karan Johar", "+91 98777 88990", "supplies@apexspares.com", "Okhla Industrial Phase 3", "Delhi"));

        // 9. Budgets
        budgetRepository.save(new Budget("Bengaluru Micro-Hub", "AMR Fleet Maintenance", "2026-09", 150000.0, 115000.0));
        budgetRepository.save(new Budget("Bengaluru Micro-Hub", "Warehouse Electricity", "2026-09", 80000.0, 68500.0));
        budgetRepository.save(new Budget("Bengaluru Micro-Hub", "Spare Parts & Hardware", "2026-09", 120000.0, 94000.0));
        budgetRepository.save(new Budget("Bengaluru Micro-Hub", "Warehouse Operations", "2026-09", 100000.0, 82000.0));

        // 10. Sample Pick Orders
        PickOrder po1 = new PickOrder(m1, "HIGH");
        po1.setAssignedAmr(amr2);
        po1.setStatus("PICKING");
        po1.setTotalItems(5);
        po1.addItem(new PickOrderItem(po1, p101, bA1, 2));
        po1.addItem(new PickOrderItem(po1, p103, bB1, 3));
        pickOrderRepository.save(po1);

        PickOrder po2 = new PickOrder(m2, "NORMAL");
        po2.setAssignedAmr(amr1);
        po2.setStatus("COMPLETED");
        po2.setTotalItems(12);
        po2.setCompletedAt(LocalDateTime.now().minusHours(4));
        po2.addItem(new PickOrderItem(po2, p102, bA2, 8));
        po2.addItem(new PickOrderItem(po2, p104, bB2, 4));
        pickOrderRepository.save(po2);

        PickOrder po3 = new PickOrder(m3, "NORMAL");
        po3.setStatus("CREATED");
        po3.setTotalItems(3);
        po3.addItem(new PickOrderItem(po3, p103, bB1, 3));
        pickOrderRepository.save(po3);

        // 11. Customer Invoices
        CustomerInvoice inv1 = new CustomerInvoice("INV-2083", m2, po2, LocalDate.now().plusDays(10));
        inv1.addItem(new CustomerInvoiceItem(inv1, p001, "Autonomous Pick & Pack Service (12 units)", 12, 20.0));
        inv1.addItem(new CustomerInvoiceItem(inv1, p002, "Micro-Fulfillment Bin Storage (Monthly)", 2, 500.0));
        inv1.setStatus("PAID");
        inv1.setPaidAmount(1240.0);
        customerInvoiceRepository.save(inv1);

        CustomerInvoice inv2 = new CustomerInvoice("INV-2084", m1, po1, LocalDate.now().plusDays(14));
        inv2.addItem(new CustomerInvoiceItem(inv2, p001, "Autonomous Pick & Pack Service (5 units)", 5, 20.0));
        inv2.addItem(new CustomerInvoiceItem(inv2, p002, "Micro-Fulfillment Bin Storage (Monthly)", 1, 500.0));
        inv2.setStatus("ISSUED");
        inv2.setPaidAmount(0.0);
        customerInvoiceRepository.save(inv2);

        // 12. Vendor Bills
        VendorBill bill1 = new VendorBill("BILL-1094", v1, null, 42000.0, LocalDate.now().plusDays(20));
        bill1.setPaidAmount(42000.0);
        bill1.setStatus("PAID");
        vendorBillRepository.save(bill1);

        VendorBill bill2 = new VendorBill("BILL-1095", v3, null, 25000.0, LocalDate.now().plusDays(15));
        bill2.setPaidAmount(10000.0);
        bill2.setStatus("PARTIALLY_PAID");
        vendorBillRepository.save(bill2);

        // 13. Transactions
        transactionRepository.save(new Transaction("PAYMENT_RECEIVED", "INVOICE", inv1.getInvoiceId(), a1030, 1240.0, 0.0, "Customer payment received for INV-2083"));
        transactionRepository.save(new Transaction("PAYMENT_MADE", "VENDOR_BILL", bill1.getVendorBillId(), a5010, 0.0, 42000.0, "Maintenance fee paid to RoboDynamics for BILL-1094"));
        transactionRepository.save(new Transaction("EXPENSE", "ELECTRICITY", null, a5020, 0.0, 18500.0, "Monthly charging grid power consumption"));

        // 14. Audit Logs
        auditLogRepository.save(new AuditLog(1L, "admin@smartfulfill.com", "SYSTEM_START", "SYSTEM", 1L, "SmartFulfill Autonomous Hub operations initialized"));
        auditLogRepository.save(new AuditLog(1L, "admin@smartfulfill.com", "DISPATCH_ORDER", "PICK_ORDER", po1.getPickOrderId(), "Dispatched AMR002 for pick order #" + po1.getPickOrderId()));
    }
}
