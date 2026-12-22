package libi.example.Autonomous.robotic.warehouse.controller;

import jakarta.validation.Valid;
import libi.example.Autonomous.robotic.warehouse.dto.ApiResponse;
import libi.example.Autonomous.robotic.warehouse.dto.StockAdjustmentRequest;
import libi.example.Autonomous.robotic.warehouse.entity.Inventory;
import libi.example.Autonomous.robotic.warehouse.service.InventoryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@CrossOrigin(origins = "*")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping
    public ApiResponse<List<Inventory>> getAllInventory() {
        return ApiResponse.ok("Inventory records retrieved successfully", inventoryService.getAllInventory());
    }

    @GetMapping("/{id}")
    public ApiResponse<Inventory> getInventoryById(@PathVariable Long id) {
        return ApiResponse.ok("Inventory item retrieved successfully", inventoryService.getInventoryById(id));
    }

    @GetMapping("/low-stock")
    public ApiResponse<List<Inventory>> getLowStockInventory() {
        return ApiResponse.ok("Low stock inventory retrieved successfully", inventoryService.getLowStockInventory());
    }

    @GetMapping("/product/{productId}")
    public ApiResponse<List<Inventory>> getInventoryByProduct(@PathVariable Long productId) {
        return ApiResponse.ok("Product inventory locations retrieved successfully", inventoryService.getInventoryByProduct(productId));
    }

    @GetMapping("/bin/{binId}")
    public ApiResponse<List<Inventory>> getInventoryByBin(@PathVariable Long binId) {
        return ApiResponse.ok("Bin inventory contents retrieved successfully", inventoryService.getInventoryByBin(binId));
    }

    @PostMapping("/adjust")
    public ApiResponse<Inventory> adjustStock(@Valid @RequestBody StockAdjustmentRequest request) {
        Inventory adjusted = inventoryService.adjustStock(request);
        return ApiResponse.ok("Stock adjusted successfully", adjusted);
    }
}
