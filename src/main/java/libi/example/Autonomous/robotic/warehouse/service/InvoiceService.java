package libi.example.Autonomous.robotic.warehouse.service;

import libi.example.Autonomous.robotic.warehouse.dto.CustomerInvoiceItemRequest;
import libi.example.Autonomous.robotic.warehouse.dto.CustomerInvoiceRequest;
import libi.example.Autonomous.robotic.warehouse.entity.*;
import libi.example.Autonomous.robotic.warehouse.exception.DuplicateResourceException;
import libi.example.Autonomous.robotic.warehouse.exception.ResourceNotFoundException;
import libi.example.Autonomous.robotic.warehouse.repository.CustomerInvoiceRepository;
import libi.example.Autonomous.robotic.warehouse.repository.MerchantRepository;
import libi.example.Autonomous.robotic.warehouse.repository.PickOrderRepository;
import libi.example.Autonomous.robotic.warehouse.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class InvoiceService {

    private final CustomerInvoiceRepository customerInvoiceRepository;
    private final MerchantRepository merchantRepository;
    private final PickOrderRepository pickOrderRepository;
    private final ProductRepository productRepository;
    private final AuditService auditService;

    public InvoiceService(CustomerInvoiceRepository customerInvoiceRepository,
                          MerchantRepository merchantRepository,
                          PickOrderRepository pickOrderRepository,
                          ProductRepository productRepository,
                          AuditService auditService) {
        this.customerInvoiceRepository = customerInvoiceRepository;
        this.merchantRepository = merchantRepository;
        this.pickOrderRepository = pickOrderRepository;
        this.productRepository = productRepository;
        this.auditService = auditService;
    }

    public List<CustomerInvoice> getAllInvoices() {
        return customerInvoiceRepository.findAllByOrderByInvoiceDateDesc();
    }

    public CustomerInvoice getInvoiceById(Long id) {
        return customerInvoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer invoice not found with ID: " + id));
    }

    public CustomerInvoice getInvoiceByNumber(String invoiceNumber) {
        return customerInvoiceRepository.findByInvoiceNumber(invoiceNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Customer invoice not found with number: " + invoiceNumber));
    }

    @Transactional
    public CustomerInvoice createInvoice(CustomerInvoiceRequest request) {
        Merchant merchant = merchantRepository.findById(request.getMerchantId())
                .orElseThrow(() -> new ResourceNotFoundException("Merchant not found with ID: " + request.getMerchantId()));

        PickOrder pickOrder = null;
        if (request.getPickOrderId() != null) {
            pickOrder = pickOrderRepository.findById(request.getPickOrderId()).orElse(null);
        }

        String invNumber = "INV-" + (pickOrder != null ? "PO" + pickOrder.getPickOrderId() + "-" : "") + System.currentTimeMillis() % 1000000;
        LocalDate dueDate = request.getDueDate() != null ? request.getDueDate() : LocalDate.now().plusDays(15);

        CustomerInvoice invoice = new CustomerInvoice(invNumber, merchant, pickOrder, dueDate);
        invoice.setTax(request.getTax() != null ? request.getTax() : 0.0);

        for (CustomerInvoiceItemRequest itemReq : request.getItems()) {
            Product product = null;
            if (itemReq.getProductId() != null) {
                product = productRepository.findById(itemReq.getProductId()).orElse(null);
            }
            CustomerInvoiceItem item = new CustomerInvoiceItem(invoice, product, itemReq.getDescription(),
                    itemReq.getQuantity(), itemReq.getUnitPrice());
            invoice.addItem(item);
        }

        invoice.setStatus("ISSUED");
        CustomerInvoice saved = customerInvoiceRepository.save(invoice);

        auditService.logAction(null, "system", "CREATE", "INVOICE", saved.getInvoiceId(),
                "Created invoice " + saved.getInvoiceNumber() + " for " + merchant.getCompanyName() +
                " total: ₹" + saved.getTotalAmount());

        return saved;
    }

    @Transactional
    public CustomerInvoice generateInvoiceForPickOrder(Long pickOrderId) {
        PickOrder pickOrder = pickOrderRepository.findById(pickOrderId)
                .orElseThrow(() -> new ResourceNotFoundException("Pick order not found with ID: " + pickOrderId));

        // Create standard fulfillment invoice
        // e.g. Pick & Pack Service: 5 x ₹20 = ₹100, Micro-Fulfillment Bin Storage = ₹500
        String invNumber = "INV-" + java.util.UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        CustomerInvoice invoice = new CustomerInvoice(invNumber, pickOrder.getMerchant(), pickOrder, LocalDate.now().plusDays(15));
        invoice.setTax(0.0);

        // Pick & pack service charge
        Product pickPackProduct = productRepository.findByProductCode("P001").orElse(null);
        double pickRate = pickPackProduct != null ? pickPackProduct.getUnitPrice() : 20.0;
        int totalItems = pickOrder.getTotalItems() != null ? pickOrder.getTotalItems() : 1;
        invoice.addItem(new CustomerInvoiceItem(invoice, pickPackProduct, "Autonomous Pick & Pack Service (" + totalItems + " units)", totalItems, pickRate));

        // Bin storage charge
        Product storageProduct = productRepository.findByProductCode("P002").orElse(null);
        double storageRate = storageProduct != null ? storageProduct.getUnitPrice() : 500.0;
        invoice.addItem(new CustomerInvoiceItem(invoice, storageProduct, "Micro-Fulfillment Bin Storage Service (Monthly)", 1, storageRate));

        invoice.setStatus("ISSUED");
        CustomerInvoice saved = customerInvoiceRepository.save(invoice);

        auditService.logAction(null, "system", "GENERATE_INVOICE", "PICK_ORDER", pickOrderId,
                "Generated customer invoice " + saved.getInvoiceNumber() + " for pick order #" + pickOrderId);

        return saved;
    }

    @Transactional
    public CustomerInvoice issueInvoice(Long id) {
        CustomerInvoice invoice = getInvoiceById(id);
        invoice.setStatus("ISSUED");
        return customerInvoiceRepository.save(invoice);
    }

    @Transactional
    public void deleteInvoice(Long id) {
        CustomerInvoice existing = getInvoiceById(id);
        customerInvoiceRepository.delete(existing);
        auditService.logAction(null, "system", "DELETE", "CUSTOMER_INVOICE", id,
                "Deleted customer invoice: " + existing.getInvoiceNumber());
    }
}

