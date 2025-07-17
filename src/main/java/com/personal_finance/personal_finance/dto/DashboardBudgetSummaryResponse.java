package com.personal_finance.personal_finance.dto;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;

@Builder
public record DashboardBudgetSummaryResponse(
        BigDecimal amountSpent,
        BigDecimal totalBudgetAmount,
        List<DashboardBudgetListResponse> budgets
) {
}
