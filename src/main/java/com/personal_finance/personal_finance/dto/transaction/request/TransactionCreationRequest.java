package com.personal_finance.personal_finance.dto.transaction.request;

import com.personal_finance.personal_finance.enums.transaction.TransactionFrequency;
import com.personal_finance.personal_finance.enums.transaction.TransactionType;
import com.personal_finance.personal_finance.validation.RecurringTransactionConstraint;
import com.personal_finance.personal_finance.validation.group.OnRecurring;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import jakarta.validation.groups.Default;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;

@RecurringTransactionConstraint(groups = Default.class)
public record TransactionCreationRequest(
        @NotBlank(message = "Recipient/Sender is required.")
        @Size(max = 255, message = "Recipient/Sender name cannot exceed 255 characters.")
        String recipientSender,

        @NotNull(message = "Transaction type is required.")
        TransactionType transactionType,

        @NotNull(message = "Category ID is required.")
        Long categoryId,

        Long budgetId,

        @NotNull(message = "Amount is required.")
        @DecimalMin(value = "0.01", message = "Amount must be a positive numeric value.")
        BigDecimal amount,

        @NotNull(message = "Transaction date is required.")
        @PastOrPresent(message = "Transaction date cannot be in the future.")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate transactionDate,

        @NotNull(message = "Please specify if this is a recurring transaction.")
        Boolean isRecurring,

        @FutureOrPresent(message = "End date must be in the present or future.")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        @NotNull(message = "End date is required for recurring transactions.", groups = OnRecurring.class)
        LocalDate endDate,

        @NotNull(message = "Frequency is required for recurring transactions.", groups = OnRecurring.class)
        TransactionFrequency frequency,

        MultipartFile transactionImageFile

) {
}
