package libi.example.Autonomous.robotic.warehouse.repository;

import libi.example.Autonomous.robotic.warehouse.entity.Budget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface BudgetRepository extends JpaRepository<Budget, Long> {
    List<Budget> findByHubName(String hubName);
    List<Budget> findByBudgetMonth(String budgetMonth);
    Optional<Budget> findByHubNameAndCategoryAndBudgetMonth(String hubName, String category, String budgetMonth);

    @Query("SELECT SUM(b.plannedAmount), SUM(b.actualAmount) FROM Budget b WHERE b.budgetMonth = :month")
    List<Object[]> getMonthlyBudgetTotals(String month);
}

