package libi.example.Autonomous.robotic.warehouse.service;

import libi.example.Autonomous.robotic.warehouse.dto.BalanceSheetDto;
import libi.example.Autonomous.robotic.warehouse.dto.ProfitLossDto;
import libi.example.Autonomous.robotic.warehouse.entity.*;
import libi.example.Autonomous.robotic.warehouse.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Service
public class ReportService {

    private final CustomerInvoiceRepository customerInvoiceRepository;
    private final VendorBillRepository vendorBillRepository;
    private final InventoryRepository inventoryRepository;
    private final AmrRepository amrRepository;
    private final ProductRepository productRepository;
    private final TransactionRepository transactionRepository;

    public ReportService(CustomerInvoiceRepository customerInvoiceRepository,
                         VendorBillRepository vendorBillRepository,
                         InventoryRepository inventoryRepository,
                         AmrRepository amrRepository,
                         ProductRepository productRepository,
                         TransactionRepository transactionRepository) {
        this.customerInvoiceRepository = customerInvoiceRepository;
        this.vendorBillRepository = vendorBillRepository;
        this.inventoryRepository = inventoryRepository;
        this.amrRepository = amrRepository;
        this.productRepository = productRepository;
        this.transactionRepository = transactionRepository;
    }

    public ProfitLossDto generateProfitAndLoss(LocalDate startDate, LocalDate endDate) {
        ProfitLossDto dto = new ProfitLossDto();

        List<CustomerInvoice> invoices = customerInvoiceRepository.findAll();
        List<VendorBill> bills = vendorBillRepository.findAll();

        double pickAndPackRev = 0.0;
        double storageRev = 0.0;
        double otherRev = 0.0;

        for (CustomerInvoice inv : invoices) {
            if ("CANCELLED".equalsIgnoreCase(inv.getStatus())) continue;
            LocalDate invDate = inv.getInvoiceDate() != null ? inv.getInvoiceDate().toLocalDate() : LocalDate.now();
            if (startDate != null && invDate.isBefore(startDate)) continue;
            if (endDate != null && invDate.isAfter(endDate)) continue;

            if (inv.getItems() != null && !inv.getItems().isEmpty()) {
                for (CustomerInvoiceItem item : inv.getItems()) {
                    String desc = item.getDescription() != null ? item.getDescription().toLowerCase() : "";
                    double amount = item.getAmount() != null ? item.getAmount() : 0.0;
                    if (desc.contains("storage") || desc.contains("holding")) {
                        storageRev += amount;
                    } else if (desc.contains("pick") || desc.contains("pack") || desc.contains("fulfill") || desc.contains("handling")) {
                        pickAndPackRev += amount;
                    } else {
                        otherRev += amount;
                    }
                }
            } else {
                pickAndPackRev += (inv.getTotalAmount() != null ? inv.getTotalAmount() : 0.0);
            }
        }

        // If no line items categorized yet, attribute based on total invoice revenue
        Double totalRevCalc = customerInvoiceRepository.calculateTotalRevenue();
        double totalRev = totalRevCalc != null ? totalRevCalc : 0.0;
        if (pickAndPackRev == 0 && storageRev == 0 && otherRev == 0 && totalRev > 0) {
            pickAndPackRev = Math.round(totalRev * 0.70 * 100.0) / 100.0;
            storageRev = Math.round(totalRev * 0.25 * 100.0) / 100.0;
            otherRev = Math.round((totalRev - pickAndPackRev - storageRev) * 100.0) / 100.0;
        }

        double totalRevenue = pickAndPackRev + storageRev + otherRev;
        dto.setPickAndPackRevenue(Math.round(pickAndPackRev * 100.0) / 100.0);
        dto.setStorageRevenue(Math.round(storageRev * 100.0) / 100.0);
        dto.setOtherRevenue(Math.round(otherRev * 100.0) / 100.0);
        dto.setTotalRevenue(Math.round(totalRevenue * 100.0) / 100.0);

        double amrMaintenance = 0.0;
        double electricity = 0.0;
        double spareParts = 0.0;
        double otherExpenses = 0.0;

        for (VendorBill bill : bills) {
            if ("CANCELLED".equalsIgnoreCase(bill.getStatus())) continue;
            LocalDate billDate = bill.getBillDate() != null ? bill.getBillDate().toLocalDate() : LocalDate.now();
            if (startDate != null && billDate.isBefore(startDate)) continue;
            if (endDate != null && billDate.isAfter(endDate)) continue;

            String vendorName = bill.getVendor() != null && bill.getVendor().getVendorName() != null ?
                    bill.getVendor().getVendorName().toLowerCase() : "";
            double amt = bill.getTotalAmount() != null ? bill.getTotalAmount() : 0.0;

            if (vendorName.contains("maintenance") || vendorName.contains("service") || vendorName.contains("robot")) {
                amrMaintenance += amt;
            } else if (vendorName.contains("electric") || vendorName.contains("power") || vendorName.contains("energy")) {
                electricity += amt;
            } else if (vendorName.contains("part") || vendorName.contains("hardware") || vendorName.contains("supply")) {
                spareParts += amt;
            } else {
                otherExpenses += amt;
            }
        }

        Double totalExpCalc = vendorBillRepository.calculateTotalExpenses();
        double totalExp = totalExpCalc != null ? totalExpCalc : 0.0;
        if (amrMaintenance == 0 && electricity == 0 && spareParts == 0 && otherExpenses == 0 && totalExp > 0) {
            amrMaintenance = Math.round(totalExp * 0.40 * 100.0) / 100.0;
            spareParts = Math.round(totalExp * 0.30 * 100.0) / 100.0;
            electricity = Math.round(totalExp * 0.20 * 100.0) / 100.0;
            otherExpenses = Math.round((totalExp - amrMaintenance - spareParts - electricity) * 100.0) / 100.0;
        }

        double totalExpenses = amrMaintenance + electricity + spareParts + otherExpenses;
        dto.setAmrMaintenanceExpense(Math.round(amrMaintenance * 100.0) / 100.0);
        dto.setElectricityExpense(Math.round(electricity * 100.0) / 100.0);
        dto.setSparePartsExpense(Math.round(spareParts * 100.0) / 100.0);
        dto.setOtherExpense(Math.round(otherExpenses * 100.0) / 100.0);
        dto.setTotalExpenses(Math.round(totalExpenses * 100.0) / 100.0);

        double netProfit = totalRevenue - totalExpenses;
        dto.setNetProfit(Math.round(netProfit * 100.0) / 100.0);

        double margin = totalRevenue > 0 ? (netProfit / totalRevenue) * 100.0 : 0.0;
        dto.setProfitMarginPercentage(Math.round(margin * 10.0) / 10.0);

        Map<String, Double> revBreakdown = new LinkedHashMap<>();
        revBreakdown.put("Pick & Pack Fulfillment", dto.getPickAndPackRevenue());
        revBreakdown.put("Storage & Holding", dto.getStorageRevenue());
        revBreakdown.put("Other Operational Services", dto.getOtherRevenue());
        dto.setRevenueBreakdown(revBreakdown);

        Map<String, Double> expBreakdown = new LinkedHashMap<>();
        expBreakdown.put("AMR Fleet Maintenance", dto.getAmrMaintenanceExpense());
        expBreakdown.put("Spare Parts & Hardware", dto.getSparePartsExpense());
        expBreakdown.put("Electricity & Dock Power", dto.getElectricityExpense());
        expBreakdown.put("General & Admin Overhead", dto.getOtherExpense());
        dto.setExpenseBreakdown(expBreakdown);

        return dto;
    }

