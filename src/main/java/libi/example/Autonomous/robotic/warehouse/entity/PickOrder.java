package libi.example.Autonomous.robotic.warehouse.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pick_orders")
public class PickOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "pick_order_id")
    private Long pickOrderId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "merchant_id", nullable = false)
    private Merchant merchant;

    @Column(name = "order_date", nullable = false)
    private LocalDateTime orderDate = LocalDateTime.now();

    @Column(nullable = false)
    private String priority = "NORMAL"; // NORMAL, HIGH, URGENT

    @Column(nullable = false)
    private String status = "CREATED"; // CREATED, INVENTORY_CHECKED, ASSIGNED, PICKING, COMPLETED, CANCELLED

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "assigned_amr_id")
    private Amr assignedAmr;

    @Column(name = "total_items", nullable = false)
    private Integer totalItems = 0;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @OneToMany(mappedBy = "pickOrder", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<PickOrderItem> items = new ArrayList<>();

    public PickOrder() {}

    public PickOrder(Merchant merchant, String priority) {
        this.merchant = merchant;
        this.priority = priority;
        this.orderDate = LocalDateTime.now();
        this.status = "CREATED";
        this.totalItems = 0;
    }

    public Long getPickOrderId() { return pickOrderId; }
    public void setPickOrderId(Long pickOrderId) { this.pickOrderId = pickOrderId; }

    public Merchant getMerchant() { return merchant; }
    public void setMerchant(Merchant merchant) { this.merchant = merchant; }

    public LocalDateTime getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDateTime orderDate) { this.orderDate = orderDate; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Amr getAssignedAmr() { return assignedAmr; }
    public void setAssignedAmr(Amr assignedAmr) { this.assignedAmr = assignedAmr; }

    public Integer getTotalItems() { return totalItems; }
    public void setTotalItems(Integer totalItems) { this.totalItems = totalItems; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }

    public List<PickOrderItem> getItems() { return items; }
    public void setItems(List<PickOrderItem> items) { this.items = items; }

    public void addItem(PickOrderItem item) {
        items.add(item);
        item.setPickOrder(this);
    }
}

