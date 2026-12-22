package libi.example.Autonomous.robotic.warehouse.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public class PickOrderRequest {
    @NotNull(message = "Merchant ID is required")
    private Long merchantId;

    private String priority = "NORMAL"; // NORMAL, HIGH, URGENT

    @NotEmpty(message = "At least one order item is required")
    private List<PickOrderItemRequest> items;

    public PickOrderRequest() {}

    public PickOrderRequest(Long merchantId, String priority, List<PickOrderItemRequest> items) {
        this.merchantId = merchantId;
        this.priority = priority;
        this.items = items;
    }

    public Long getMerchantId() { return merchantId; }
    public void setMerchantId(Long merchantId) { this.merchantId = merchantId; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public List<PickOrderItemRequest> getItems() { return items; }
    public void setItems(List<PickOrderItemRequest> items) { this.items = items; }
}

