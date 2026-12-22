package libi.example.Autonomous.robotic.warehouse.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "budgets")
public class Budget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "budget_id")
    private Long budgetId;

    @Column(name = "hub_name", nullable = false)
    private String hubName = "Automated Hub Sector 2";

    @Column(nullable = false)
    private String category; // AMR Maintenance, Electricity, Spare Parts, Operations

    @Column(name = "budget_month", nullable = false)
    private String budgetMonth; // e.g., 2026-09

    @Column(name = "planned_amount", nullable = false)
    private Double plannedAmount = 0.0;

    @Column(name = "actual_amount", nullable = false)
    private Double actualAmount = 0.0;

    @Column(nullable = false)
    private Double variance = 0.0; // planned - actual

    @Column(nullable = false)
    private String status = "ON_TRACK"; // ON_TRACK, OVER_BUDGET, UNDER_BUDGET

    public Budget() {}

    public Budget(String hubName, String category, String budgetMonth, Double plannedAmount, Double actualAmount) {
        this.hubName = hubName;
        this.category = category;
        this.budgetMonth = budgetMonth;
        this.plannedAmount = plannedAmount;
        this.actualAmount = actualAmount;
        recalculateVariance();
    }

    public Long getBudgetId() { return budgetId; }
    public void setBudgetId(Long budgetId) { this.budgetId = budgetId; }

    public String getHubName() { return hubName; }
    public void setHubName(String hubName) { this.hubName = hubName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getBudgetMonth() { return budgetMonth; }
    public void setBudgetMonth(String budgetMonth) { this.budgetMonth = budgetMonth; }

    public Double getPlannedAmount() { return plannedAmount; }
    public void setPlannedAmount(Double plannedAmount) {
        this.plannedAmount = plannedAmount;
        recalculateVariance();
    }

    public Double getActualAmount() { return actualAmount; }
    public void setActualAmount(Double actualAmount) {
        this.actualAmount = actualAmount;
        recalculateVariance();
    }

    public Double getVariance() { return variance; }
    public void setVariance(Double variance) { this.variance = variance; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Double getUtilizationPercentage() {
        if (plannedAmount == null || plannedAmount == 0.0) return 0.0;
        return Math.round(((actualAmount != null ? actualAmount : 0.0) / plannedAmount) * 1000.0) / 10.0;
    }

    public void recalculateVariance() {
        double plan = this.plannedAmount != null ? this.plannedAmount : 0.0;
        double act = this.actualAmount != null ? this.actualAmount : 0.0;
        this.variance = plan - act;
        if (act > plan) {
            this.status = "OVER_BUDGET";
        } else if (act >= plan * 0.8) {
            this.status = "ON_TRACK";
        } else {
            this.status = "UNDER_BUDGET";
        }
    }
}

