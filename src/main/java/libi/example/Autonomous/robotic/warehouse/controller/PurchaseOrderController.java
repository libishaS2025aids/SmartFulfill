package libi.example.Autonomous.robotic.warehouse.controller;

import jakarta.validation.Valid;
import libi.example.Autonomous.robotic.warehouse.dto.ApiResponse;
import libi.example.Autonomous.robotic.warehouse.dto.PurchaseOrderRequest;
import libi.example.Autonomous.robotic.warehouse.entity.PurchaseOrder;
import libi.example.Autonomous.robotic.warehouse.service.PurchaseOrderService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/purchases")
@CrossOrigin(origins = "*")
public class PurchaseOrderController {

    private final PurchaseOrderService purchaseOrderService;

    public PurchaseOrderController(PurchaseOrderService purchaseOrderService) {
        this.purchaseOrderService = purchaseOrderService;
    }

    @GetMapping
    public ApiResponse<List<PurchaseOrder>> getAllPurchaseOrders() {
        return ApiResponse.ok("Purchase orders retrieved successfully", purchaseOrderService.getAllPurchaseOrders());
    }

    @GetMapping("/{id}")
    public ApiResponse<PurchaseOrder> getPurchaseOrderById(@PathVariable Long id) {
        return ApiResponse.ok("Purchase order retrieved successfully", purchaseOrderService.getPurchaseOrderById(id));
    }

    @PostMapping
    public ApiResponse<PurchaseOrder> createPurchaseOrder(@Valid @RequestBody PurchaseOrderRequest request) {
        PurchaseOrder created = purchaseOrderService.createPurchaseOrder(request);
        return ApiResponse.ok("Purchase order created successfully", created);
    }

    @PostMapping("/{id}/receive")
    public ApiResponse<PurchaseOrder> receiveGoods(@PathVariable Long id) {
        PurchaseOrder received = purchaseOrderService.receiveGoods(id);
        return ApiResponse.ok("Goods received and vendor bill generated successfully", received);
    }
}
