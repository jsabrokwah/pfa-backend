package com.personal_finance.personal_finance.dto.transaction.response;

import com.personal_finance.personal_finance.enums.transaction.TransactionFrequency;
import com.personal_finance.personal_finance.enums.transaction.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record TransactionResponse(Long id,
                                  Long userId,
                                  String recipientSender,
                                  BigDecimal amount,
                                  TransactionType type,
                                  String categoryName,
                                  LocalDate transactionDate,
                                  boolean isRecurring,
                                  TransactionFrequency frequency,
                                  LocalDate endDate,
                                  String transactionImage,
                                  Long categoryId,
                                  LocalDateTime createdAt) {
}
