package libi.example.Autonomous.robotic.warehouse.controller;

import jakarta.validation.Valid;
import libi.example.Autonomous.robotic.warehouse.dto.ApiResponse;
import libi.example.Autonomous.robotic.warehouse.dto.PaymentRequest;
import libi.example.Autonomous.robotic.warehouse.entity.Payment;
import libi.example.Autonomous.robotic.warehouse.service.PaymentService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "*")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping
    public ApiResponse<List<Payment>> getAllPayments(@RequestParam(required = false) String type) {
        if (type != null && !type.trim().isEmpty()) {
            return ApiResponse.ok("Payments retrieved successfully", paymentService.getPaymentsByType(type));
        }
        return ApiResponse.ok("All payments retrieved successfully", paymentService.getAllPayments());
    }

    @PostMapping
    public ApiResponse<Payment> processPayment(@Valid @RequestBody PaymentRequest request) {
        Payment processed = paymentService.processPayment(request);
        return ApiResponse.ok("Payment processed successfully and ledger updated", processed);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deletePayment(@PathVariable Long id) {
        paymentService.deletePayment(id);
        return ApiResponse.ok("Payment deleted successfully", null);
    }
}
