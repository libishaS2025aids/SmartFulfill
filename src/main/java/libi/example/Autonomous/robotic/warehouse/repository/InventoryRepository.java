package libi.example.Autonomous.robotic.warehouse.repository;

import libi.example.Autonomous.robotic.warehouse.entity.Inventory;
import libi.example.Autonomous.robotic.warehouse.entity.Product;
import libi.example.Autonomous.robotic.warehouse.entity.WarehouseBin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    Optional<Inventory> findByProductAndBin(Product product, WarehouseBin bin);
    List<Inventory> findByProduct(Product product);
    List<Inventory> findByBin(WarehouseBin bin);

    @Query("SELECT i FROM Inventory i WHERE i.product.productId = :productId AND (i.quantity - i.reservedQuantity) > 0 ORDER BY (i.quantity - i.reservedQuantity) DESC")
    List<Inventory> findAvailableInventoryForProduct(Long productId);

    @Query("SELECT i FROM Inventory i WHERE i.quantity <= i.product.reorderLevel")
    List<Inventory> findLowStockInventory();

    @Query("SELECT SUM(i.quantity * i.product.unitPrice) FROM Inventory i WHERE i.product.productType = 'GOODS'")
    Double calculateTotalInventoryValuation();

    @Query("SELECT SUM(i.quantity) FROM Inventory i")
    Long sumTotalInventoryUnits();
}

