package libi.example.Autonomous.robotic.warehouse.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "amrs")
public class Amr {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "amr_id")
    private Long amrId;

    @Column(name = "robot_code", nullable = false, unique = true)
    private String robotCode; // AMR001, AMR002

    @Column(name = "robot_name", nullable = false)
    private String robotName; // Robot-01

    @Column(name = "battery_percentage", nullable = false)
    private Integer batteryPercentage = 100;

    @Column(nullable = false)
    private String status = "AVAILABLE"; // AVAILABLE, ASSIGNED, MOVING, PICKING, COMPLETED, CHARGING, MAINTENANCE, OFFLINE

    @Column(name = "current_location")
    private String currentLocation = "A1";

    @Column(name = "last_service_date")
    private LocalDate lastServiceDate = LocalDate.now();

    @Column(name = "total_picks", nullable = false)
    private Integer totalPicks = 0;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    public Amr() {}

    public Amr(String robotCode, String robotName, Integer batteryPercentage, String status, String currentLocation) {
        this.robotCode = robotCode;
        this.robotName = robotName;
        this.batteryPercentage = batteryPercentage;
        this.status = status;
        this.currentLocation = currentLocation;
        this.lastServiceDate = LocalDate.now();
        this.totalPicks = 0;
        this.createdAt = LocalDateTime.now();
    }

    public Long getAmrId() { return amrId; }
    public void setAmrId(Long amrId) { this.amrId = amrId; }

    public String getRobotCode() { return robotCode; }
    public void setRobotCode(String robotCode) { this.robotCode = robotCode; }

    public String getRobotName() { return robotName; }
    public void setRobotName(String robotName) { this.robotName = robotName; }

    public Integer getBatteryPercentage() { return batteryPercentage; }
    public void setBatteryPercentage(Integer batteryPercentage) { this.batteryPercentage = batteryPercentage; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCurrentLocation() { return currentLocation; }
    public void setCurrentLocation(String currentLocation) { this.currentLocation = currentLocation; }

    public LocalDate getLastServiceDate() { return lastServiceDate; }
    public void setLastServiceDate(LocalDate lastServiceDate) { this.lastServiceDate = lastServiceDate; }

    public Integer getTotalPicks() { return totalPicks; }
    public void setTotalPicks(Integer totalPicks) { this.totalPicks = totalPicks; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getBatteryHealth() {
        if (batteryPercentage == null) return "UNKNOWN";
        if (batteryPercentage > 60) return "HEALTHY";
        if (batteryPercentage >= 30) return "MEDIUM";
        return "LOW";
    }

    public boolean isEligibleForAssignment() {
        return "AVAILABLE".equalsIgnoreCase(this.status) 
            && this.batteryPercentage != null 
            && this.batteryPercentage >= 30;
    }
}

