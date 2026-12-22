package libi.example.Autonomous.robotic.warehouse.service;

import libi.example.Autonomous.robotic.warehouse.entity.Inventory;
import libi.example.Autonomous.robotic.warehouse.entity.WarehouseBin;
import libi.example.Autonomous.robotic.warehouse.exception.DuplicateResourceException;
import libi.example.Autonomous.robotic.warehouse.exception.ResourceNotFoundException;
import libi.example.Autonomous.robotic.warehouse.repository.InventoryRepository;
import libi.example.Autonomous.robotic.warehouse.repository.WarehouseBinRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class WarehouseService {

    private final WarehouseBinRepository warehouseBinRepository;
    private final InventoryRepository inventoryRepository;
    private final AuditService auditService;

    public WarehouseService(WarehouseBinRepository warehouseBinRepository,
                            InventoryRepository inventoryRepository,
                            AuditService auditService) {
        this.warehouseBinRepository = warehouseBinRepository;
        this.inventoryRepository = inventoryRepository;
        this.auditService = auditService;
    }

    public List<WarehouseBin> getAllBins() {
        return warehouseBinRepository.findAllByOrderByBinCodeAsc();
    }

    public WarehouseBin getBinById(Long id) {
        return warehouseBinRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse bin not found with ID: " + id));
    }

    public WarehouseBin getBinByCode(String binCode) {
        return warehouseBinRepository.findByBinCode(binCode.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse bin not found with code: " + binCode));
    }

    @Transactional
    public WarehouseBin createBin(WarehouseBin bin) {
        if (warehouseBinRepository.existsByBinCode(bin.getBinCode().toUpperCase())) {
            throw new DuplicateResourceException("Bin code already exists: " + bin.getBinCode());
        }
        bin.setBinCode(bin.getBinCode().toUpperCase());
        bin.updateStatusBasedOnOccupancy();
        WarehouseBin saved = warehouseBinRepository.save(bin);
        auditService.logAction(null, "system", "CREATE", "WAREHOUSE_BIN", saved.getBinId(),
                "Created bin: " + saved.getBinCode());
        return saved;
    }

    @Transactional
    public WarehouseBin updateBin(Long id, WarehouseBin updated) {
        WarehouseBin existing = getBinById(id);
        existing.setWarehouseName(updated.getWarehouseName());
        existing.setZone(updated.getZone());
        existing.setRowNumber(updated.getRowNumber());
        existing.setColumnNumber(updated.getColumnNumber());
        existing.setCapacity(updated.getCapacity());
        existing.setCurrentQuantity(updated.getCurrentQuantity());
        if (updated.getStatus() != null) {
            existing.setStatus(updated.getStatus());
        } else {
            existing.updateStatusBasedOnOccupancy();
        }
        auditService.logAction(null, "system", "UPDATE", "WAREHOUSE_BIN", id,
                "Updated bin: " + existing.getBinCode());
        return warehouseBinRepository.save(existing);
    }

    @Transactional
    public void deleteBin(Long id) {
        WarehouseBin existing = getBinById(id);
        warehouseBinRepository.delete(existing);
        auditService.logAction(null, "system", "DELETE", "WAREHOUSE_BIN", id,
                "Deleted bin: " + existing.getBinCode());
    }

    public Map<String, Object> getBinDetails(Long id) {
        WarehouseBin bin = getBinById(id);
        List<Inventory> inventories = inventoryRepository.findByBin(bin);

        int totalQty = inventories.stream().mapToInt(Inventory::getQuantity).sum();
        bin.setCurrentQuantity(totalQty);
        warehouseBinRepository.save(bin);

        double occupancyPct = bin.getCapacity() > 0 ? ((double) totalQty / bin.getCapacity()) * 100.0 : 0.0;

        Map<String, Object> details = new HashMap<>();
        details.put("bin", bin);
        details.put("occupancyPercentage", Math.round(occupancyPct * 10.0) / 10.0);
        details.put("storedProducts", inventories);

        return details;
    }
}

