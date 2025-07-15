package com.personal_finance.personal_finance.dto.transaction.request;

import com.personal_finance.personal_finance.enums.transaction.TransactionFrequency;
import com.personal_finance.personal_finance.enums.transaction.TransactionType;
import com.personal_finance.personal_finance.validation.RecurringTransactionConstraint;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import jakarta.validation.groups.Default;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;

@RecurringTransactionConstraint(groups = Default.class)
public record TransactionUpdateRequest(
        @Size(max = 255, message = "Recipient/Sender name cannot exceed 255 characters.")
        String recipientSender,

        TransactionType transactionType,

        Long categoryId,

        @DecimalMin(value = "0.01", message = "Amount must be a positive numeric value.")
        BigDecimal amount,

        @PastOrPresent(message = "Transaction date cannot be in the future.")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate transactionDate,

        Boolean isRecurring,

        @FutureOrPresent(message = "End date must be in the present or future.")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate endDate,

        TransactionFrequency frequency,

        MultipartFile transactionImageFile,

        Boolean removeExistingImage
) {
}
