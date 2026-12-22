package libi.example.Autonomous.robotic.warehouse.dto;

import libi.example.Autonomous.robotic.warehouse.entity.PickOrder;
import libi.example.Autonomous.robotic.warehouse.entity.Product;
import libi.example.Autonomous.robotic.warehouse.entity.Transaction;

import java.util.List;
import java.util.Map;

public class DashboardSummaryDto {
    // Admin Operations KPIs
    private long totalAmrs;
    private long availableAmrs;
    private long busyAmrs;
    private long chargingAmrs;
    private long maintenanceAmrs;
    private long totalInventoryUnits;
    private double totalInventoryValuation;
    private long todayPickOrders;
    private long pendingOrders;
    private long lowStockCount;

    // Accountant Financial KPIs
    private double totalRevenue;
    private double totalExpenses;
    private double outstandingCustomerInvoices;
    private double outstandingVendorBills;
    private double monthlyProfit;
    private double budgetUtilization;

    // Recent data feeds
    private List<PickOrder> recentPickOrders;
    private List<Transaction> recentTransactions;
    private List<Product> lowStockProducts;

    // Chart dataset placeholders / aggregations
    private Map<String, Long> robotStatusDistribution;
    private Map<String, Double> monthlyRevenueVsExpense;
    private Map<String, Long> pickOrdersByDay;
    private Map<String, Long> inventoryByCategory;

    public DashboardSummaryDto() {}

    public long getTotalAmrs() { return totalAmrs; }
    public void setTotalAmrs(long totalAmrs) { this.totalAmrs = totalAmrs; }

    public long getAvailableAmrs() { return availableAmrs; }
    public void setAvailableAmrs(long availableAmrs) { this.availableAmrs = availableAmrs; }

    public long getBusyAmrs() { return busyAmrs; }
    public void setBusyAmrs(long busyAmrs) { this.busyAmrs = busyAmrs; }

    public long getChargingAmrs() { return chargingAmrs; }
    public void setChargingAmrs(long chargingAmrs) { this.chargingAmrs = chargingAmrs; }

    public long getMaintenanceAmrs() { return maintenanceAmrs; }
    public void setMaintenanceAmrs(long maintenanceAmrs) { this.maintenanceAmrs = maintenanceAmrs; }

    public long getTotalInventoryUnits() { return totalInventoryUnits; }
    public void setTotalInventoryUnits(long totalInventoryUnits) { this.totalInventoryUnits = totalInventoryUnits; }

    public double getTotalInventoryValuation() { return totalInventoryValuation; }
    public void setTotalInventoryValuation(double totalInventoryValuation) { this.totalInventoryValuation = totalInventoryValuation; }

    public long getTodayPickOrders() { return todayPickOrders; }
    public void setTodayPickOrders(long todayPickOrders) { this.todayPickOrders = todayPickOrders; }

    public long getPendingOrders() { return pendingOrders; }
    public void setPendingOrders(long pendingOrders) { this.pendingOrders = pendingOrders; }

    public long getLowStockCount() { return lowStockCount; }
    public void setLowStockCount(long lowStockCount) { this.lowStockCount = lowStockCount; }

    public double getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(double totalRevenue) { this.totalRevenue = totalRevenue; }

    public double getTotalExpenses() { return totalExpenses; }
    public void setTotalExpenses(double totalExpenses) { this.totalExpenses = totalExpenses; }

    public double getOutstandingCustomerInvoices() { return outstandingCustomerInvoices; }
    public void setOutstandingCustomerInvoices(double outstandingCustomerInvoices) { this.outstandingCustomerInvoices = outstandingCustomerInvoices; }

    public double getOutstandingVendorBills() { return outstandingVendorBills; }
    public void setOutstandingVendorBills(double outstandingVendorBills) { this.outstandingVendorBills = outstandingVendorBills; }

    public double getMonthlyProfit() { return monthlyProfit; }
    public void setMonthlyProfit(double monthlyProfit) { this.monthlyProfit = monthlyProfit; }

    public double getBudgetUtilization() { return budgetUtilization; }
    public void setBudgetUtilization(double budgetUtilization) { this.budgetUtilization = budgetUtilization; }

    public List<PickOrder> getRecentPickOrders() { return recentPickOrders; }
    public void setRecentPickOrders(List<PickOrder> recentPickOrders) { this.recentPickOrders = recentPickOrders; }

    public List<Transaction> getRecentTransactions() { return recentTransactions; }
    public void setRecentTransactions(List<Transaction> recentTransactions) { this.recentTransactions = recentTransactions; }

    public List<Product> getLowStockProducts() { return lowStockProducts; }
    public void setLowStockProducts(List<Product> lowStockProducts) { this.lowStockProducts = lowStockProducts; }

    public Map<String, Long> getRobotStatusDistribution() { return robotStatusDistribution; }
    public void setRobotStatusDistribution(Map<String, Long> robotStatusDistribution) { this.robotStatusDistribution = robotStatusDistribution; }

    public Map<String, Double> getMonthlyRevenueVsExpense() { return monthlyRevenueVsExpense; }
    public void setMonthlyRevenueVsExpense(Map<String, Double> monthlyRevenueVsExpense) { this.monthlyRevenueVsExpense = monthlyRevenueVsExpense; }

    public Map<String, Long> getPickOrdersByDay() { return pickOrdersByDay; }
    public void setPickOrdersByDay(Map<String, Long> pickOrdersByDay) { this.pickOrdersByDay = pickOrdersByDay; }

    public Map<String, Long> getInventoryByCategory() { return inventoryByCategory; }
    public void setInventoryByCategory(Map<String, Long> inventoryByCategory) { this.inventoryByCategory = inventoryByCategory; }
}

