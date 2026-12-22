package libi.example.Autonomous.robotic.warehouse.repository;

import libi.example.Autonomous.robotic.warehouse.entity.Merchant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MerchantRepository extends JpaRepository<Merchant, Long> {
    List<Merchant> findByStatus(String status);
    
    @Query("SELECT m FROM Merchant m WHERE LOWER(m.companyName) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(m.email) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(m.contactPerson) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Merchant> search(@Param("query") String query);
}

