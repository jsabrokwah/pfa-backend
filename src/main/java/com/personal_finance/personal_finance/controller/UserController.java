package com.personal_finance.personal_finance.controller;

import com.personal_finance.personal_finance.dto.ApiResponse;
import com.personal_finance.personal_finance.dto.AuthResponse;
import com.personal_finance.personal_finance.dto.request.ChangePasswordRequest;
import com.personal_finance.personal_finance.dto.request.UserResponse;
import com.personal_finance.personal_finance.dto.request.UserUpdateRequest;
import com.personal_finance.personal_finance.security.AuthUser;
import com.personal_finance.personal_finance.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    private String getCurrentUserEmail(Authentication authentication) {
        return authentication.getName();
    }


    private Long getCurrentUserId(Authentication authentication) {
        AuthUser authUser = (AuthUser) authentication.getPrincipal();
        return authUser.getId();
    }


    @GetMapping("/{userId}")
    @PreAuthorize("hasAuthority('USER') and #userId == authentication.principal.id or hasAuthority('ADMIN')")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long userId) {

        UserResponse userResponse = userService.getUserById(userId);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(true, "User profile retrieved successfully", userResponse));
    }

    @PutMapping("/{userId}")
    @PreAuthorize("hasAuthority('USER') and #userId == authentication.principal.id")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserProfile(
            @PathVariable Long userId,
            @Valid @RequestBody UserUpdateRequest request) {
        UserResponse userResponse = userService.updateUserProfile(userId, request);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(true, "User profile updated successfully", userResponse));
    }

    @DeleteMapping("/{userId}")
    @PreAuthorize("hasAuthority('USER') and #userId == authentication.principal.id")
    public ResponseEntity<ApiResponse<AuthResponse>> deleteUser(@PathVariable Long userId) {
        userService.deleteUser(userId);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(true, "User account deleted successfully"));
    }

     @PostMapping("/{userId}/change-password")
     @PreAuthorize("hasAuthority('USER') and #userId == authentication.principal.id")
     public ResponseEntity<ApiResponse<Void>> changePassword(@PathVariable Long userId, @RequestBody ChangePasswordRequest request) {
         userService.changePassword(userId, request.oldPassword(), request.newPassword());
         return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(true, "Password changed successfully"));
     }

    @GetMapping("/admin/all")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        List<UserResponse> userResponses = userService.getAllUsers();
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(true, "All users retrieved successfully", userResponses));
    }
}