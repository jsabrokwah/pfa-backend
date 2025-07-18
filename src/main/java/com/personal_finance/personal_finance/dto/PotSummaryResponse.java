package com.personal_finance.personal_finance.dto;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record PotSummaryResponse(
        Long id,
        String name,
        BigDecimal amountSaved,
        String colorCode
) {
}
