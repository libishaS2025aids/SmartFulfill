package libi.example.Autonomous.robotic.warehouse.controller;

import jakarta.validation.Valid;
import libi.example.Autonomous.robotic.warehouse.dto.ApiResponse;
import libi.example.Autonomous.robotic.warehouse.dto.BudgetRequest;
import libi.example.Autonomous.robotic.warehouse.entity.Budget;
import libi.example.Autonomous.robotic.warehouse.service.BudgetService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/budgets")
@CrossOrigin(origins = "*")
public class BudgetController {

    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @GetMapping
    public ApiResponse<List<Budget>> getAllBudgets(@RequestParam(required = false) String month) {
        if (month != null && !month.trim().isEmpty()) {
            return ApiResponse.ok("Budgets for " + month + " retrieved successfully", budgetService.getBudgetsByMonth(month));
        }
        return ApiResponse.ok("All budgets retrieved successfully", budgetService.getAllBudgets());
    }

    @GetMapping("/{id}")
    public ApiResponse<Budget> getBudgetById(@PathVariable Long id) {
        return ApiResponse.ok("Budget details retrieved successfully", budgetService.getBudgetById(id));
    }

    @PostMapping
    public ApiResponse<Budget> createBudget(@Valid @RequestBody BudgetRequest request) {
        Budget created = budgetService.createBudget(request);
        return ApiResponse.ok("Budget created successfully", created);
    }

    @PutMapping("/{id}")
    public ApiResponse<Budget> updateBudget(@PathVariable Long id, @Valid @RequestBody BudgetRequest request) {
        Budget updated = budgetService.updateBudget(id, request);
        return ApiResponse.ok("Budget updated successfully", updated);
    }
}
