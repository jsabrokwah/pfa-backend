package com.personal_finance.personal_finance.dto;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record DashboardBudgetListResponse(
        String categoryName,
        Double amount,
        String colorCode
) {
}
