package libi.example.Autonomous.robotic.warehouse.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "bins")
public class WarehouseBin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "bin_id")
    private Long binId;

    @Column(name = "bin_code", nullable = false, unique = true)
    private String binCode; // A1, A2, A3, B1, B2, B3, C1, C2, C3

    @Column(name = "warehouse_name", nullable = false)
    private String warehouseName = "SmartFulfill Central Hub";

    private String zone = "Zone A";

    @Column(name = "`row_number`")
    private Integer rowNumber;

    @Column(name = "`column_number`")
    private Integer columnNumber;

    @Column(nullable = false)
    private Integer capacity = 100;

    @Column(name = "current_quantity")
    private Integer currentQuantity = 0;

    @Column(nullable = false)
    private String status = "AVAILABLE"; // AVAILABLE, OCCUPIED, FULL, MAINTENANCE

    public WarehouseBin() {}

    public WarehouseBin(String binCode, String warehouseName, String zone, Integer rowNumber, Integer columnNumber, Integer capacity, Integer currentQuantity, String status) {
        this.binCode = binCode;
        this.warehouseName = warehouseName;
        this.zone = zone;
        this.rowNumber = rowNumber;
        this.columnNumber = columnNumber;
        this.capacity = capacity;
        this.currentQuantity = currentQuantity;
        this.status = status;
    }

    public Long getBinId() { return binId; }
    public void setBinId(Long binId) { this.binId = binId; }

    public String getBinCode() { return binCode; }
    public void setBinCode(String binCode) { this.binCode = binCode; }

    public String getWarehouseName() { return warehouseName; }
    public void setWarehouseName(String warehouseName) { this.warehouseName = warehouseName; }

    public String getZone() { return zone; }
    public void setZone(String zone) { this.zone = zone; }

    public Integer getRowNumber() { return rowNumber; }
    public void setRowNumber(Integer rowNumber) { this.rowNumber = rowNumber; }

    public Integer getColumnNumber() { return columnNumber; }
    public void setColumnNumber(Integer columnNumber) { this.columnNumber = columnNumber; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public Integer getCurrentQuantity() { return currentQuantity; }
    public void setCurrentQuantity(Integer currentQuantity) {
        this.currentQuantity = currentQuantity;
        updateStatusBasedOnOccupancy();
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public void updateStatusBasedOnOccupancy() {
        if ("MAINTENANCE".equalsIgnoreCase(this.status)) return;
        if (this.currentQuantity == null || this.currentQuantity <= 0) {
            this.status = "AVAILABLE";
        } else if (this.currentQuantity >= this.capacity) {
            this.status = "FULL";
        } else {
            this.status = "OCCUPIED";
        }
    }
}

