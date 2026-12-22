package libi.example.Autonomous.robotic.warehouse.repository;

import libi.example.Autonomous.robotic.warehouse.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByTransactionType(String transactionType);
    List<Transaction> findAllByOrderByTransactionDateDesc();
    List<Transaction> findTop10ByOrderByTransactionDateDesc();
    List<Transaction> findByTransactionDateBetweenOrderByTransactionDateDesc(LocalDateTime start, LocalDateTime end);

    @Query("SELECT t.account.accountType, SUM(t.debit), SUM(t.credit) FROM Transaction t GROUP BY t.account.accountType")
    List<Object[]> getTotalsByAccountType();
}

