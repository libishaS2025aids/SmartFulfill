package libi.example.Autonomous.robotic.warehouse.controller;

import jakarta.validation.Valid;
import libi.example.Autonomous.robotic.warehouse.dto.ApiResponse;
import libi.example.Autonomous.robotic.warehouse.dto.CustomerInvoiceRequest;
import libi.example.Autonomous.robotic.warehouse.entity.CustomerInvoice;
import libi.example.Autonomous.robotic.warehouse.service.InvoiceService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/invoices")
@CrossOrigin(origins = "*")
public class InvoiceController {

    private final InvoiceService invoiceService;

    public InvoiceController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @GetMapping
    public ApiResponse<List<CustomerInvoice>> getAllInvoices() {
        return ApiResponse.ok("Customer invoices retrieved successfully", invoiceService.getAllInvoices());
    }

    @GetMapping("/{id}")
    public ApiResponse<CustomerInvoice> getInvoiceById(@PathVariable Long id) {
        return ApiResponse.ok("Invoice details retrieved successfully", invoiceService.getInvoiceById(id));
    }

    @GetMapping("/number/{invoiceNumber}")
    public ApiResponse<CustomerInvoice> getInvoiceByNumber(@PathVariable String invoiceNumber) {
        return ApiResponse.ok("Invoice details retrieved successfully", invoiceService.getInvoiceByNumber(invoiceNumber));
    }

    @PostMapping
    public ApiResponse<CustomerInvoice> createInvoice(@Valid @RequestBody CustomerInvoiceRequest request) {
        CustomerInvoice created = invoiceService.createInvoice(request);
        return ApiResponse.ok("Customer invoice created successfully", created);
    }

    @PostMapping("/generate/{pickOrderId}")
    public ApiResponse<CustomerInvoice> generateInvoiceForPickOrder(@PathVariable Long pickOrderId) {
        CustomerInvoice generated = invoiceService.generateInvoiceForPickOrder(pickOrderId);
        return ApiResponse.ok("Invoice generated for pick order successfully", generated);
    }

    @PutMapping("/{id}/issue")
    public ApiResponse<CustomerInvoice> issueInvoice(@PathVariable Long id) {
        CustomerInvoice issued = invoiceService.issueInvoice(id);
        return ApiResponse.ok("Invoice issued successfully", issued);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteInvoice(@PathVariable Long id) {
        invoiceService.deleteInvoice(id);
        return ApiResponse.ok("Invoice deleted successfully", null);
    }
}
