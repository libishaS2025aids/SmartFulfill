package libi.example.Autonomous.robotic.warehouse.repository;

import libi.example.Autonomous.robotic.warehouse.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByTransactionReference(String transactionReference);
    boolean existsByTransactionReference(String transactionReference);
    List<Payment> findByPaymentType(String paymentType);
    List<Payment> findByReferenceTypeAndReferenceId(String referenceType, Long referenceId);
    List<Payment> findAllByOrderByPaymentDateDesc();
    List<Payment> findTop10ByOrderByPaymentDateDesc();
}

