package libi.example.Autonomous.robotic.warehouse.repository;

import libi.example.Autonomous.robotic.warehouse.entity.Vendor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface VendorRepository extends JpaRepository<Vendor, Long> {
    List<Vendor> findByStatus(String status);

    @Query("SELECT v FROM Vendor v WHERE LOWER(v.vendorName) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(v.email) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(v.contactPerson) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Vendor> search(@Param("query") String query);
}

