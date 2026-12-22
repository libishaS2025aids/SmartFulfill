package libi.example.Autonomous.robotic.warehouse.controller;

import libi.example.Autonomous.robotic.warehouse.dto.ApiResponse;
import libi.example.Autonomous.robotic.warehouse.entity.AuditLog;
import libi.example.Autonomous.robotic.warehouse.service.AuditService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
@CrossOrigin(origins = "*")
public class AuditController {

    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping("/logs")
    public ApiResponse<List<AuditLog>> getRecentLogs() {
        return ApiResponse.ok("Recent audit logs retrieved successfully", auditService.getRecentLogs());
    }

    @GetMapping("/logs/entity/{entityType}")
    public ApiResponse<List<AuditLog>> getLogsByEntityType(@PathVariable String entityType) {
        return ApiResponse.ok("Audit logs for " + entityType + " retrieved successfully", auditService.getLogsByEntityType(entityType));
    }
}
