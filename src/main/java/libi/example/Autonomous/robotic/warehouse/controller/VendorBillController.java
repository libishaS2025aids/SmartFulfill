package libi.example.Autonomous.robotic.warehouse.controller;

import libi.example.Autonomous.robotic.warehouse.dto.ApiResponse;
import libi.example.Autonomous.robotic.warehouse.entity.VendorBill;
import libi.example.Autonomous.robotic.warehouse.service.VendorBillService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bills")
@CrossOrigin(origins = "*")
public class VendorBillController {

    private final VendorBillService vendorBillService;

    public VendorBillController(VendorBillService vendorBillService) {
        this.vendorBillService = vendorBillService;
    }

    @GetMapping
    public ApiResponse<List<VendorBill>> getAllBills() {
        return ApiResponse.ok("Vendor bills retrieved successfully", vendorBillService.getAllBills());
    }

    @GetMapping("/{id}")
    public ApiResponse<VendorBill> getBillById(@PathVariable Long id) {
        return ApiResponse.ok("Vendor bill retrieved successfully", vendorBillService.getBillById(id));
    }

    @GetMapping("/number/{billNumber}")
    public ApiResponse<VendorBill> getBillByNumber(@PathVariable String billNumber) {
        return ApiResponse.ok("Vendor bill retrieved successfully", vendorBillService.getBillByNumber(billNumber));
    }

    @PostMapping
    public ApiResponse<VendorBill> createBill(@RequestBody Map<String, Object> body) {
        Long vendorId = Long.valueOf(body.get("vendorId").toString());
        Long poId = body.get("purchaseOrderId") != null ? Long.valueOf(body.get("purchaseOrderId").toString()) : null;
        Double totalAmount = Double.valueOf(body.get("totalAmount").toString());
        LocalDate dueDate = body.get("dueDate") != null ? LocalDate.parse(body.get("dueDate").toString()) : null;

        VendorBill bill = vendorBillService.createBill(vendorId, poId, totalAmount, dueDate);
        return ApiResponse.ok("Vendor bill created successfully", bill);
    }
}
