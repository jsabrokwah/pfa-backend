package com.personal_finance.personal_finance.dto.transaction.response;
import lombok.Builder;
import java.math.BigDecimal;

@Builder
public record ProjectedBillsSummaryDto(
        BigDecimal dueBillsValue,
        BigDecimal paidBillsValue,
        BigDecimal totalUpcomingBills,
        int dueBillsCount,
        int paidBillsCount,
        int upcomingBillsCount
) {
}