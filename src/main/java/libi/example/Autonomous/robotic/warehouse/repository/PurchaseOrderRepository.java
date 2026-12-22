package libi.example.Autonomous.robotic.warehouse.repository;

import libi.example.Autonomous.robotic.warehouse.entity.PurchaseOrder;
import libi.example.Autonomous.robotic.warehouse.entity.Vendor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {
    Optional<PurchaseOrder> findByPoNumber(String poNumber);
    boolean existsByPoNumber(String poNumber);
    List<PurchaseOrder> findByVendor(Vendor vendor);
    List<PurchaseOrder> findByStatus(String status);
    List<PurchaseOrder> findAllByOrderByPoDateDesc();
}

