package libi.example.Autonomous.robotic.warehouse.repository;

import libi.example.Autonomous.robotic.warehouse.entity.Vendor;
import libi.example.Autonomous.robotic.warehouse.entity.VendorBill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface VendorBillRepository extends JpaRepository<VendorBill, Long> {
    Optional<VendorBill> findByBillNumber(String billNumber);
    boolean existsByBillNumber(String billNumber);
    List<VendorBill> findByVendor(Vendor vendor);
    List<VendorBill> findByStatus(String status);
    List<VendorBill> findAllByOrderByBillDateDesc();

    @Query("SELECT SUM(b.totalAmount) FROM VendorBill b WHERE b.status != 'CANCELLED'")
    Double calculateTotalExpenses();

    @Query("SELECT SUM(b.totalAmount - b.paidAmount) FROM VendorBill b WHERE b.status IN ('UNPAID', 'PARTIALLY_PAID', 'OVERDUE')")
    Double calculateOutstandingPayables();

    @Query("SELECT SUM(b.paidAmount) FROM VendorBill b WHERE b.status != 'CANCELLED'")
    Double calculateTotalPaidExpenses();
}

