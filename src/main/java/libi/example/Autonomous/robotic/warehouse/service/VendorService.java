package libi.example.Autonomous.robotic.warehouse.service;

import libi.example.Autonomous.robotic.warehouse.entity.PurchaseOrder;
import libi.example.Autonomous.robotic.warehouse.entity.Vendor;
import libi.example.Autonomous.robotic.warehouse.entity.VendorBill;
import libi.example.Autonomous.robotic.warehouse.exception.ResourceNotFoundException;
import libi.example.Autonomous.robotic.warehouse.repository.PurchaseOrderRepository;
import libi.example.Autonomous.robotic.warehouse.repository.VendorBillRepository;
import libi.example.Autonomous.robotic.warehouse.repository.VendorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class VendorService {

    private final VendorRepository vendorRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final VendorBillRepository vendorBillRepository;
    private final AuditService auditService;

    public VendorService(VendorRepository vendorRepository,
                         PurchaseOrderRepository purchaseOrderRepository,
                         VendorBillRepository vendorBillRepository,
                         AuditService auditService) {
        this.vendorRepository = vendorRepository;
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.vendorBillRepository = vendorBillRepository;
        this.auditService = auditService;
    }

    public List<Vendor> getAllVendors() {
        return vendorRepository.findAll();
    }

    public Vendor getVendorById(Long id) {
        return vendorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found with ID: " + id));
    }

    @Transactional
    public Vendor createVendor(Vendor vendor) {
        Vendor saved = vendorRepository.save(vendor);
        auditService.logAction(null, "system", "CREATE", "VENDOR", saved.getVendorId(),
                "Created vendor: " + saved.getVendorName());
        return saved;
    }

    @Transactional
    public Vendor updateVendor(Long id, Vendor updated) {
        Vendor existing = getVendorById(id);
        existing.setVendorName(updated.getVendorName());
        existing.setContactPerson(updated.getContactPerson());
        existing.setPhone(updated.getPhone());
        existing.setEmail(updated.getEmail());
        existing.setAddress(updated.getAddress());
        existing.setCity(updated.getCity());
        if (updated.getStatus() != null) {
            existing.setStatus(updated.getStatus());
        }
        auditService.logAction(null, "system", "UPDATE", "VENDOR", id,
                "Updated vendor: " + existing.getVendorName());
        return vendorRepository.save(existing);
    }

    @Transactional
    public void deleteVendor(Long id) {
        Vendor existing = getVendorById(id);
        vendorRepository.delete(existing);
        auditService.logAction(null, "system", "DELETE", "VENDOR", id,
                "Deleted vendor: " + existing.getVendorName());
    }

    public List<Vendor> searchVendors(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllVendors();
        }
        return vendorRepository.search(query.trim());
    }

    public Map<String, Object> getVendorDetails(Long id) {
        Vendor vendor = getVendorById(id);
        List<PurchaseOrder> pos = purchaseOrderRepository.findByVendor(vendor);
        List<VendorBill> bills = vendorBillRepository.findByVendor(vendor);

        double totalBilled = bills.stream().mapToDouble(VendorBill::getTotalAmount).sum();
        double totalPaid = bills.stream().mapToDouble(VendorBill::getPaidAmount).sum();
        double outstanding = Math.max(0.0, totalBilled - totalPaid);

        Map<String, Object> details = new HashMap<>();
        details.put("vendor", vendor);
        details.put("totalPurchaseOrders", pos.size());
        details.put("totalBilled", totalBilled);
        details.put("totalPaid", totalPaid);
        details.put("outstandingAmount", outstanding);
        details.put("purchaseOrders", pos);
        details.put("bills", bills);

        return details;
    }
}

