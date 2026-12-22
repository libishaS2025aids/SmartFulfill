package libi.example.Autonomous.robotic.warehouse.dto;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public class PurchaseOrderRequest {
    @NotNull(message = "Vendor ID is required")
    private Long vendorId;

    private LocalDate expectedDate;

    @NotEmpty(message = "At least one purchase item is required")
    private List<PurchaseOrderItemRequest> items;

    public PurchaseOrderRequest() {}

    public PurchaseOrderRequest(Long vendorId, LocalDate expectedDate, List<PurchaseOrderItemRequest> items) {
        this.vendorId = vendorId;
        this.expectedDate = expectedDate;
        this.items = items;
    }

    public Long getVendorId() { return vendorId; }
    public void setVendorId(Long vendorId) { this.vendorId = vendorId; }

    public LocalDate getExpectedDate() { return expectedDate; }
    public void setExpectedDate(LocalDate expectedDate) { this.expectedDate = expectedDate; }

    public List<PurchaseOrderItemRequest> getItems() { return items; }
    public void setItems(List<PurchaseOrderItemRequest> items) { this.items = items; }
}

