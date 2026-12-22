package libi.example.Autonomous.robotic.warehouse.repository;

import libi.example.Autonomous.robotic.warehouse.entity.Merchant;
import libi.example.Autonomous.robotic.warehouse.entity.PickOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PickOrderRepository extends JpaRepository<PickOrder, Long> {
    List<PickOrder> findByMerchant(Merchant merchant);
    List<PickOrder> findByStatus(String status);
    List<PickOrder> findAllByOrderByOrderDateDesc();
    List<PickOrder> findTop10ByOrderByOrderDateDesc();

    @Query("SELECT COUNT(p) FROM PickOrder p WHERE p.orderDate >= :startOfDay")
    Long countTodayOrders(LocalDateTime startOfDay);

    @Query("SELECT COUNT(p) FROM PickOrder p WHERE p.status NOT IN ('COMPLETED', 'CANCELLED')")
    Long countPendingOrders();

    @Query("SELECT CAST(p.orderDate AS date), COUNT(p) FROM PickOrder p GROUP BY CAST(p.orderDate AS date) ORDER BY CAST(p.orderDate AS date) DESC")
    List<Object[]> getPickOrdersByDay();
}

