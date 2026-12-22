package libi.example.Autonomous.robotic.warehouse.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class PaymentRequest {
    @NotBlank(message = "Payment type is required (CUSTOMER or VENDOR)")
    private String paymentType;

    @NotBlank(message = "Reference type is required (INVOICE or VENDOR_BILL)")
    private String referenceType;

    @NotNull(message = "Reference ID is required")
    private Long referenceId;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
    private Double amount;

    @NotBlank(message = "Payment method is required")
    private String paymentMethod; // BANK_TRANSFER, CASH, CARD, UPI

    private String transactionReference; // If omitted, system generates unique reference

    private String notes;

    public PaymentRequest() {}

    public PaymentRequest(String paymentType, String referenceType, Long referenceId, Double amount, String paymentMethod, String transactionReference, String notes) {
        this.paymentType = paymentType;
        this.referenceType = referenceType;
        this.referenceId = referenceId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.transactionReference = transactionReference;
        this.notes = notes;
    }

    public String getPaymentType() { return paymentType; }
    public void setPaymentType(String paymentType) { this.paymentType = paymentType; }

    public String getReferenceType() { return referenceType; }
    public void setReferenceType(String referenceType) { this.referenceType = referenceType; }

    public Long getReferenceId() { return referenceId; }
    public void setReferenceId(Long referenceId) { this.referenceId = referenceId; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getTransactionReference() { return transactionReference; }
    public void setTransactionReference(String transactionReference) { this.transactionReference = transactionReference; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}

