package libi.example.Autonomous.robotic.warehouse.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class BudgetRequest {
    @NotBlank(message = "Hub name is required")
    private String hubName;

    @NotBlank(message = "Category is required")
    private String category;

    @NotBlank(message = "Budget month is required (YYYY-MM)")
    private String budgetMonth;

    @NotNull(message = "Planned amount is required")
    private Double plannedAmount;

    private Double actualAmount = 0.0;

    public BudgetRequest() {}

    public BudgetRequest(String hubName, String category, String budgetMonth, Double plannedAmount, Double actualAmount) {
        this.hubName = hubName;
        this.category = category;
        this.budgetMonth = budgetMonth;
        this.plannedAmount = plannedAmount;
        this.actualAmount = actualAmount;
    }

    public String getHubName() { return hubName; }
    public void setHubName(String hubName) { this.hubName = hubName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getBudgetMonth() { return budgetMonth; }
    public void setBudgetMonth(String budgetMonth) { this.budgetMonth = budgetMonth; }

    public Double getPlannedAmount() { return plannedAmount; }
    public void setPlannedAmount(Double plannedAmount) { this.plannedAmount = plannedAmount; }

    public Double getActualAmount() { return actualAmount; }
    public void setActualAmount(Double actualAmount) { this.actualAmount = actualAmount; }
}

