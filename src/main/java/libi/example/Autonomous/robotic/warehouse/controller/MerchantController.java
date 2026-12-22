package libi.example.Autonomous.robotic.warehouse.controller;

import jakarta.validation.Valid;
import libi.example.Autonomous.robotic.warehouse.dto.ApiResponse;
import libi.example.Autonomous.robotic.warehouse.entity.Merchant;
import libi.example.Autonomous.robotic.warehouse.service.MerchantService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/merchants")
@CrossOrigin(origins = "*")
public class MerchantController {

    private final MerchantService merchantService;

    public MerchantController(MerchantService merchantService) {
        this.merchantService = merchantService;
    }

    @GetMapping
    public ApiResponse<List<Merchant>> getAllMerchants(@RequestParam(required = false) String search) {
        if (search != null && !search.trim().isEmpty()) {
            return ApiResponse.ok("Merchants found", merchantService.searchMerchants(search));
        }
        return ApiResponse.ok("Merchants retrieved successfully", merchantService.getAllMerchants());
    }

    @GetMapping("/{id}")
    public ApiResponse<Merchant> getMerchantById(@PathVariable Long id) {
        return ApiResponse.ok("Merchant retrieved successfully", merchantService.getMerchantById(id));
    }

    @GetMapping("/{id}/details")
    public ApiResponse<Map<String, Object>> getMerchantDetails(@PathVariable Long id) {
        return ApiResponse.ok("Merchant details retrieved successfully", merchantService.getMerchantDetails(id));
    }

    @PostMapping
    public ApiResponse<Merchant> createMerchant(@Valid @RequestBody Merchant merchant) {
        Merchant created = merchantService.createMerchant(merchant);
        return ApiResponse.ok("Merchant created successfully", created);
    }

    @PutMapping("/{id}")
    public ApiResponse<Merchant> updateMerchant(@PathVariable Long id, @RequestBody Merchant merchant) {
        Merchant updated = merchantService.updateMerchant(id, merchant);
        return ApiResponse.ok("Merchant updated successfully", updated);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteMerchant(@PathVariable Long id) {
        merchantService.deleteMerchant(id);
        return ApiResponse.ok("Merchant deleted successfully");
    }
}
