package libi.example.Autonomous.robotic.warehouse.dto;

import jakarta.validation.constraints.NotNull;

public class StockAdjustmentRequest {
    @NotNull(message = "Product ID is required")
    private Long productId;

    @NotNull(message = "Bin ID is required")
    private Long binId;

    @NotNull(message = "Quantity is required")
    private Integer quantity; // Can be positive (addition) or negative (deduction/damage)

    private String reason;

    public StockAdjustmentRequest() {}

    public StockAdjustmentRequest(Long productId, Long binId, Integer quantity, String reason) {
        this.productId = productId;
        this.binId = binId;
        this.quantity = quantity;
        this.reason = reason;
    }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public Long getBinId() { return binId; }
    public void setBinId(Long binId) { this.binId = binId; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}

