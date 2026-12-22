package libi.example.Autonomous.robotic.warehouse.controller;

import jakarta.validation.Valid;
import libi.example.Autonomous.robotic.warehouse.dto.ApiResponse;
import libi.example.Autonomous.robotic.warehouse.entity.Amr;
import libi.example.Autonomous.robotic.warehouse.service.AmrService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/amrs")
@CrossOrigin(origins = "*")
public class AmrController {

    private final AmrService amrService;

    public AmrController(AmrService amrService) {
        this.amrService = amrService;
    }

    @GetMapping
    public ApiResponse<List<Amr>> getAllAmrs(@RequestParam(required = false) String status) {
        if (status != null && !status.trim().isEmpty()) {
            return ApiResponse.ok("Filtered AMRs retrieved successfully", amrService.getAmrsByStatus(status));
        }
        return ApiResponse.ok("AMR fleet retrieved successfully", amrService.getAllAmrs());
    }

    @GetMapping("/{id}")
    public ApiResponse<Amr> getAmrById(@PathVariable Long id) {
        return ApiResponse.ok("AMR details retrieved successfully", amrService.getAmrById(id));
    }

    @GetMapping("/code/{robotCode}")
    public ApiResponse<Amr> getAmrByCode(@PathVariable String robotCode) {
        return ApiResponse.ok("AMR details retrieved successfully", amrService.getAmrByCode(robotCode));
    }

    @GetMapping("/best-available")
    public ApiResponse<Amr> getBestAvailableRobot() {
        return amrService.findBestAvailableRobot()
                .map(robot -> ApiResponse.ok("Best available AMR found", robot))
                .orElseGet(() -> ApiResponse.error("No eligible AMR robot available (requires >= 30% battery)", "NO_AMR_AVAILABLE"));
    }

    @PostMapping
    public ApiResponse<Amr> createAmr(@Valid @RequestBody Amr amr) {
        Amr created = amrService.createAmr(amr);
        return ApiResponse.ok("AMR robot created successfully", created);
    }

    @PutMapping("/{id}")
    public ApiResponse<Amr> updateAmr(@PathVariable Long id, @RequestBody Amr amr) {
        Amr updated = amrService.updateAmr(id, amr);
        return ApiResponse.ok("AMR robot updated successfully", updated);
    }

    @PutMapping("/{id}/status")
    public ApiResponse<Amr> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String status = body.getOrDefault("status", "AVAILABLE");
        Amr updated = amrService.updateStatus(id, status);
        return ApiResponse.ok("AMR status updated successfully", updated);
    }

    @PutMapping("/{id}/battery")
    public ApiResponse<Amr> updateBattery(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        int battery = body.getOrDefault("batteryPercentage", 100);
        Amr updated = amrService.updateBattery(id, battery);
        return ApiResponse.ok("AMR battery percentage updated successfully", updated);
    }

    @PutMapping("/{id}/location")
    public ApiResponse<Amr> updateLocation(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String location = body.getOrDefault("location", "BAY-1");
        Amr updated = amrService.updateLocation(id, location);
        return ApiResponse.ok("AMR location updated successfully", updated);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteAmr(@PathVariable Long id) {
        amrService.deleteAmr(id);
        return ApiResponse.ok("AMR robot deleted successfully");
    }
}
