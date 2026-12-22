package libi.example.Autonomous.robotic.warehouse.dto;

public class BalanceSheetDto {
    // Assets
    private double amrFleetAssets;
    private double warehouseInfrastructure;
    private double bankBalance;
    private double accountsReceivable;
    private double inventoryAssetValue;
    private double totalAssets;

    // Liabilities
    private double vendorPayables;
    private double maintenancePayables;
    private double otherPayables;
    private double totalLiabilities;

    // Equity
    private double retainedEarnings;
    private double totalEquity;

    public BalanceSheetDto() {}

    public double getAmrFleetAssets() { return amrFleetAssets; }
    public void setAmrFleetAssets(double amrFleetAssets) { this.amrFleetAssets = amrFleetAssets; }

    public double getWarehouseInfrastructure() { return warehouseInfrastructure; }
    public void setWarehouseInfrastructure(double warehouseInfrastructure) { this.warehouseInfrastructure = warehouseInfrastructure; }

    public double getBankBalance() { return bankBalance; }
    public void setBankBalance(double bankBalance) { this.bankBalance = bankBalance; }

    public double getAccountsReceivable() { return accountsReceivable; }
    public void setAccountsReceivable(double accountsReceivable) { this.accountsReceivable = accountsReceivable; }

    public double getInventoryAssetValue() { return inventoryAssetValue; }
    public void setInventoryAssetValue(double inventoryAssetValue) { this.inventoryAssetValue = inventoryAssetValue; }

    public double getTotalAssets() { return totalAssets; }
    public void setTotalAssets(double totalAssets) { this.totalAssets = totalAssets; }

    public double getVendorPayables() { return vendorPayables; }
    public void setVendorPayables(double vendorPayables) { this.vendorPayables = vendorPayables; }

    public double getMaintenancePayables() { return maintenancePayables; }
    public void setMaintenancePayables(double maintenancePayables) { this.maintenancePayables = maintenancePayables; }

    public double getOtherPayables() { return otherPayables; }
    public void setOtherPayables(double otherPayables) { this.otherPayables = otherPayables; }

    public double getTotalLiabilities() { return totalLiabilities; }
    public void setTotalLiabilities(double totalLiabilities) { this.totalLiabilities = totalLiabilities; }

    public double getRetainedEarnings() { return retainedEarnings; }
    public void setRetainedEarnings(double retainedEarnings) { this.retainedEarnings = retainedEarnings; }

    public double getTotalEquity() { return totalEquity; }
    public void setTotalEquity(double totalEquity) { this.totalEquity = totalEquity; }
}

