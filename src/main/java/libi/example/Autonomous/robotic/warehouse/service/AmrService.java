package libi.example.Autonomous.robotic.warehouse.service;

import libi.example.Autonomous.robotic.warehouse.entity.Amr;
import libi.example.Autonomous.robotic.warehouse.exception.BusinessException;
import libi.example.Autonomous.robotic.warehouse.exception.DuplicateResourceException;
import libi.example.Autonomous.robotic.warehouse.exception.ResourceNotFoundException;
import libi.example.Autonomous.robotic.warehouse.repository.AmrRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class AmrService {

    private final AmrRepository amrRepository;
    private final AuditService auditService;

    public AmrService(AmrRepository amrRepository, AuditService auditService) {
        this.amrRepository = amrRepository;
        this.auditService = auditService;
    }

    public List<Amr> getAllAmrs() {
        return amrRepository.findAll();
    }

    public Amr getAmrById(Long id) {
        return amrRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AMR Robot not found with ID: " + id));
    }

    public Amr getAmrByCode(String robotCode) {
        return amrRepository.findByRobotCode(robotCode.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("AMR Robot not found with code: " + robotCode));
    }

    public List<Amr> getAmrsByStatus(String status) {
        return amrRepository.findByStatus(status.toUpperCase());
    }

    public Optional<Amr> findBestAvailableRobot() {
        // Business Rule 2: status = AVAILABLE, battery >= 30%, not MAINTENANCE, highest battery
        List<Amr> eligible = amrRepository.findAvailableRobotsForAssignment();
        return eligible.isEmpty() ? Optional.empty() : Optional.of(eligible.get(0));
    }

    @Transactional
    public Amr createAmr(Amr amr) {
        if (amrRepository.existsByRobotCode(amr.getRobotCode().toUpperCase())) {
            throw new DuplicateResourceException("Robot code already exists: " + amr.getRobotCode());
        }
        amr.setRobotCode(amr.getRobotCode().toUpperCase());
        if (amr.getBatteryPercentage() == null) {
            amr.setBatteryPercentage(100);
        }
        if (amr.getStatus() == null) {
            amr.setStatus("AVAILABLE");
        }
        Amr saved = amrRepository.save(amr);
        auditService.logAction(null, "system", "CREATE", "AMR", saved.getAmrId(),
                "Added AMR robot: " + saved.getRobotCode() + " (" + saved.getRobotName() + ")");
        return saved;
    }

    @Transactional
    public Amr updateAmr(Long id, Amr updated) {
        Amr existing = getAmrById(id);
        if (!existing.getRobotCode().equalsIgnoreCase(updated.getRobotCode()) &&
            amrRepository.existsByRobotCode(updated.getRobotCode())) {
            throw new DuplicateResourceException("Robot code already exists: " + updated.getRobotCode());
        }
        existing.setRobotCode(updated.getRobotCode().toUpperCase());
        existing.setRobotName(updated.getRobotName());
        existing.setBatteryPercentage(updated.getBatteryPercentage());
        existing.setStatus(updated.getStatus());
        existing.setCurrentLocation(updated.getCurrentLocation());
        existing.setLastServiceDate(updated.getLastServiceDate());
        auditService.logAction(null, "system", "UPDATE", "AMR", id,
                "Updated AMR: " + existing.getRobotCode() + " - Status: " + existing.getStatus());
        return amrRepository.save(existing);
    }

    @Transactional
    public Amr updateStatus(Long id, String newStatus) {
        Amr existing = getAmrById(id);
        String status = newStatus.toUpperCase();
        if ("ASSIGNED".equalsIgnoreCase(status) || "MOVING".equalsIgnoreCase(status) || "PICKING".equalsIgnoreCase(status)) {
            if ("MAINTENANCE".equalsIgnoreCase(existing.getStatus())) {
                throw new BusinessException("Cannot assign AMR in MAINTENANCE state", "ROBOT_UNDER_MAINTENANCE");
            }
            if (existing.getBatteryPercentage() != null && existing.getBatteryPercentage() < 30) {
                throw new BusinessException("Cannot assign AMR with battery < 30% (" + existing.getBatteryPercentage() + "%)", "LOW_BATTERY");
            }
        }
        existing.setStatus(status);
        auditService.logAction(null, "system", "STATUS_CHANGE", "AMR", id,
                "AMR " + existing.getRobotCode() + " status changed to " + status);
        return amrRepository.save(existing);
    }

    @Transactional
    public Amr updateBattery(Long id, int batteryPercentage) {
        if (batteryPercentage < 0 || batteryPercentage > 100) {
            throw new BusinessException("Battery percentage must be between 0 and 100", "INVALID_BATTERY");
        }
        Amr existing = getAmrById(id);
        existing.setBatteryPercentage(batteryPercentage);
        if (batteryPercentage < 20 && !"CHARGING".equalsIgnoreCase(existing.getStatus())) {
            existing.setStatus("CHARGING");
            existing.setCurrentLocation("CHARGING_DOCK");
        }
        return amrRepository.save(existing);
    }

    @Transactional
    public Amr updateLocation(Long id, String location) {
        Amr existing = getAmrById(id);
        existing.setCurrentLocation(location);
        return amrRepository.save(existing);
    }

    @Transactional
    public void deleteAmr(Long id) {
        Amr existing = getAmrById(id);
        amrRepository.delete(existing);
        auditService.logAction(null, "system", "DELETE", "AMR", id,
                "Deleted AMR: " + existing.getRobotCode());
    }
}

