package libi.example.Autonomous.robotic.warehouse.service;

import libi.example.Autonomous.robotic.warehouse.dto.DashboardSummaryDto;
import libi.example.Autonomous.robotic.warehouse.entity.Amr;
import libi.example.Autonomous.robotic.warehouse.entity.Product;
import libi.example.Autonomous.robotic.warehouse.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final AmrRepository amrRepository;
    private final PickOrderRepository pickOrderRepository;
    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;
    private final CustomerInvoiceRepository customerInvoiceRepository;
    private final VendorBillRepository vendorBillRepository;
    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;

    public DashboardService(AmrRepository amrRepository,
                            PickOrderRepository pickOrderRepository,
                            InventoryRepository inventoryRepository,
                            ProductRepository productRepository,
                            CustomerInvoiceRepository customerInvoiceRepository,
                            VendorBillRepository vendorBillRepository,
                            TransactionRepository transactionRepository,
                            BudgetRepository budgetRepository) {
        this.amrRepository = amrRepository;
        this.pickOrderRepository = pickOrderRepository;
        this.inventoryRepository = inventoryRepository;
        this.productRepository = productRepository;
        this.customerInvoiceRepository = customerInvoiceRepository;
        this.vendorBillRepository = vendorBillRepository;
        this.transactionRepository = transactionRepository;
        this.budgetRepository = budgetRepository;
    }

    public DashboardSummaryDto getDashboardSummary() {
        DashboardSummaryDto dto = new DashboardSummaryDto();

        // 1. AMR Fleet KPIs
        List<Amr> amrs = amrRepository.findAll();
        dto.setTotalAmrs(amrs.size());

        long available = 0;
        long busy = 0;
        long charging = 0;
        long maintenance = 0;
        Map<String, Long> statusDist = new LinkedHashMap<>();

        for (Amr a : amrs) {
            String s = a.getStatus() != null ? a.getStatus().toUpperCase() : "AVAILABLE";
            statusDist.put(s, statusDist.getOrDefault(s, 0L) + 1L);
            if ("AVAILABLE".equals(s)) {
                available++;
            } else if ("CHARGING".equals(s)) {
                charging++;
            } else if ("MAINTENANCE".equals(s)) {
                maintenance++;
            } else {
                busy++;
            }
        }
        dto.setAvailableAmrs(available);
        dto.setBusyAmrs(busy);
        dto.setChargingAmrs(charging);
        dto.setMaintenanceAmrs(maintenance);
        dto.setRobotStatusDistribution(statusDist);

        // 2. Inventory KPIs
        Long totalUnits = inventoryRepository.sumTotalInventoryUnits();
        dto.setTotalInventoryUnits(totalUnits != null ? totalUnits : 0L);

        Double valuation = inventoryRepository.calculateTotalInventoryValuation();
        dto.setTotalInventoryValuation(valuation != null ? Math.round(valuation * 100.0) / 100.0 : 0.0);

        List<Product> lowStock = productRepository.findLowStockProducts();
        dto.setLowStockCount(lowStock.size());
        dto.setLowStockProducts(lowStock);

        List<Product> allProducts = productRepository.findAll();
        Map<String, Long> byCategory = allProducts.stream()
                .filter(p -> p.getCategory() != null && "GOODS".equalsIgnoreCase(p.getProductType()))
                .collect(Collectors.groupingBy(
                        Product::getCategory,
                        LinkedHashMap::new,
                        Collectors.summingLong(p -> p.getStockQuantity() != null ? p.getStockQuantity() : 0L)
                ));
        dto.setInventoryByCategory(byCategory);

        // 3. Orders KPIs
        Long todayOrders = pickOrderRepository.countTodayOrders(LocalDate.now().atStartOfDay());
        dto.setTodayPickOrders(todayOrders != null ? todayOrders : 0L);

        Long pending = pickOrderRepository.countPendingOrders();
        dto.setPendingOrders(pending != null ? pending : 0L);

        dto.setRecentPickOrders(pickOrderRepository.findTop10ByOrderByOrderDateDesc());

        Map<String, Long> ordersByDay = new LinkedHashMap<>();
        try {
            List<Object[]> dayRows = pickOrderRepository.getPickOrdersByDay();
            if (dayRows != null) {
                for (Object[] row : dayRows) {
                    if (row.length >= 2 && row[0] != null && row[1] != null) {
                        ordersByDay.put(row[0].toString(), ((Number) row[1]).longValue());
                    }
                }
            }
        } catch (Exception ignored) {
            // fallback if dialect query has edge case
        }
        dto.setPickOrdersByDay(ordersByDay);

        // 4. Financial KPIs
        Double rev = customerInvoiceRepository.calculateTotalRevenue();
        double totalRev = rev != null ? rev : 0.0;
        dto.setTotalRevenue(Math.round(totalRev * 100.0) / 100.0);

        Double exp = vendorBillRepository.calculateTotalExpenses();
        double totalExp = exp != null ? exp : 0.0;
        dto.setTotalExpenses(Math.round(totalExp * 100.0) / 100.0);

        dto.setMonthlyProfit(Math.round((totalRev - totalExp) * 100.0) / 100.0);

        Double outRec = customerInvoiceRepository.calculateOutstandingReceivables();
        dto.setOutstandingCustomerInvoices(outRec != null ? Math.round(outRec * 100.0) / 100.0 : 0.0);

        Double outPay = vendorBillRepository.calculateOutstandingPayables();
        dto.setOutstandingVendorBills(outPay != null ? Math.round(outPay * 100.0) / 100.0 : 0.0);

        // Budget Utilization
        String currentMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        List<Object[]> budgetTotals = budgetRepository.getMonthlyBudgetTotals(currentMonth);
        double utilization = 0.0;
        if (budgetTotals != null && !budgetTotals.isEmpty()) {
            Object[] bRow = budgetTotals.get(0);
            if (bRow != null && bRow.length >= 2 && bRow[0] != null && bRow[1] != null) {
                double planned = ((Number) bRow[0]).doubleValue();
                double actual = ((Number) bRow[1]).doubleValue();
                if (planned > 0) {
                    utilization = Math.round((actual / planned) * 1000.0) / 10.0;
                }
            }
        }
        dto.setBudgetUtilization(utilization);

        Map<String, Double> revVsExp = new LinkedHashMap<>();
        revVsExp.put("revenue", dto.getTotalRevenue());
        revVsExp.put("expenses", dto.getTotalExpenses());
        dto.setMonthlyRevenueVsExpense(revVsExp);

        dto.setRecentTransactions(transactionRepository.findTop10ByOrderByTransactionDateDesc());

        return dto;
    }
}
