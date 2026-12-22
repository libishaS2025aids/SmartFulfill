package libi.example.Autonomous.robotic.warehouse.controller;

import jakarta.validation.Valid;
import libi.example.Autonomous.robotic.warehouse.dto.ApiResponse;
import libi.example.Autonomous.robotic.warehouse.dto.LoginRequest;
import libi.example.Autonomous.robotic.warehouse.dto.LoginResponse;
import libi.example.Autonomous.robotic.warehouse.dto.UserDto;
import libi.example.Autonomous.robotic.warehouse.service.AuthService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ApiResponse.ok("Login successful", response);
    }

    @GetMapping("/me")
    public ApiResponse<UserDto> getCurrentUser(@RequestParam(defaultValue = "admin@smartfulfill.com") String email) {
        UserDto user = authService.getUserByEmail(email);
        return ApiResponse.ok("User profile retrieved successfully", user);
    }
}
