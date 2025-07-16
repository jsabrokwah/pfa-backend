package com.personal_finance.personal_finance.dto.request;

import com.personal_finance.personal_finance.enums.PotStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PotRequest(
        @NotBlank(message = "Pot name cannot be empty")
        @Size(max = 100, message = "Pot name cannot exceed 100 characters")
        String name,

        @NotNull(message = "Target amount cannot be null")
        @DecimalMin(value = "0.01", message = "Target amount must be greater than 0")
        BigDecimal targetAmount,

        // Current amount is typically managed by the system (e.g., initialized to 0, updated by transfers)
        // So, it's not usually part of the initial request.
        // If you allow setting initial current amount, make it @Nullable or remove validation.
        // For simplicity, we'll assume it starts at 0 and is managed by transactions.

        @NotBlank(message = "Theme color cannot be empty")
        @Size(max = 20, message = "Theme color must be a valid format (e.g., #RRGGBB)")
        String themeColor, // Storing as hex string

        @NotNull(message = "Start date cannot be null")
        LocalDateTime startDate,

        LocalDateTime endDate, // Can be null if no specific end date

        @NotNull(message = "Pot status cannot be null")
        PotStatus status // Initial status, typically ACTIVE
) {}