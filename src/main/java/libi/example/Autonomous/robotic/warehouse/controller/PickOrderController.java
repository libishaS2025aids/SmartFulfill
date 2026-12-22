package libi.example.Autonomous.robotic.warehouse.controller;

import jakarta.validation.Valid;
import libi.example.Autonomous.robotic.warehouse.dto.ApiResponse;
import libi.example.Autonomous.robotic.warehouse.dto.PickOrderRequest;
import libi.example.Autonomous.robotic.warehouse.entity.PickOrder;
import libi.example.Autonomous.robotic.warehouse.service.PickOrderService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class PickOrderController {

    private final PickOrderService pickOrderService;

    public PickOrderController(PickOrderService pickOrderService) {
        this.pickOrderService = pickOrderService;
    }

    @GetMapping
    public ApiResponse<List<PickOrder>> getAllPickOrders(@RequestParam(required = false) String status) {
        if (status != null && !status.trim().isEmpty()) {
            return ApiResponse.ok("Pick orders retrieved successfully", pickOrderService.getPickOrdersByStatus(status));
        }
        return ApiResponse.ok("Pick orders retrieved successfully", pickOrderService.getAllPickOrders());
    }

    @GetMapping("/{id}")
    public ApiResponse<PickOrder> getPickOrderById(@PathVariable Long id) {
        return ApiResponse.ok("Pick order retrieved successfully", pickOrderService.getPickOrderById(id));
    }

    @GetMapping("/merchant/{merchantId}")
    public ApiResponse<List<PickOrder>> getPickOrdersByMerchant(@PathVariable Long merchantId) {
        return ApiResponse.ok("Merchant pick orders retrieved successfully", pickOrderService.getPickOrdersByMerchant(merchantId));
    }

    @PostMapping
    public ApiResponse<PickOrder> createPickOrder(@Valid @RequestBody PickOrderRequest request) {
        PickOrder created = pickOrderService.createPickOrder(request);
        return ApiResponse.ok("Pick order created and dispatched successfully", created);
    }

    @PostMapping("/{id}/assign/{amrId}")
    public ApiResponse<PickOrder> assignAmr(@PathVariable Long id, @PathVariable Long amrId) {
        PickOrder assigned = pickOrderService.assignAmr(id, amrId);
        return ApiResponse.ok("AMR assigned to pick order successfully", assigned);
    }

    @PostMapping("/{id}/auto-assign")
    public ApiResponse<PickOrder> autoAssignAmr(@PathVariable Long id) {
        PickOrder assigned = pickOrderService.autoAssignAmr(id);
        return ApiResponse.ok("Best AMR automatically assigned to pick order", assigned);
    }

    @PostMapping("/{id}/simulate")
    public ApiResponse<PickOrder> simulateOrderPick(@PathVariable Long id) {
        PickOrder completed = pickOrderService.simulateOrderPick(id);
        return ApiResponse.ok("Autonomous pick simulation completed successfully", completed);
    }

    @PostMapping("/{id}/complete")
    public ApiResponse<PickOrder> completePickOrder(@PathVariable Long id) {
        PickOrder completed = pickOrderService.completePickOrder(id);
        return ApiResponse.ok("Pick order marked as completed", completed);
    }

    @PostMapping("/{id}/cancel")
    public ApiResponse<PickOrder> cancelPickOrder(@PathVariable Long id) {
        PickOrder cancelled = pickOrderService.cancelPickOrder(id);
        return ApiResponse.ok("Pick order cancelled successfully", cancelled);
    }
}
