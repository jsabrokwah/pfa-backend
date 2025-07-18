package com.personal_finance.personal_finance.controller;

import com.personal_finance.personal_finance.dto.ApiResponse;
import com.personal_finance.personal_finance.dto.AuthResponse;
import com.personal_finance.personal_finance.dto.request.*;
import com.personal_finance.personal_finance.service.AuthService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "Operations related to application authentication.")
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


    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> loginUser(@Valid @RequestBody UserLoginRequest request) {
        AuthResponse authResponse = authService.loginUser(request);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(true, "Login successful", authResponse));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logoutUser(@RequestHeader(value = "Authorization", required = false) String authHeader,
                                                        @Valid @RequestBody LogoutRequest logoutRequest) {
        String accessToken = (authHeader != null && authHeader.startsWith("Bearer ")) ? authHeader.substring(7) : null;
        authService.logoutUser(accessToken, logoutRequest.refreshToken());
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(true, "Logged out successfully."));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshAccessToken(
            @Valid @RequestBody LogoutRequest refreshRequest) {
        AuthResponse authResponse = authService.refreshAccessToken(refreshRequest.refreshToken());
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(true, "Access token refreshed successfully!", authResponse));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        authService.requestPasswordReset(request.email());
        return ResponseEntity.ok(new ApiResponse<>(true, "If an account with that email exists, a password reset link has been sent."));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request.token(), request.newPassword(), request.confirmNewPassword());
        return ResponseEntity.ok(new ApiResponse<>(true, "Password has been reset successfully. You can now log in with your new password."));
    }


}