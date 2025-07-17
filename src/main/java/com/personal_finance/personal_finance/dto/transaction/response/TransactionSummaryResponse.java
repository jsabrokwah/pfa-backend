package com.personal_finance.personal_finance.dto.transaction.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionSummaryResponse(
        Long transactionId,
        String transactionImage,
        String recipientSender,
        BigDecimal amount,
        LocalDate transactionDate
) {
}
