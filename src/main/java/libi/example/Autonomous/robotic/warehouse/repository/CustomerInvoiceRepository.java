package libi.example.Autonomous.robotic.warehouse.repository;

import libi.example.Autonomous.robotic.warehouse.entity.CustomerInvoice;
import libi.example.Autonomous.robotic.warehouse.entity.Merchant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerInvoiceRepository extends JpaRepository<CustomerInvoice, Long> {
    Optional<CustomerInvoice> findByInvoiceNumber(String invoiceNumber);
    boolean existsByInvoiceNumber(String invoiceNumber);
    List<CustomerInvoice> findByMerchant(Merchant merchant);
    List<CustomerInvoice> findByStatus(String status);
    List<CustomerInvoice> findAllByOrderByInvoiceDateDesc();

    @Query("SELECT SUM(i.totalAmount) FROM CustomerInvoice i WHERE i.status != 'CANCELLED'")
    Double calculateTotalRevenue();

    @Query("SELECT SUM(i.totalAmount - i.paidAmount) FROM CustomerInvoice i WHERE i.status IN ('ISSUED', 'PARTIALLY_PAID', 'OVERDUE')")
    Double calculateOutstandingReceivables();

    @Query("SELECT SUM(i.paidAmount) FROM CustomerInvoice i WHERE i.status != 'CANCELLED'")
    Double calculateTotalCollectedRevenue();
}

