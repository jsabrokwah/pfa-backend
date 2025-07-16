package com.personal_finance.personal_finance.dto.transaction.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Builder
public record ProjectedBillDto(
        Long transactionId,
        String billTitle,
        LocalDate dueDate,
        BigDecimal amount,
        String transactionImage
) {
}