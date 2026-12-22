package libi.example.Autonomous.robotic.warehouse.service;

import libi.example.Autonomous.robotic.warehouse.dto.PaymentRequest;
import libi.example.Autonomous.robotic.warehouse.entity.*;
import libi.example.Autonomous.robotic.warehouse.exception.BusinessException;
import libi.example.Autonomous.robotic.warehouse.exception.DuplicateResourceException;
import libi.example.Autonomous.robotic.warehouse.exception.ResourceNotFoundException;
import libi.example.Autonomous.robotic.warehouse.repository.CustomerInvoiceRepository;
import libi.example.Autonomous.robotic.warehouse.repository.PaymentRepository;
import libi.example.Autonomous.robotic.warehouse.repository.VendorBillRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final CustomerInvoiceRepository customerInvoiceRepository;
    private final VendorBillRepository vendorBillRepository;
    private final AccountService accountService;
    private final BudgetService budgetService;
    private final AuditService auditService;

    public PaymentService(PaymentRepository paymentRepository,
                          CustomerInvoiceRepository customerInvoiceRepository,
                          VendorBillRepository vendorBillRepository,
                          AccountService accountService,
                          BudgetService budgetService,
                          AuditService auditService) {
        this.paymentRepository = paymentRepository;
        this.customerInvoiceRepository = customerInvoiceRepository;
        this.vendorBillRepository = vendorBillRepository;
        this.accountService = accountService;
        this.budgetService = budgetService;
        this.auditService = auditService;
    }

    public List<Payment> getAllPayments() {
        return paymentRepository.findAllByOrderByPaymentDateDesc();
    }

    public List<Payment> getPaymentsByType(String type) {
        return paymentRepository.findByPaymentType(type.toUpperCase());
    }

    @Transactional
    public Payment processPayment(PaymentRequest request) {
        String ref = request.getTransactionReference();
        if (ref == null || ref.trim().isEmpty()) {
            ref = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } else {
            ref = ref.trim();
            // Business Rule 7: Duplicate payment references not allowed
            if (paymentRepository.existsByTransactionReference(ref)) {
                throw new DuplicateResourceException("Payment reference already exists: " + ref);
            }
        }

        Payment payment = new Payment(
                request.getPaymentType().toUpperCase(),
                request.getReferenceType().toUpperCase(),
                request.getReferenceId(),
                request.getAmount(),
                request.getPaymentMethod().toUpperCase(),
                ref
        );
        payment.setNotes(request.getNotes());

        if ("CUSTOMER".equalsIgnoreCase(request.getPaymentType())) {
            // Customer payment against invoice
            CustomerInvoice invoice = customerInvoiceRepository.findById(request.getReferenceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Invoice not found with ID: " + request.getReferenceId()));

            double newPaid = (invoice.getPaidAmount() != null ? invoice.getPaidAmount() : 0.0) + request.getAmount();
            invoice.setPaidAmount(newPaid);

            // Business Rule 5: Mark PAID if paid >= total amount
            if (newPaid >= invoice.getTotalAmount()) {
                invoice.setStatus("PAID");
            } else if (newPaid > 0) {
                invoice.setStatus("PARTIALLY_PAID");
            }
            customerInvoiceRepository.save(invoice);

            // Business Rule 8: Create Income Transaction
            accountService.recordTransaction(
                    "PAYMENT_RECEIVED",
                    "INVOICE",
                    invoice.getInvoiceId(),
                    "1030", // Cash/Bank
                    request.getAmount(),
                    0.0,
                    "Customer payment received from " + invoice.getMerchant().getCompanyName() + " for Invoice #" + invoice.getInvoiceNumber()
            );

        } else if ("VENDOR".equalsIgnoreCase(request.getPaymentType())) {
            // Vendor payment against vendor bill
            VendorBill bill = vendorBillRepository.findById(request.getReferenceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Vendor bill not found with ID: " + request.getReferenceId()));

            double newPaid = (bill.getPaidAmount() != null ? bill.getPaidAmount() : 0.0) + request.getAmount();
            bill.setPaidAmount(newPaid);

            // Business Rule 6: Mark PAID if paid >= total amount
            if (newPaid >= bill.getTotalAmount()) {
                bill.setStatus("PAID");
            } else if (newPaid > 0) {
                bill.setStatus("PARTIALLY_PAID");
            }
            vendorBillRepository.save(bill);

            // Business Rule 9: Create Expense Transaction
            accountService.recordTransaction(
                    "PAYMENT_MADE",
                    "VENDOR_BILL",
                    bill.getVendorBillId(),
                    "5030", // Spare Parts Expenses / Creditors
                    0.0,
                    request.getAmount(),
                    "Vendor payment disbursed to " + bill.getVendor().getVendorName() + " for Bill #" + bill.getBillNumber()
            );

            // Also record against Spare Parts or AMR Maintenance Budget
            budgetService.recordExpenseAgainstBudget("Spare Parts", request.getAmount());

        } else {
            throw new BusinessException("Unsupported payment type: " + request.getPaymentType(), "INVALID_PAYMENT_TYPE");
        }

        Payment saved = paymentRepository.save(payment);

        auditService.logAction(null, "system", "PAYMENT", "PAYMENT", saved.getPaymentId(),
                "Processed " + saved.getPaymentType() + " payment of ₹" + saved.getAmount() +
                " (Ref: " + saved.getTransactionReference() + ")");

        return saved;
    }

    @Transactional
    public void deletePayment(Long id) {
        Payment existing = paymentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Payment not found with ID: " + id));
        paymentRepository.delete(existing);
        auditService.logAction(null, "system", "DELETE", "PAYMENT", id,
                "Deleted payment reference: " + existing.getTransactionReference());
    }
}

