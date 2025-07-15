package com.personal_finance.personal_finance.dto.transaction.response;

import java.math.BigDecimal;

public record TransactionDataResponse(
        BigDecimal balance,
        BigDecimal income,
        BigDecimal expense
) {
}
