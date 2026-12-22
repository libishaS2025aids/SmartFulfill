package libi.example.Autonomous.robotic.warehouse.controller;

import jakarta.validation.Valid;
import libi.example.Autonomous.robotic.warehouse.dto.ApiResponse;
import libi.example.Autonomous.robotic.warehouse.entity.WarehouseBin;
import libi.example.Autonomous.robotic.warehouse.service.WarehouseService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/warehouse")
@CrossOrigin(origins = "*")
public class WarehouseController {

    private final WarehouseService warehouseService;

    public WarehouseController(WarehouseService warehouseService) {
        this.warehouseService = warehouseService;
    }

    @GetMapping("/bins")
    public ApiResponse<List<WarehouseBin>> getAllBins() {
        return ApiResponse.ok("Warehouse bins retrieved successfully", warehouseService.getAllBins());
    }

    @GetMapping("/bins/{id}")
    public ApiResponse<WarehouseBin> getBinById(@PathVariable Long id) {
        return ApiResponse.ok("Warehouse bin retrieved successfully", warehouseService.getBinById(id));
    }

    @GetMapping("/bins/code/{binCode}")
    public ApiResponse<WarehouseBin> getBinByCode(@PathVariable String binCode) {
        return ApiResponse.ok("Warehouse bin retrieved successfully", warehouseService.getBinByCode(binCode));
    }

    @GetMapping("/bins/{id}/details")
    public ApiResponse<Map<String, Object>> getBinDetails(@PathVariable Long id) {
        return ApiResponse.ok("Warehouse bin details retrieved successfully", warehouseService.getBinDetails(id));
    }

    @PostMapping("/bins")
    public ApiResponse<WarehouseBin> createBin(@Valid @RequestBody WarehouseBin bin) {
        WarehouseBin created = warehouseService.createBin(bin);
        return ApiResponse.ok("Warehouse bin created successfully", created);
    }

    @PutMapping("/bins/{id}")
    public ApiResponse<WarehouseBin> updateBin(@PathVariable Long id, @RequestBody WarehouseBin bin) {
        WarehouseBin updated = warehouseService.updateBin(id, bin);
        return ApiResponse.ok("Warehouse bin updated successfully", updated);
    }

    @DeleteMapping("/bins/{id}")
    public ApiResponse<Void> deleteBin(@PathVariable Long id) {
        warehouseService.deleteBin(id);
        return ApiResponse.ok("Warehouse bin deleted successfully");
    }
}
