package libi.example.Autonomous.robotic.warehouse.repository;

import libi.example.Autonomous.robotic.warehouse.entity.WarehouseBin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface WarehouseBinRepository extends JpaRepository<WarehouseBin, Long> {
    Optional<WarehouseBin> findByBinCode(String binCode);
    boolean existsByBinCode(String binCode);
    List<WarehouseBin> findByStatus(String status);
    List<WarehouseBin> findAllByOrderByBinCodeAsc();
}

