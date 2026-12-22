package libi.example.Autonomous.robotic.warehouse.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "customer_invoices")
public class CustomerInvoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "invoice_id")
    private Long invoiceId;

    @Column(name = "invoice_number", nullable = false, unique = true)
    private String invoiceNumber;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "merchant_id", nullable = false)
    private Merchant merchant;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "pick_order_id")
    private PickOrder pickOrder;

    @Column(name = "invoice_date", nullable = false)
    private LocalDateTime invoiceDate = LocalDateTime.now();

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(nullable = false)
    private Double subtotal = 0.0;

    @Column(nullable = false)
    private Double tax = 0.0;

    @Column(name = "total_amount", nullable = false)
    private Double totalAmount = 0.0;

    @Column(name = "paid_amount", nullable = false)
    private Double paidAmount = 0.0;

    @Column(nullable = false)
    private String status = "DRAFT"; // DRAFT, ISSUED, PARTIALLY_PAID, PAID, OVERDUE, CANCELLED

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<CustomerInvoiceItem> items = new ArrayList<>();

    public CustomerInvoice() {}

    public CustomerInvoice(String invoiceNumber, Merchant merchant, PickOrder pickOrder, LocalDate dueDate) {
        this.invoiceNumber = invoiceNumber;
        this.merchant = merchant;
        this.pickOrder = pickOrder;
        this.dueDate = dueDate;
        this.invoiceDate = LocalDateTime.now();
        this.status = "DRAFT";
        this.paidAmount = 0.0;
    }

    public Long getInvoiceId() { return invoiceId; }
    public void setInvoiceId(Long invoiceId) { this.invoiceId = invoiceId; }

    public String getInvoiceNumber() { return invoiceNumber; }
    public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }

    public Merchant getMerchant() { return merchant; }
    public void setMerchant(Merchant merchant) { this.merchant = merchant; }

    public PickOrder getPickOrder() { return pickOrder; }
    public void setPickOrder(PickOrder pickOrder) { this.pickOrder = pickOrder; }

    public LocalDateTime getInvoiceDate() { return invoiceDate; }
    public void setInvoiceDate(LocalDateTime invoiceDate) { this.invoiceDate = invoiceDate; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public Double getSubtotal() { return subtotal; }
    public void setSubtotal(Double subtotal) { this.subtotal = subtotal; }

    public Double getTax() { return tax; }
    public void setTax(Double tax) { this.tax = tax; }

    public Double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(Double totalAmount) { this.totalAmount = totalAmount; }

    public Double getPaidAmount() { return paidAmount; }
    public void setPaidAmount(Double paidAmount) { this.paidAmount = paidAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public List<CustomerInvoiceItem> getItems() { return items; }
    public void setItems(List<CustomerInvoiceItem> items) { this.items = items; }

    public void addItem(CustomerInvoiceItem item) {
        items.add(item);
        item.setInvoice(this);
        recalculateTotals();
    }

    public void recalculateTotals() {
        double sum = 0.0;
        for (CustomerInvoiceItem item : items) {
            if (item.getAmount() != null) {
                sum += item.getAmount();
            }
        }
        this.subtotal = sum;
        this.totalAmount = this.subtotal + (this.tax != null ? this.tax : 0.0);
    }

    public Double getOutstandingAmount() {
        return Math.max(0.0, (totalAmount != null ? totalAmount : 0.0) - (paidAmount != null ? paidAmount : 0.0));
    }
}

