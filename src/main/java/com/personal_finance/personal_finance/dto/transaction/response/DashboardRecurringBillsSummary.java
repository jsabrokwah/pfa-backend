package com.personal_finance.personal_finance.dto.transaction.response;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record DashboardRecurringBillsSummary(BigDecimal paidRecurringBillsValue,
                                             BigDecimal totalUpcomingBillsValue,
                                             BigDecimal dueSoonBillsValue) {
}
