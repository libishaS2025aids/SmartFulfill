package libi.example.Autonomous.robotic.warehouse.service;

import libi.example.Autonomous.robotic.warehouse.entity.CustomerInvoice;
import libi.example.Autonomous.robotic.warehouse.entity.Merchant;
import libi.example.Autonomous.robotic.warehouse.entity.PickOrder;
import libi.example.Autonomous.robotic.warehouse.exception.ResourceNotFoundException;
import libi.example.Autonomous.robotic.warehouse.repository.CustomerInvoiceRepository;
import libi.example.Autonomous.robotic.warehouse.repository.MerchantRepository;
import libi.example.Autonomous.robotic.warehouse.repository.PickOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MerchantService {

    private final MerchantRepository merchantRepository;
    private final PickOrderRepository pickOrderRepository;
    private final CustomerInvoiceRepository customerInvoiceRepository;
    private final AuditService auditService;

    public MerchantService(MerchantRepository merchantRepository,
                           PickOrderRepository pickOrderRepository,
                           CustomerInvoiceRepository customerInvoiceRepository,
                           AuditService auditService) {
        this.merchantRepository = merchantRepository;
        this.pickOrderRepository = pickOrderRepository;
        this.customerInvoiceRepository = customerInvoiceRepository;
        this.auditService = auditService;
    }

    public List<Merchant> getAllMerchants() {
        return merchantRepository.findAll();
    }

    public Merchant getMerchantById(Long id) {
        return merchantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Merchant not found with ID: " + id));
    }

    @Transactional
    public Merchant createMerchant(Merchant merchant) {
        Merchant saved = merchantRepository.save(merchant);
        auditService.logAction(null, "system", "CREATE", "MERCHANT", saved.getMerchantId(),
                "Created merchant " + saved.getCompanyName());
        return saved;
    }

    @Transactional
    public Merchant updateMerchant(Long id, Merchant updated) {
        Merchant existing = getMerchantById(id);
        existing.setCompanyName(updated.getCompanyName());
        existing.setContactPerson(updated.getContactPerson());
        existing.setPhone(updated.getPhone());
        existing.setEmail(updated.getEmail());
        existing.setAddress(updated.getAddress());
        existing.setCity(updated.getCity());
        if (updated.getStatus() != null) {
            existing.setStatus(updated.getStatus());
        }
        auditService.logAction(null, "system", "UPDATE", "MERCHANT", id,
                "Updated merchant details: " + existing.getCompanyName());
        return merchantRepository.save(existing);
    }

    @Transactional
    public void deleteMerchant(Long id) {
        Merchant existing = getMerchantById(id);
        merchantRepository.delete(existing);
        auditService.logAction(null, "system", "DELETE", "MERCHANT", id,
                "Deleted merchant: " + existing.getCompanyName());
    }

    public List<Merchant> searchMerchants(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllMerchants();
        }
        return merchantRepository.search(query.trim());
    }

    public Map<String, Object> getMerchantDetails(Long id) {
        Merchant merchant = getMerchantById(id);
        List<PickOrder> orders = pickOrderRepository.findByMerchant(merchant);
        List<CustomerInvoice> invoices = customerInvoiceRepository.findByMerchant(merchant);

        long totalOrders = orders.size();
        long completedOrders = orders.stream().filter(o -> "COMPLETED".equalsIgnoreCase(o.getStatus())).count();
        long pendingOrders = orders.stream().filter(o -> !"COMPLETED".equalsIgnoreCase(o.getStatus()) && !"CANCELLED".equalsIgnoreCase(o.getStatus())).count();

        double totalBilled = invoices.stream().mapToDouble(CustomerInvoice::getTotalAmount).sum();
        double totalPaid = invoices.stream().mapToDouble(CustomerInvoice::getPaidAmount).sum();
        double outstanding = Math.max(0.0, totalBilled - totalPaid);

        Map<String, Object> details = new HashMap<>();
        details.put("merchant", merchant);
        details.put("totalOrders", totalOrders);
        details.put("completedOrders", completedOrders);
        details.put("pendingOrders", pendingOrders);
        details.put("totalBilled", totalBilled);
        details.put("totalPaid", totalPaid);
        details.put("outstandingAmount", outstanding);
        details.put("recentOrders", orders);
        details.put("invoices", invoices);

        return details;
    }
}

