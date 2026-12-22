package libi.example.Autonomous.robotic.warehouse.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

public class CustomerInvoiceRequest {
    @NotNull(message = "Merchant ID is required")
    private Long merchantId;

    private Long pickOrderId;

    private LocalDate dueDate;

    private Double tax = 0.0;

    @NotEmpty(message = "At least one invoice item is required")
    private List<CustomerInvoiceItemRequest> items;

    public CustomerInvoiceRequest() {}

    public CustomerInvoiceRequest(Long merchantId, Long pickOrderId, LocalDate dueDate, Double tax, List<CustomerInvoiceItemRequest> items) {
        this.merchantId = merchantId;
        this.pickOrderId = pickOrderId;
        this.dueDate = dueDate;
        this.tax = tax;
        this.items = items;
    }

    public Long getMerchantId() { return merchantId; }
    public void setMerchantId(Long merchantId) { this.merchantId = merchantId; }

    public Long getPickOrderId() { return pickOrderId; }
    public void setPickOrderId(Long pickOrderId) { this.pickOrderId = pickOrderId; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public Double getTax() { return tax; }
    public void setTax(Double tax) { this.tax = tax; }

    public List<CustomerInvoiceItemRequest> getItems() { return items; }
    public void setItems(List<CustomerInvoiceItemRequest> items) { this.items = items; }
}

