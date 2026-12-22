package libi.example.Autonomous.robotic.warehouse.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "pick_order_items")
public class PickOrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "item_id")
    private Long pickOrderItemId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pick_order_id", nullable = false)
    @JsonIgnore
    private PickOrder pickOrder;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Product product;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "bin_id")
    private WarehouseBin bin;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private String status = "PENDING"; // PENDING, PICKED

    public PickOrderItem() {}

    public PickOrderItem(PickOrder pickOrder, Product product, WarehouseBin bin, Integer quantity) {
        this.pickOrder = pickOrder;
        this.product = product;
        this.bin = bin;
        this.quantity = quantity;
        this.status = "PENDING";
    }

    public Long getPickOrderItemId() { return pickOrderItemId; }
    public void setPickOrderItemId(Long pickOrderItemId) { this.pickOrderItemId = pickOrderItemId; }

    public PickOrder getPickOrder() { return pickOrder; }
    public void setPickOrder(PickOrder pickOrder) { this.pickOrder = pickOrder; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public WarehouseBin getBin() { return bin; }
    public void setBin(WarehouseBin bin) { this.bin = bin; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}

