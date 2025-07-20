package com.personal_finance.personal_finance.controller;

import com.personal_finance.personal_finance.dto.ApiResponse;
import com.personal_finance.personal_finance.dto.AuthResponse;
import com.personal_finance.personal_finance.dto.UserResponse;
import com.personal_finance.personal_finance.dto.request.ChangePasswordRequest;
import com.personal_finance.personal_finance.dto.request.UserUpdateRequest;
import com.personal_finance.personal_finance.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "User Management", description = "Operations related to user profiles")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasAuthority('USER') and #userId == authentication.principal.id or hasAuthority('ADMIN')")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long userId) {

        UserResponse userResponse = userService.getUserById(userId);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(true, "User profile retrieved successfully", userResponse));
    }

    @PutMapping("/{userId}/profile-image")
    @Operation(summary = "Update user profile image")
    @PreAuthorize("hasAuthority('USER') and #userId == authentication.principal.id")
    public ResponseEntity<ApiResponse<UserResponse>> updateProfileImage(
            @PathVariable Long userId,
            @Parameter(description = "Profile image file", content = @Content(mediaType = MediaType.MULTIPART_FORM_DATA_VALUE))
            @RequestParam("file") MultipartFile file) throws IOException {

        UserResponse response = userService.updateProfileImage(userId, file);
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Profile image updated successfully", response));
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