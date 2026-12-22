package libi.example.Autonomous.robotic.warehouse.service;

import libi.example.Autonomous.robotic.warehouse.dto.BudgetRequest;
import libi.example.Autonomous.robotic.warehouse.entity.Budget;
import libi.example.Autonomous.robotic.warehouse.exception.ResourceNotFoundException;
import libi.example.Autonomous.robotic.warehouse.repository.BudgetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final AuditService auditService;

    public BudgetService(BudgetRepository budgetRepository, AuditService auditService) {
        this.budgetRepository = budgetRepository;
        this.auditService = auditService;
    }

    public List<Budget> getAllBudgets() {
        return budgetRepository.findAll();
    }

    public Budget getBudgetById(Long id) {
        return budgetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found with ID: " + id));
    }

    public List<Budget> getBudgetsByMonth(String month) {
        return budgetRepository.findByBudgetMonth(month);
    }

    @Transactional
    public Budget createBudget(BudgetRequest request) {
        Budget budget = new Budget(request.getHubName(), request.getCategory(), request.getBudgetMonth(),
                request.getPlannedAmount(), request.getActualAmount() != null ? request.getActualAmount() : 0.0);
        Budget saved = budgetRepository.save(budget);
        auditService.logAction(null, "system", "CREATE", "BUDGET", saved.getBudgetId(),
                "Created budget for " + saved.getHubName() + " - " + saved.getCategory() + " (" + saved.getBudgetMonth() + ")");
        return saved;
    }

    @Transactional
    public Budget updateBudget(Long id, BudgetRequest request) {
        Budget existing = getBudgetById(id);
        existing.setHubName(request.getHubName());
        existing.setCategory(request.getCategory());
        existing.setBudgetMonth(request.getBudgetMonth());
        existing.setPlannedAmount(request.getPlannedAmount());
        if (request.getActualAmount() != null) {
            existing.setActualAmount(request.getActualAmount());
        }
        existing.recalculateVariance();
        Budget saved = budgetRepository.save(existing);
        auditService.logAction(null, "system", "UPDATE", "BUDGET", id,
                "Updated budget: " + existing.getCategory());
        return saved;
    }

    @Transactional
    public void recordExpenseAgainstBudget(String category, Double amount) {
        if (amount == null || amount <= 0) return;
        List<Budget> budgets = budgetRepository.findAll();
        for (Budget b : budgets) {
            if (b.getCategory().equalsIgnoreCase(category) || category.toLowerCase().contains(b.getCategory().toLowerCase())) {
                b.setActualAmount(b.getActualAmount() + amount);
                b.recalculateVariance();
                budgetRepository.save(b);
                break;
            }
        }
    }
}

