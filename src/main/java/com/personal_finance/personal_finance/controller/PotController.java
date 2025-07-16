package com.personal_finance.personal_finance.controller;

import com.personal_finance.personal_finance.dto.ApiResponse;
import com.personal_finance.personal_finance.dto.request.PotRequest;
import com.personal_finance.personal_finance.dto.request.PotTransactionRequest;
import com.personal_finance.personal_finance.dto.transaction.response.PotResponse;
import com.personal_finance.personal_finance.security.AuthUser;
import com.personal_finance.personal_finance.service.PotService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/pots")
@RequiredArgsConstructor
@Slf4j
public class PotController {

    private final PotService potService;

    // Helper to get the current authenticated user's ID
    private Long getCurrentUserId(Authentication authentication) {
        return ((AuthUser) authentication.getPrincipal()).getId();
    }

    @PostMapping
    @PreAuthorize("hasAuthority('USER')") // Only authenticated users can create pots
    public ResponseEntity<ApiResponse<PotResponse>> createPot(
            @Valid @RequestBody PotRequest request,
            Authentication authentication) {
        Long userId = getCurrentUserId(authentication);
        log.info("Creating pot for user ID: {}", userId);
        PotResponse response = potService.createPot(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Pot created successfully", response));
    }

    @GetMapping("/{potId}")
    @PreAuthorize("hasAuthority('USER') and @potService.isOwner(#potId, principal.id)")
    public ResponseEntity<ApiResponse<PotResponse>> getPotById(
            @PathVariable Long potId,
            Authentication authentication) {
        Long userId = getCurrentUserId(authentication);
        log.info("Retrieving pot {} for user ID: {}", potId, userId);
        PotResponse response = potService.getPotById(potId, userId);
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponse<>(true, "Pot retrieved successfully", response));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('USER')") // User can view all their pots
    public ResponseEntity<ApiResponse<List<PotResponse>>> getAllPots(
            Authentication authentication) {
        Long userId = getCurrentUserId(authentication);
        log.info("Retrieving all pots for user ID: {}", userId);
        List<PotResponse> responses = potService.getAllPots(userId);
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponse<>(true, "Pots retrieved successfully", responses));
    }

    @PutMapping("/{potId}")
    @PreAuthorize("hasAuthority('USER') and @potService.isOwner(#potId, principal.id)")
    public ResponseEntity<ApiResponse<PotResponse>> updatePot(
            @PathVariable Long potId,
            @Valid @RequestBody PotRequest request,
            Authentication authentication) {
        Long userId = getCurrentUserId(authentication);
        log.info("Updating pot {} for user ID: {}", potId, userId);
        PotResponse response = potService.updatePot(potId, request, userId);
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponse<>(true, "Pot updated successfully", response));
    }

    @DeleteMapping("/{potId}")
    @PreAuthorize("hasAuthority('USER') and @potService.isOwner(#potId, principal.id)")
    public ResponseEntity<ApiResponse<Void>> deletePot(
            @PathVariable Long potId,
            Authentication authentication) {
        Long userId = getCurrentUserId(authentication);
        log.info("Deleting pot {} for user ID: {}", potId, userId);
        potService.deletePot(potId, userId);
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponse<>(true, "Pot deleted successfully"));
    }

    @PostMapping("/{potId}/add-funds")
    @PreAuthorize("hasAuthority('USER') and @potService.isOwner(#potId, principal.id)")
    public ResponseEntity<ApiResponse<PotResponse>> addFundsToPot(
            @PathVariable Long potId,
            @RequestBody PotTransactionRequest potTransactionRequest, // Using Map for simple amount
            Authentication authentication) {
        Long userId = getCurrentUserId(authentication);
        log.info("Adding funds to pot {} for user ID {}. Amount: {}", potId, userId, potTransactionRequest.amount());
        PotResponse response = potService.addFundsToPot(potId, userId, potTransactionRequest.amount());
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponse<>(true, "Funds added to pot successfully", response));
    }

    @PostMapping("/{potId}/withdraw-funds")
    @PreAuthorize("hasAuthority('USER') and @potService.isOwner(#potId, principal.id)")
    public ResponseEntity<ApiResponse<PotResponse>> withdrawFundsFromPot(
            @PathVariable Long potId,
            @RequestBody PotTransactionRequest potTransactionRequest, // Using Map for simple amount
            Authentication authentication) {
        Long userId = getCurrentUserId(authentication);
        log.info("Withdrawing funds from pot {} for user ID {}. Amount: {}", potId, userId, potTransactionRequest.amount());
        PotResponse response = potService.withdrawFundsFromPot(potId, userId, potTransactionRequest.amount());
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponse<>(true, "Funds withdrawn from pot successfully", response));
    }
}