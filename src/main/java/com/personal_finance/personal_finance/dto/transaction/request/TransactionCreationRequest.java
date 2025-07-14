package com.personal_finance.personal_finance.dto.transaction.request;

import com.personal_finance.personal_finance.enums.transaction.TransactionFrequency;
import com.personal_finance.personal_finance.enums.transaction.TransactionType;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionCreationRequest(
        @NotBlank(message = "Recipient/Sender is required.")
        @Size(max = 255, message = "Recipient/Sender name cannot exceed 255 characters.")
        String recipientSender,

        @NotNull(message = "Transaction type is required.")
        TransactionType transactionType,

        @NotNull(message = "Category ID is required.")
        Long categoryId,

        @NotNull(message = "Amount is required.")
        @DecimalMin(value = "0.01", message = "Amount must be a positive numeric value.")
        BigDecimal amount,

        @NotNull(message = "Transaction date is required.")
        @PastOrPresent(message = "Transaction date cannot be in the future.")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate transactionDate,

        boolean isRecurring,

        @FutureOrPresent(message = "End date must be in the present or future.")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate endDate,

        TransactionFrequency frequency,

        @Pattern(regexp = "^(http|https)://.*\\.(jpg|jpeg|png|gif|bmp|webp)$|^$", message = "Invalid image URL format.")
        String transactionImage

) {
}
