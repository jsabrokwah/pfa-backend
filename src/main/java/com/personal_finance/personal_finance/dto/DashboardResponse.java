package com.personal_finance.personal_finance.dto;

import com.personal_finance.personal_finance.dto.transaction.response.RecurringBillsSummaryResponse;
import com.personal_finance.personal_finance.dto.transaction.response.TransactionDataResponse;
import com.personal_finance.personal_finance.dto.transaction.response.TransactionSummaryResponse;
import lombok.Builder;

import java.util.List;

@Builder
public record DashboardResponse(
        TransactionDataResponse transactionData,
        List<TransactionSummaryResponse> transactionList,
        List<RecurringBillsSummaryResponse> recurringBills,
        DashboardBudgetSummaryResponse budgetSummary,
        DashboardPotSummaryResponse potSummary
) {
}