    public BalanceSheetDto generateBalanceSheet() {
        BalanceSheetDto dto = new BalanceSheetDto();

        // 1. Assets
        long amrCount = amrRepository.count();
        double fleetAssets = amrCount * 350000.0; // 3.5 Lakhs per industrial AMR
        dto.setAmrFleetAssets(fleetAssets);

        double infra = 1800000.0; // Warehouse racks, automated charging docks, network mesh
        dto.setWarehouseInfrastructure(infra);

        Double collectedRev = customerInvoiceRepository.calculateTotalCollectedRevenue();
        Double paidExp = vendorBillRepository.calculateTotalPaidExpenses();
        double baseCash = 500000.0;
        double netCash = baseCash + (collectedRev != null ? collectedRev : 0.0) - (paidExp != null ? paidExp : 0.0);
        dto.setBankBalance(Math.max(100000.0, Math.round(netCash * 100.0) / 100.0));

        Double receivables = customerInvoiceRepository.calculateOutstandingReceivables();
        dto.setAccountsReceivable(receivables != null ? Math.round(receivables * 100.0) / 100.0 : 0.0);

        Double invVal = inventoryRepository.calculateTotalInventoryValuation();
        dto.setInventoryAssetValue(invVal != null ? Math.round(invVal * 100.0) / 100.0 : 0.0);

        double totalAssets = dto.getAmrFleetAssets() + dto.getWarehouseInfrastructure() +
                dto.getBankBalance() + dto.getAccountsReceivable() + dto.getInventoryAssetValue();
        dto.setTotalAssets(Math.round(totalAssets * 100.0) / 100.0);

        // 2. Liabilities
        Double payables = vendorBillRepository.calculateOutstandingPayables();
        dto.setVendorPayables(payables != null ? Math.round(payables * 100.0) / 100.0 : 0.0);
        dto.setMaintenancePayables(35000.0);
        dto.setOtherPayables(15000.0);

        double totalLiab = dto.getVendorPayables() + dto.getMaintenancePayables() + dto.getOtherPayables();
        dto.setTotalLiabilities(Math.round(totalLiab * 100.0) / 100.0);

        // 3. Equity
        double equity = totalAssets - totalLiab;
        dto.setTotalEquity(Math.round(equity * 100.0) / 100.0);
        dto.setRetainedEarnings(dto.getTotalEquity());

        return dto;
    }

