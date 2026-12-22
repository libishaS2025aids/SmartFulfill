package libi.example.Autonomous.robotic.warehouse.dto;

import java.util.Map;

public class ProfitLossDto {
    private double pickAndPackRevenue;
    private double storageRevenue;
    private double otherRevenue;
    private double totalRevenue;

    private double amrMaintenanceExpense;
    private double electricityExpense;
    private double sparePartsExpense;
    private double otherExpense;
    private double totalExpenses;

    private double netProfit;
    private double profitMarginPercentage;

    private Map<String, Double> revenueBreakdown;
    private Map<String, Double> expenseBreakdown;

    public ProfitLossDto() {}

    public double getPickAndPackRevenue() { return pickAndPackRevenue; }
    public void setPickAndPackRevenue(double pickAndPackRevenue) { this.pickAndPackRevenue = pickAndPackRevenue; }

    public double getStorageRevenue() { return storageRevenue; }
    public void setStorageRevenue(double storageRevenue) { this.storageRevenue = storageRevenue; }

    public double getOtherRevenue() { return otherRevenue; }
    public void setOtherRevenue(double otherRevenue) { this.otherRevenue = otherRevenue; }

    public double getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(double totalRevenue) { this.totalRevenue = totalRevenue; }

    public double getAmrMaintenanceExpense() { return amrMaintenanceExpense; }
    public void setAmrMaintenanceExpense(double amrMaintenanceExpense) { this.amrMaintenanceExpense = amrMaintenanceExpense; }

    public double getElectricityExpense() { return electricityExpense; }
    public void setElectricityExpense(double electricityExpense) { this.electricityExpense = electricityExpense; }

    public double getSparePartsExpense() { return sparePartsExpense; }
    public void setSparePartsExpense(double sparePartsExpense) { this.sparePartsExpense = sparePartsExpense; }

    public double getOtherExpense() { return otherExpense; }
    public void setOtherExpense(double otherExpense) { this.otherExpense = otherExpense; }

    public double getTotalExpenses() { return totalExpenses; }
    public void setTotalExpenses(double totalExpenses) { this.totalExpenses = totalExpenses; }

    public double getNetProfit() { return netProfit; }
    public void setNetProfit(double netProfit) { this.netProfit = netProfit; }

    public double getProfitMarginPercentage() { return profitMarginPercentage; }
    public void setProfitMarginPercentage(double profitMarginPercentage) { this.profitMarginPercentage = profitMarginPercentage; }

    public Map<String, Double> getRevenueBreakdown() { return revenueBreakdown; }
    public void setRevenueBreakdown(Map<String, Double> revenueBreakdown) { this.revenueBreakdown = revenueBreakdown; }

    public Map<String, Double> getExpenseBreakdown() { return expenseBreakdown; }
    public void setExpenseBreakdown(Map<String, Double> expenseBreakdown) { this.expenseBreakdown = expenseBreakdown; }
}

