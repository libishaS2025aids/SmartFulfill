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

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class VendorBillService {

    private final VendorBillRepository vendorBillRepository;
    private final VendorRepository vendorRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final AuditService auditService;

    public VendorBillService(VendorBillRepository vendorBillRepository,
                             VendorRepository vendorRepository,
                             PurchaseOrderRepository purchaseOrderRepository,
                             AuditService auditService) {
        this.vendorBillRepository = vendorBillRepository;
        this.vendorRepository = vendorRepository;
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.auditService = auditService;
    }

    public List<VendorBill> getAllBills() {
        return vendorBillRepository.findAllByOrderByBillDateDesc();
    }

    public VendorBill getBillById(Long id) {
        return vendorBillRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor bill not found with ID: " + id));
    }

    public VendorBill getBillByNumber(String billNumber) {
        return vendorBillRepository.findByBillNumber(billNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor bill not found with number: " + billNumber));
    }

    @Transactional
    public VendorBill createBill(Long vendorId, Long purchaseOrderId, Double totalAmount, LocalDate dueDate) {
        Vendor vendor = vendorRepository.findById(vendorId)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found with ID: " + vendorId));

        PurchaseOrder po = null;
        if (purchaseOrderId != null) {
            po = purchaseOrderRepository.findById(purchaseOrderId).orElse(null);
        }

        String billNo = "BILL-" + java.util.UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        VendorBill bill = new VendorBill(billNo, vendor, po, totalAmount, dueDate != null ? dueDate : LocalDate.now().plusDays(30));
        VendorBill saved = vendorBillRepository.save(bill);

        auditService.logAction(null, "system", "CREATE", "VENDOR_BILL", saved.getVendorBillId(),
                "Created vendor bill " + saved.getBillNumber() + " for " + vendor.getVendorName() + " total: ₹" + totalAmount);

        return saved;
    }

    @Transactional
    public VendorBill generateBillForPurchaseOrder(PurchaseOrder po) {
        String billNo = "BILL-" + po.getPoNumber();
        VendorBill bill = new VendorBill(billNo, po.getVendor(), po, po.getTotalAmount(), LocalDate.now().plusDays(30));
        VendorBill saved = vendorBillRepository.save(bill);

        auditService.logAction(null, "system", "GENERATE_BILL", "PURCHASE_ORDER", po.getPurchaseOrderId(),
                "Generated vendor bill " + saved.getBillNumber() + " for PO #" + po.getPoNumber());

        return saved;
    }
}

