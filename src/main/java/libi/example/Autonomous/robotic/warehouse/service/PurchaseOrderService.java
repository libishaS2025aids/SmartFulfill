package libi.example.Autonomous.robotic.warehouse.service;

import libi.example.Autonomous.robotic.warehouse.dto.PurchaseOrderItemRequest;
import libi.example.Autonomous.robotic.warehouse.dto.PurchaseOrderRequest;
import libi.example.Autonomous.robotic.warehouse.entity.*;
import libi.example.Autonomous.robotic.warehouse.exception.BusinessException;
import libi.example.Autonomous.robotic.warehouse.exception.ResourceNotFoundException;
import libi.example.Autonomous.robotic.warehouse.repository.ProductRepository;
import libi.example.Autonomous.robotic.warehouse.repository.PurchaseOrderRepository;
import libi.example.Autonomous.robotic.warehouse.repository.VendorRepository;
import libi.example.Autonomous.robotic.warehouse.repository.WarehouseBinRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class PurchaseOrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final VendorRepository vendorRepository;
    private final ProductRepository productRepository;
    private final WarehouseBinRepository warehouseBinRepository;
    private final InventoryService inventoryService;
    private final VendorBillService vendorBillService;
    private final AuditService auditService;

    public PurchaseOrderService(PurchaseOrderRepository purchaseOrderRepository,
                                VendorRepository vendorRepository,
                                ProductRepository productRepository,
                                WarehouseBinRepository warehouseBinRepository,
                                InventoryService inventoryService,
                                VendorBillService vendorBillService,
                                AuditService auditService) {
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.vendorRepository = vendorRepository;
        this.productRepository = productRepository;
        this.warehouseBinRepository = warehouseBinRepository;
        this.inventoryService = inventoryService;
        this.vendorBillService = vendorBillService;
        this.auditService = auditService;
    }

    public List<PurchaseOrder> getAllPurchaseOrders() {
        return purchaseOrderRepository.findAllByOrderByPoDateDesc();
    }

    public PurchaseOrder getPurchaseOrderById(Long id) {
        return purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found with ID: " + id));
    }

    @Transactional
    public PurchaseOrder createPurchaseOrder(PurchaseOrderRequest request) {
        Vendor vendor = vendorRepository.findById(request.getVendorId())
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found with ID: " + request.getVendorId()));

        String poNumber = "PO-" + java.util.UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        LocalDate expectedDate = request.getExpectedDate() != null ? request.getExpectedDate() : LocalDate.now().plusDays(7);

        PurchaseOrder po = new PurchaseOrder(poNumber, vendor, expectedDate);

        for (PurchaseOrderItemRequest itemReq : request.getItems()) {
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + itemReq.getProductId()));
            PurchaseOrderItem item = new PurchaseOrderItem(po, product, itemReq.getQuantity(), itemReq.getUnitPrice());
            po.addItem(item);
        }

        po.setStatus("ORDERED");
        PurchaseOrder saved = purchaseOrderRepository.save(po);

        auditService.logAction(null, "system", "CREATE", "PURCHASE_ORDER", saved.getPurchaseOrderId(),
                "Created PO #" + saved.getPoNumber() + " for vendor " + vendor.getVendorName() + " total: ₹" + saved.getTotalAmount());

        return saved;
    }

    @Transactional
    public PurchaseOrder receiveGoods(Long id) {
        PurchaseOrder po = getPurchaseOrderById(id);
        if ("RECEIVED".equalsIgnoreCase(po.getStatus())) {
            throw new BusinessException("Purchase order has already been received", "ALREADY_RECEIVED");
        }

        // Put received goods into warehouse bins (Default to C1/C2/C3 or first available bins)
        List<WarehouseBin> bins = warehouseBinRepository.findAllByOrderByBinCodeAsc();
        WarehouseBin defaultBin = bins.isEmpty() ? null : bins.get(bins.size() - 1); // e.g. C3

        for (PurchaseOrderItem item : po.getItems()) {
            Long binId = defaultBin != null ? defaultBin.getBinId() : 1L;
            inventoryService.addStock(item.getProduct().getProductId(), binId, item.getQuantity());
        }

        po.setStatus("RECEIVED");
        PurchaseOrder saved = purchaseOrderRepository.save(po);

        // Auto-generate Vendor Bill as per Section 17 & 29 workflow!
        vendorBillService.generateBillForPurchaseOrder(saved);

        auditService.logAction(null, "system", "RECEIVE_GOODS", "PURCHASE_ORDER", id,
                "Received goods for PO #" + po.getPoNumber() + ". Inventory replenished and vendor bill created.");

        return saved;
    }
}

