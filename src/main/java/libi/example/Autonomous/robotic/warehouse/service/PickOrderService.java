package libi.example.Autonomous.robotic.warehouse.service;

import libi.example.Autonomous.robotic.warehouse.dto.PickOrderItemRequest;
import libi.example.Autonomous.robotic.warehouse.dto.PickOrderRequest;
import libi.example.Autonomous.robotic.warehouse.entity.*;
import libi.example.Autonomous.robotic.warehouse.exception.BusinessException;
import libi.example.Autonomous.robotic.warehouse.exception.InsufficientStockException;
import libi.example.Autonomous.robotic.warehouse.exception.ResourceNotFoundException;
import libi.example.Autonomous.robotic.warehouse.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PickOrderService {

    private final PickOrderRepository pickOrderRepository;
    private final PickOrderItemRepository pickOrderItemRepository;
    private final MerchantRepository merchantRepository;
    private final ProductRepository productRepository;
    private final WarehouseBinRepository warehouseBinRepository;
    private final InventoryRepository inventoryRepository;
    private final AmrRepository amrRepository;
    private final AmrService amrService;
    private final InventoryService inventoryService;
    private final AuditService auditService;

    public PickOrderService(PickOrderRepository pickOrderRepository,
                            PickOrderItemRepository pickOrderItemRepository,
                            MerchantRepository merchantRepository,
                            ProductRepository productRepository,
                            WarehouseBinRepository warehouseBinRepository,
                            InventoryRepository inventoryRepository,
                            AmrRepository amrRepository,
                            AmrService amrService,
                            InventoryService inventoryService,
                            AuditService auditService) {
        this.pickOrderRepository = pickOrderRepository;
        this.pickOrderItemRepository = pickOrderItemRepository;
        this.merchantRepository = merchantRepository;
        this.productRepository = productRepository;
        this.warehouseBinRepository = warehouseBinRepository;
        this.inventoryRepository = inventoryRepository;
        this.amrRepository = amrRepository;
        this.amrService = amrService;
        this.inventoryService = inventoryService;
        this.auditService = auditService;
    }

    public List<PickOrder> getAllPickOrders() {
        return pickOrderRepository.findAllByOrderByOrderDateDesc();
    }

    public PickOrder getPickOrderById(Long id) {
        return pickOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pick order not found with ID: " + id));
    }

    public List<PickOrder> getPickOrdersByStatus(String status) {
        return pickOrderRepository.findByStatus(status.toUpperCase());
    }

    public List<PickOrder> getPickOrdersByMerchant(Long merchantId) {
        Merchant merchant = merchantRepository.findById(merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("Merchant not found with ID: " + merchantId));
        return pickOrderRepository.findByMerchant(merchant);
    }

    @Transactional
    public PickOrder createPickOrder(PickOrderRequest request) {
        Merchant merchant = merchantRepository.findById(request.getMerchantId())
                .orElseThrow(() -> new ResourceNotFoundException("Merchant not found with ID: " + request.getMerchantId()));

        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new BusinessException("Pick order must contain at least one item", "INVALID_ORDER_ITEMS");
        }

        PickOrder pickOrder = new PickOrder(merchant, request.getPriority() != null ? request.getPriority().toUpperCase() : "NORMAL");
        int totalQuantity = 0;

        for (PickOrderItemRequest itemReq : request.getItems()) {
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + itemReq.getProductId()));

            if (product.getStockQuantity() == null || product.getStockQuantity() < itemReq.getQuantity()) {
                throw new InsufficientStockException("Insufficient stock for product " + product.getProductName() +
                        ". In stock: " + (product.getStockQuantity() != null ? product.getStockQuantity() : 0) +
                        ", requested: " + itemReq.getQuantity());
            }

            WarehouseBin bin = null;
            if (itemReq.getBinId() != null) {
                bin = warehouseBinRepository.findById(itemReq.getBinId())
                        .orElseThrow(() -> new ResourceNotFoundException("Bin not found with ID: " + itemReq.getBinId()));
            } else {
                List<Inventory> candidates = inventoryRepository.findAvailableInventoryForProduct(product.getProductId());
                if (!candidates.isEmpty()) {
                    bin = candidates.get(0).getBin();
                }
            }

            PickOrderItem orderItem = new PickOrderItem(pickOrder, product, bin, itemReq.getQuantity());
            pickOrder.addItem(orderItem);
            totalQuantity += itemReq.getQuantity();
        }

        pickOrder.setTotalItems(totalQuantity);
        pickOrder.setStatus("CREATED");

        // Try auto-assigning best available robot if possible
        amrService.findBestAvailableRobot().ifPresent(robot -> {
            pickOrder.setAssignedAmr(robot);
            pickOrder.setStatus("ASSIGNED");
            robot.setStatus("ASSIGNED");
            amrRepository.save(robot);
        });

        PickOrder saved = pickOrderRepository.save(pickOrder);

        auditService.logAction(null, "system", "CREATE", "PICK_ORDER", saved.getPickOrderId(),
                "Created pick order #" + saved.getPickOrderId() + " for merchant " + merchant.getCompanyName() +
                        " with " + totalQuantity + " items. Status: " + saved.getStatus());

        return saved;
    }

    @Transactional
    public PickOrder assignAmr(Long pickOrderId, Long amrId) {
        PickOrder pickOrder = getPickOrderById(pickOrderId);
        if ("COMPLETED".equalsIgnoreCase(pickOrder.getStatus()) || "CANCELLED".equalsIgnoreCase(pickOrder.getStatus())) {
            throw new BusinessException("Cannot assign AMR to order in status " + pickOrder.getStatus(), "INVALID_ORDER_STATE");
        }

        Amr robot = amrRepository.findById(amrId)
                .orElseThrow(() -> new ResourceNotFoundException("AMR Robot not found with ID: " + amrId));

        if (!"AVAILABLE".equalsIgnoreCase(robot.getStatus())) {
            throw new BusinessException("AMR " + robot.getRobotCode() + " is currently " + robot.getStatus() + " and cannot be assigned", "ROBOT_UNAVAILABLE");
        }

        if (robot.getBatteryPercentage() != null && robot.getBatteryPercentage() < 30) {
            throw new BusinessException("Cannot assign AMR " + robot.getRobotCode() + " with battery < 30% (" + robot.getBatteryPercentage() + "%)", "LOW_BATTERY");
        }

        // Release previously assigned robot if any
        if (pickOrder.getAssignedAmr() != null && !pickOrder.getAssignedAmr().getAmrId().equals(amrId)) {
            Amr prev = pickOrder.getAssignedAmr();
            if ("ASSIGNED".equalsIgnoreCase(prev.getStatus()) || "PICKING".equalsIgnoreCase(prev.getStatus())) {
                prev.setStatus("AVAILABLE");
                amrRepository.save(prev);
            }
        }

        pickOrder.setAssignedAmr(robot);
        pickOrder.setStatus("ASSIGNED");
        robot.setStatus("ASSIGNED");
        amrRepository.save(robot);

        auditService.logAction(null, "system", "ASSIGN_ROBOT", "PICK_ORDER", pickOrderId,
                "Assigned AMR " + robot.getRobotCode() + " to pick order #" + pickOrderId);

        return pickOrderRepository.save(pickOrder);
    }

    @Transactional
    public PickOrder autoAssignAmr(Long pickOrderId) {
        PickOrder pickOrder = getPickOrderById(pickOrderId);
        if ("COMPLETED".equalsIgnoreCase(pickOrder.getStatus()) || "CANCELLED".equalsIgnoreCase(pickOrder.getStatus())) {
            throw new BusinessException("Cannot assign AMR to order in status: " + pickOrder.getStatus(), "INVALID_ORDER_STATE");
        }

        Amr bestRobot = amrService.findBestAvailableRobot()
                .orElseThrow(() -> new BusinessException("No available AMR with sufficient battery (>= 30%) found for assignment", "NO_AMR_AVAILABLE"));

        return assignAmr(pickOrderId, bestRobot.getAmrId());
    }

    @Transactional
    public PickOrder simulateOrderPick(Long pickOrderId) {
        PickOrder pickOrder = getPickOrderById(pickOrderId);
        if ("COMPLETED".equalsIgnoreCase(pickOrder.getStatus())) {
            return pickOrder;
        }
        if ("CANCELLED".equalsIgnoreCase(pickOrder.getStatus())) {
            throw new BusinessException("Cannot simulate picking for a cancelled order", "ORDER_CANCELLED");
        }

        Amr robot = pickOrder.getAssignedAmr();
        if (robot == null) {
            robot = amrService.findBestAvailableRobot()
                    .orElseThrow(() -> new BusinessException("No AMR available to execute picking simulation", "NO_AMR_AVAILABLE"));
            pickOrder.setAssignedAmr(robot);
        }

        robot.setStatus("PICKING");
        pickOrder.setStatus("PICKING");
        amrRepository.save(robot);
        pickOrderRepository.save(pickOrder);

        // Process pick for each item
        for (PickOrderItem item : pickOrder.getItems()) {
            Long binId = item.getBin() != null ? item.getBin().getBinId() : null;
            inventoryService.deductStock(item.getProduct().getProductId(), binId, item.getQuantity());
            item.setStatus("PICKED");

            if (item.getBin() != null) {
                robot.setCurrentLocation(item.getBin().getBinCode());
            }

            // Consume battery per pick (5%)
            int newBattery = Math.max(5, (robot.getBatteryPercentage() != null ? robot.getBatteryPercentage() : 100) - 5);
            robot.setBatteryPercentage(newBattery);
        }

        pickOrder.setStatus("COMPLETED");
        pickOrder.setCompletedAt(LocalDateTime.now());

        // Return robot to dispatch bay or charging dock if battery low
        if (robot.getBatteryPercentage() != null && robot.getBatteryPercentage() < 20) {
            robot.setStatus("CHARGING");
            robot.setCurrentLocation("CHARGING_DOCK");
        } else {
            robot.setStatus("AVAILABLE");
            robot.setCurrentLocation("BAY-1");
        }
        amrRepository.save(robot);

        PickOrder completedOrder = pickOrderRepository.save(pickOrder);

        auditService.logAction(null, "system", "SIMULATE_PICK", "PICK_ORDER", completedOrder.getPickOrderId(),
                "Completed picking simulation for order #" + completedOrder.getPickOrderId() + " using AMR " + robot.getRobotCode());

        return completedOrder;
    }

    @Transactional
    public PickOrder completePickOrder(Long pickOrderId) {
        return simulateOrderPick(pickOrderId);
    }

    @Transactional
    public PickOrder cancelPickOrder(Long pickOrderId) {
        PickOrder pickOrder = getPickOrderById(pickOrderId);
        if ("COMPLETED".equalsIgnoreCase(pickOrder.getStatus())) {
            throw new BusinessException("Cannot cancel an already completed pick order", "ORDER_ALREADY_COMPLETED");
        }

        if (pickOrder.getAssignedAmr() != null) {
            Amr robot = pickOrder.getAssignedAmr();
            if ("ASSIGNED".equalsIgnoreCase(robot.getStatus()) || "PICKING".equalsIgnoreCase(robot.getStatus())) {
                robot.setStatus("AVAILABLE");
                amrRepository.save(robot);
            }
        }

        pickOrder.setStatus("CANCELLED");
        PickOrder cancelled = pickOrderRepository.save(pickOrder);

        auditService.logAction(null, "system", "CANCEL", "PICK_ORDER", cancelled.getPickOrderId(),
                "Cancelled pick order #" + cancelled.getPickOrderId());

        return cancelled;
    }
}
