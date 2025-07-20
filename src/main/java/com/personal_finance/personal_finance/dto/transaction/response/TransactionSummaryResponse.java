package com.personal_finance.personal_finance.dto.transaction.response;

import com.personal_finance.personal_finance.enums.transaction.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionSummaryResponse(
        Long transactionId,
        String transactionImage,
        String recipientSender,
        TransactionType transactionType,
        BigDecimal amount,
        LocalDate transactionDate
) {
}
