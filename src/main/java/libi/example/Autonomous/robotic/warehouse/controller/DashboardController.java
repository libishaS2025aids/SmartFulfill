package libi.example.Autonomous.robotic.warehouse.controller;

import libi.example.Autonomous.robotic.warehouse.dto.ApiResponse;
import libi.example.Autonomous.robotic.warehouse.dto.DashboardSummaryDto;
import libi.example.Autonomous.robotic.warehouse.service.DashboardService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    public ApiResponse<DashboardSummaryDto> getSummary() {
        DashboardSummaryDto summary = dashboardService.getDashboardSummary();
        return ApiResponse.ok("Dashboard summary retrieved successfully", summary);
    }
}
