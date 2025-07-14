package com.personal_finance.personal_finance.controller;

import com.personal_finance.personal_finance.dto.ApiResponse;
import com.personal_finance.personal_finance.dto.AuthResponse;
import com.personal_finance.personal_finance.dto.request.UserRegistrationRequest;
import com.personal_finance.personal_finance.dto.request.AdminRegistrationRequest;
import com.personal_finance.personal_finance.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> registerUser(@Valid @RequestBody UserRegistrationRequest request) {
        AuthResponse authResponse = authService.registerNewUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, "User registered successfully!", authResponse));
    }

    @PostMapping("/register/admin")
    public ResponseEntity<ApiResponse<AuthResponse>> registerAdmin(@Valid @RequestBody AdminRegistrationRequest request) {
        AuthResponse authResponse = authService.registerNewAdmin(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, "Admin registered successfully!", authResponse));
    }

}