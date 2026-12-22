package libi.example.Autonomous.robotic.warehouse.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "vendor_bills")
public class VendorBill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "vendor_bill_id")
    private Long vendorBillId;

    @Column(name = "bill_number", nullable = false, unique = true)
    private String billNumber;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "vendor_id", nullable = false)
    private Vendor vendor;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "purchase_order_id")
    private PurchaseOrder purchaseOrder;

    @Column(name = "bill_date", nullable = false)
    private LocalDateTime billDate = LocalDateTime.now();

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "total_amount", nullable = false)
    private Double totalAmount = 0.0;

    @Column(name = "paid_amount", nullable = false)
    private Double paidAmount = 0.0;

    @Column(nullable = false)
    private String status = "UNPAID"; // UNPAID, PARTIALLY_PAID, PAID, OVERDUE

    public VendorBill() {}

    public VendorBill(String billNumber, Vendor vendor, PurchaseOrder purchaseOrder, Double totalAmount, LocalDate dueDate) {
        this.billNumber = billNumber;
        this.vendor = vendor;
        this.purchaseOrder = purchaseOrder;
        this.totalAmount = totalAmount;
        this.paidAmount = 0.0;
        this.dueDate = dueDate;
        this.billDate = LocalDateTime.now();
        this.status = "UNPAID";
    }

    public Long getVendorBillId() { return vendorBillId; }
    public void setVendorBillId(Long vendorBillId) { this.vendorBillId = vendorBillId; }

    public String getBillNumber() { return billNumber; }
    public void setBillNumber(String billNumber) { this.billNumber = billNumber; }

    public Vendor getVendor() { return vendor; }
    public void setVendor(Vendor vendor) { this.vendor = vendor; }

    public PurchaseOrder getPurchaseOrder() { return purchaseOrder; }
    public void setPurchaseOrder(PurchaseOrder purchaseOrder) { this.purchaseOrder = purchaseOrder; }

    public LocalDateTime getBillDate() { return billDate; }
    public void setBillDate(LocalDateTime billDate) { this.billDate = billDate; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public Double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(Double totalAmount) { this.totalAmount = totalAmount; }

    public Double getPaidAmount() { return paidAmount; }
    public void setPaidAmount(Double paidAmount) { this.paidAmount = paidAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Double getOutstandingAmount() {
        return Math.max(0.0, (totalAmount != null ? totalAmount : 0.0) - (paidAmount != null ? paidAmount : 0.0));
    }
}

