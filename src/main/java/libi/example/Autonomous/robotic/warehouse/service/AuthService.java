package libi.example.Autonomous.robotic.warehouse.service;

import libi.example.Autonomous.robotic.warehouse.dto.LoginRequest;
import libi.example.Autonomous.robotic.warehouse.dto.LoginResponse;
import libi.example.Autonomous.robotic.warehouse.dto.UserDto;
import libi.example.Autonomous.robotic.warehouse.entity.User;
import libi.example.Autonomous.robotic.warehouse.exception.BusinessException;
import libi.example.Autonomous.robotic.warehouse.exception.ResourceNotFoundException;
import libi.example.Autonomous.robotic.warehouse.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final AuditService auditService;

    public AuthService(UserRepository userRepository, AuditService auditService) {
        this.userRepository = userRepository;
        this.auditService = auditService;
    }

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail().trim().toLowerCase())
                .orElseThrow(() -> new BusinessException("Invalid email or password", "AUTH_FAILED"));

        if (!user.getPassword().equals(request.getPassword().trim())) {
            throw new BusinessException("Invalid email or password", "AUTH_FAILED");
        }

        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            throw new BusinessException("User account is inactive", "USER_INACTIVE");
        }

        // Generate demo session token
        String token = "SMARTFULFILL-" + UUID.randomUUID().toString();

        auditService.logAction(user.getUserId(), user.getEmail(), "LOGIN", "USER", user.getUserId(),
                "User " + user.getName() + " (" + user.getRole() + ") logged in successfully");

        return new LoginResponse(token, new UserDto(user));
    }

    public UserDto getUserByEmail(String email) {
        User user = userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
        return new UserDto(user);
    }
}

