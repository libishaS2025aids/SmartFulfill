package libi.example.Autonomous.robotic.warehouse.repository;

import libi.example.Autonomous.robotic.warehouse.entity.PickOrder;
import libi.example.Autonomous.robotic.warehouse.entity.PickOrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PickOrderItemRepository extends JpaRepository<PickOrderItem, Long> {
    List<PickOrderItem> findByPickOrder(PickOrder pickOrder);
}

