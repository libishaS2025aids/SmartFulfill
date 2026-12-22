package libi.example.Autonomous.robotic.warehouse.repository;

import libi.example.Autonomous.robotic.warehouse.entity.Amr;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface AmrRepository extends JpaRepository<Amr, Long> {
    Optional<Amr> findByRobotCode(String robotCode);
    boolean existsByRobotCode(String robotCode);
    List<Amr> findByStatus(String status);

    @Query("SELECT a FROM Amr a WHERE UPPER(a.status) = 'AVAILABLE' AND a.batteryPercentage >= 30 ORDER BY a.batteryPercentage DESC")
    List<Amr> findAvailableRobotsForAssignment();

    @Query("SELECT a.status, COUNT(a) FROM Amr a GROUP BY a.status")
    List<Object[]> getRobotStatusCounts();
}

