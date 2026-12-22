package libi.example.Autonomous.robotic.warehouse.controller;

import jakarta.validation.Valid;
import libi.example.Autonomous.robotic.warehouse.dto.ApiResponse;
import libi.example.Autonomous.robotic.warehouse.entity.Vendor;
import libi.example.Autonomous.robotic.warehouse.service.VendorService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/vendors")
@CrossOrigin(origins = "*")
public class VendorController {

    private final VendorService vendorService;

    public VendorController(VendorService vendorService) {
        this.vendorService = vendorService;
    }

    @GetMapping
    public ApiResponse<List<Vendor>> getAllVendors(@RequestParam(required = false) String search) {
        if (search != null && !search.trim().isEmpty()) {
            return ApiResponse.ok("Vendors found", vendorService.searchVendors(search));
        }
        return ApiResponse.ok("Vendors retrieved successfully", vendorService.getAllVendors());
    }

    @GetMapping("/{id}")
    public ApiResponse<Vendor> getVendorById(@PathVariable Long id) {
        return ApiResponse.ok("Vendor retrieved successfully", vendorService.getVendorById(id));
    }

    @GetMapping("/{id}/details")
    public ApiResponse<Map<String, Object>> getVendorDetails(@PathVariable Long id) {
        return ApiResponse.ok("Vendor details retrieved successfully", vendorService.getVendorDetails(id));
    }

    @PostMapping
    public ApiResponse<Vendor> createVendor(@Valid @RequestBody Vendor vendor) {
        Vendor created = vendorService.createVendor(vendor);
        return ApiResponse.ok("Vendor created successfully", created);
    }

    @PutMapping("/{id}")
    public ApiResponse<Vendor> updateVendor(@PathVariable Long id, @RequestBody Vendor vendor) {
        Vendor updated = vendorService.updateVendor(id, vendor);
        return ApiResponse.ok("Vendor updated successfully", updated);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteVendor(@PathVariable Long id) {
        vendorService.deleteVendor(id);
        return ApiResponse.ok("Vendor deleted successfully");
    }
}
