package libi.example.Autonomous.robotic.warehouse.repository;

import libi.example.Autonomous.robotic.warehouse.entity.CustomerInvoice;
import libi.example.Autonomous.robotic.warehouse.entity.CustomerInvoiceItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CustomerInvoiceItemRepository extends JpaRepository<CustomerInvoiceItem, Long> {
    List<CustomerInvoiceItem> findByInvoice(CustomerInvoice invoice);
}