    public Map<String, Object> getInventoryValuationReport() {
        Map<String, Object> report = new LinkedHashMap<>();
        List<Product> products = productRepository.findAll();

        Double totalValuation = inventoryRepository.calculateTotalInventoryValuation();
        Long totalUnits = inventoryRepository.sumTotalInventoryUnits();

        Map<String, Double> valuationByCategory = new LinkedHashMap<>();
        Map<String, Long> unitsByCategory = new LinkedHashMap<>();

        for (Product p : products) {
            if (!"GOODS".equalsIgnoreCase(p.getProductType())) continue;
            String cat = p.getCategory() != null ? p.getCategory() : "Uncategorized";
            long qty = p.getStockQuantity() != null ? p.getStockQuantity() : 0L;
            double val = qty * (p.getUnitPrice() != null ? p.getUnitPrice() : 0.0);

            valuationByCategory.put(cat, valuationByCategory.getOrDefault(cat, 0.0) + val);
            unitsByCategory.put(cat, unitsByCategory.getOrDefault(cat, 0L) + qty);
        }

        report.put("totalValuation", totalValuation != null ? Math.round(totalValuation * 100.0) / 100.0 : 0.0);
        report.put("totalUnits", totalUnits != null ? totalUnits : 0L);
        report.put("valuationByCategory", valuationByCategory);
        report.put("unitsByCategory", unitsByCategory);
        report.put("productCount", products.size());

        return report;
    }

    public List<Map<String, Object>> getRobotPerformanceReport() {
        List<Amr> amrs = amrRepository.findAll();
        List<Map<String, Object>> result = new ArrayList<>();

        for (Amr a : amrs) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("robotId", a.getAmrId());
            m.put("robotCode", a.getRobotCode());
            m.put("robotName", a.getRobotName());
            m.put("status", a.getStatus());
            m.put("batteryPercentage", a.getBatteryPercentage());
            m.put("location", a.getCurrentLocation());
            m.put("lastServiceDate", a.getLastServiceDate());
            m.put("health", (a.getBatteryPercentage() != null && a.getBatteryPercentage() > 40) ? "EXCELLENT" : "GOOD");
            result.add(m);
        }

        return result;
    }
}
