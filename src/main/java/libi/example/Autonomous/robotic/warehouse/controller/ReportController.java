package libi.example.Autonomous.robotic.warehouse.controller;

import libi.example.Autonomous.robotic.warehouse.dto.ApiResponse;
import libi.example.Autonomous.robotic.warehouse.dto.BalanceSheetDto;
import libi.example.Autonomous.robotic.warehouse.dto.ProfitLossDto;
import libi.example.Autonomous.robotic.warehouse.service.ReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "*")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/profit-loss")
    public ApiResponse<ProfitLossDto> getProfitAndLoss(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        ProfitLossDto report = reportService.generateProfitAndLoss(startDate, endDate);
        return ApiResponse.ok("Profit and Loss statement generated successfully", report);
    }

    @GetMapping("/balance-sheet")
    public ApiResponse<BalanceSheetDto> getBalanceSheet() {
        BalanceSheetDto balanceSheet = reportService.generateBalanceSheet();
        return ApiResponse.ok("Balance Sheet generated successfully", balanceSheet);
    }

    @GetMapping("/inventory-valuation")
    public ApiResponse<Map<String, Object>> getInventoryValuation() {
        Map<String, Object> valuation = reportService.getInventoryValuationReport();
        return ApiResponse.ok("Inventory valuation report generated successfully", valuation);
    }

    @GetMapping("/robot-performance")
    public ApiResponse<List<Map<String, Object>>> getRobotPerformance() {
        List<Map<String, Object>> performance = reportService.getRobotPerformanceReport();
        return ApiResponse.ok("AMR performance report generated successfully", performance);
    }
}
