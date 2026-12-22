package libi.example.Autonomous.robotic.warehouse.service;

import libi.example.Autonomous.robotic.warehouse.dto.StockAdjustmentRequest;
import libi.example.Autonomous.robotic.warehouse.entity.Inventory;
import libi.example.Autonomous.robotic.warehouse.entity.Product;
import libi.example.Autonomous.robotic.warehouse.entity.WarehouseBin;
import libi.example.Autonomous.robotic.warehouse.exception.BusinessException;
import libi.example.Autonomous.robotic.warehouse.exception.InsufficientStockException;
import libi.example.Autonomous.robotic.warehouse.exception.ResourceNotFoundException;
import libi.example.Autonomous.robotic.warehouse.repository.InventoryRepository;
import libi.example.Autonomous.robotic.warehouse.repository.ProductRepository;
import libi.example.Autonomous.robotic.warehouse.repository.WarehouseBinRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;
    private final WarehouseBinRepository warehouseBinRepository;
    private final AuditService auditService;

    public InventoryService(InventoryRepository inventoryRepository,
                            ProductRepository productRepository,
                            WarehouseBinRepository warehouseBinRepository,
                            AuditService auditService) {
        this.inventoryRepository = inventoryRepository;
        this.productRepository = productRepository;
        this.warehouseBinRepository = warehouseBinRepository;
        this.auditService = auditService;
    }

    public List<Inventory> getAllInventory() {
        return inventoryRepository.findAll();
    }

    public Inventory getInventoryById(Long id) {
        return inventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found with ID: " + id));
    }

    public List<Inventory> getLowStockInventory() {
        return inventoryRepository.findLowStockInventory();
    }

    public List<Inventory> getInventoryByProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + productId));
        return inventoryRepository.findByProduct(product);
    }

    public List<Inventory> getInventoryByBin(Long binId) {
        WarehouseBin bin = warehouseBinRepository.findById(binId)
                .orElseThrow(() -> new ResourceNotFoundException("Bin not found with ID: " + binId));
        return inventoryRepository.findByBin(bin);
    }

    @Transactional
    public Inventory adjustStock(StockAdjustmentRequest request) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + request.getProductId()));
        WarehouseBin bin = warehouseBinRepository.findById(request.getBinId())
                .orElseThrow(() -> new ResourceNotFoundException("Bin not found with ID: " + request.getBinId()));

        Inventory inv = inventoryRepository.findByProductAndBin(product, bin)
                .orElseGet(() -> new Inventory(product, bin, 0, 0));

        int newQty = inv.getQuantity() + request.getQuantity();
        if (newQty < 0) {
            throw new InsufficientStockException("Adjustment would cause stock in bin " + bin.getBinCode() + " to become negative (" + newQty + ")");
        }

        inv.setQuantity(newQty);
        inv.setUpdatedAt(LocalDateTime.now());
        Inventory saved = inventoryRepository.save(inv);

        // Sync Product total stock
        syncProductStock(product);

        // Sync Bin total quantity & status
        syncBinQuantity(bin);

        auditService.logAction(null, "system", "ADJUST", "INVENTORY", saved.getInventoryId(),
                "Adjusted stock for product " + product.getProductCode() + " in bin " + bin.getBinCode() +
                " by " + request.getQuantity() + " units. New quantity: " + newQty + ". Reason: " + request.getReason());

        return saved;
    }

    @Transactional
    public void deductStock(Long productId, Long binId, int quantityToDeduct) {
        if (quantityToDeduct <= 0) return;

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + productId));

        WarehouseBin bin = null;
        if (binId != null) {
            bin = warehouseBinRepository.findById(binId).orElse(null);
        }

        Inventory inventory = null;
        if (bin != null) {
            inventory = inventoryRepository.findByProductAndBin(product, bin).orElse(null);
        }

        if (inventory == null) {
            List<Inventory> candidates = inventoryRepository.findAvailableInventoryForProduct(productId);
            if (candidates.isEmpty()) {
                throw new InsufficientStockException("No available inventory found for product: " + product.getProductName());
            }
            inventory = candidates.get(0);
            bin = inventory.getBin();
        }

        if (inventory.getQuantity() < quantityToDeduct) {
            throw new InsufficientStockException("Insufficient stock in bin " + bin.getBinCode() + ". Requested: " +
                    quantityToDeduct + ", Available: " + inventory.getQuantity());
        }

        // Deduct inventory
        inventory.setQuantity(inventory.getQuantity() - quantityToDeduct);
        if (inventory.getReservedQuantity() >= quantityToDeduct) {
            inventory.setReservedQuantity(inventory.getReservedQuantity() - quantityToDeduct);
        }
        inventory.setUpdatedAt(LocalDateTime.now());
        inventoryRepository.save(inventory);

        // Sync product and bin
        syncProductStock(product);
        syncBinQuantity(bin);

        auditService.logAction(null, "system", "DEDUCT", "INVENTORY", inventory.getInventoryId(),
                "Deducted " + quantityToDeduct + " units of " + product.getProductName() +
                " from bin " + bin.getBinCode() + ". Remaining: " + inventory.getQuantity());
    }

    @Transactional
    public void addStock(Long productId, Long binId, int quantityToAdd) {
        if (quantityToAdd <= 0) return;

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + productId));
        WarehouseBin bin = warehouseBinRepository.findById(binId)
                .orElseThrow(() -> new ResourceNotFoundException("Bin not found with ID: " + binId));

        Inventory inventory = inventoryRepository.findByProductAndBin(product, bin)
                .orElseGet(() -> new Inventory(product, bin, 0, 0));

        inventory.setQuantity(inventory.getQuantity() + quantityToAdd);
        inventory.setUpdatedAt(LocalDateTime.now());
        inventoryRepository.save(inventory);

        syncProductStock(product);
        syncBinQuantity(bin);

        auditService.logAction(null, "system", "ADD", "INVENTORY", inventory.getInventoryId(),
                "Added " + quantityToAdd + " units of " + product.getProductName() +
                " to bin " + bin.getBinCode() + ". Total: " + inventory.getQuantity());
    }

    private void syncProductStock(Product product) {
        List<Inventory> allForProduct = inventoryRepository.findByProduct(product);
        int total = allForProduct.stream().mapToInt(Inventory::getQuantity).sum();
        product.setStockQuantity(total);
        productRepository.save(product);
    }

    private void syncBinQuantity(WarehouseBin bin) {
        List<Inventory> allForBin = inventoryRepository.findByBin(bin);
        int total = allForBin.stream().mapToInt(Inventory::getQuantity).sum();
        bin.setCurrentQuantity(total);
        warehouseBinRepository.save(bin);
    }
}

