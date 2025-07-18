package com.personal_finance.personal_finance.service.general.impl;

import com.personal_finance.personal_finance.dto.*;
import com.personal_finance.personal_finance.dto.transaction.response.RecurringBillsSummaryResponse;
import com.personal_finance.personal_finance.dto.transaction.response.TransactionDataResponse;
import com.personal_finance.personal_finance.dto.transaction.response.TransactionSummaryResponse;
import com.personal_finance.personal_finance.entity.Budget;
import com.personal_finance.personal_finance.entity.Pot;
import com.personal_finance.personal_finance.entity.User;
import com.personal_finance.personal_finance.entity.transaction.Transaction;
import com.personal_finance.personal_finance.mapper.transaction.TransactionMapper;
import com.personal_finance.personal_finance.repository.BudgetRepository;
import com.personal_finance.personal_finance.repository.PotRepository;
import com.personal_finance.personal_finance.repository.transaction.TransactionRepository;
import com.personal_finance.personal_finance.security.UserAuthHelperService;
import com.personal_finance.personal_finance.service.general.GeneralApplicationService;
import com.personal_finance.personal_finance.service.transaction.impl.TransactionServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class GeneralApplicationServiceImpl implements GeneralApplicationService {

    private final TransactionServiceImpl transactionService;
    private final UserAuthHelperService userAuthHelperService;
    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;
    private final PotRepository potRepository;

    @Override
    public DashboardResponse getDashboardData() {
        User currentUser = userAuthHelperService.getCurrentUser();

        TransactionDataResponse transactionDataResponse = transactionService.getTransactionBalance();

        return DashboardResponse.builder()
                .transactionData(transactionDataResponse)
                .transactionList(getRecentTransactions(currentUser))
                .recurringBills(getRecentRecurringTransactionTemplates(3))
                .budgetSummary(getBudgetSummary(currentUser))
                .potSummary(getPotSummary(currentUser))
                .build();
    }

    private List<TransactionSummaryResponse> getRecentTransactions(User currentUser) {

        Sort sortByDateDesc = Sort.by(Sort.Direction.DESC, "transactionDate");

        PageRequest pageRequest = PageRequest.of(0, 5, sortByDateDesc);

        List<Transaction> recentTransactions = transactionRepository.findByUserOrderByTransactionDateDesc(currentUser, pageRequest);

        return recentTransactions.stream()
                .map(TransactionMapper::toSummaryResponse)
                .collect(Collectors.toList());
    }

    private List<RecurringBillsSummaryResponse> getRecentRecurringTransactionTemplates(int limit) {
        User currentUser = userAuthHelperService.getCurrentUser();

        PageRequest pageRequest = PageRequest.of(0, limit);

        List<Transaction> recentRecurringTemplates =
                transactionRepository.findByUserAndIsRecurringTrueOrderByCreatedAtDesc(currentUser, pageRequest);

        return recentRecurringTemplates.stream()
                .map(transaction -> RecurringBillsSummaryResponse.builder()
                        .billId(transaction.getId())
                        .billTitle(transaction.getRecipientSender())
                        .amount(transaction.getAmount())
                        .build())
                .collect(Collectors.toList());

    }

    private DashboardBudgetSummaryResponse getBudgetSummary(User currentUser) {
        List<Budget> budgets = budgetRepository.findAllByUserId(currentUser.getId());

        List<DashboardBudgetListResponse> budgetsResponse = budgets.stream()
                .map(budget -> DashboardBudgetListResponse.builder()
                        .categoryName(budget.getCategory().getName())
                        .amount(budget.getMaxSpending())
                        .colorCode(budget.getColorTag().getHexCode())
                        .build())
                .toList();

        if (budgets.isEmpty()) {
            return DashboardBudgetSummaryResponse.builder()
                    .amountSpent(BigDecimal.ZERO)
                    .totalBudgetAmount(BigDecimal.ZERO)
                    .build();
        }
        return DashboardBudgetSummaryResponse.builder()
                .amountSpent(BigDecimal.ZERO)
                .totalBudgetAmount(calculateTotalMaxSpending(budgets))
                .budgets(budgetsResponse)
                .build();
    }

    public BigDecimal calculateTotalMaxSpending(List<Budget> budgets) {
        return BigDecimal.valueOf(budgets.stream()
                .mapToDouble(Budget::getMaxSpending)
                .sum());
    }

    private DashboardPotSummaryResponse getPotSummary(User currentUser){

        List<Pot> userActivePots = potRepository.findAllByUser(currentUser);

        List<PotSummaryResponse> potSummaries = userActivePots.stream()
                .map(pot -> PotSummaryResponse.builder()
                        .id(pot.getId())
                        .name(pot.getName())
                        .amountSaved(pot.getCurrentAmount())
                        .colorCode(pot.getColorTag().getHexCode())
                        .build())
                .toList();

        BigDecimal totalSavedAmount = userActivePots.stream()
                .map(Pot::getCurrentAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new DashboardPotSummaryResponse(
                totalSavedAmount,
                potSummaries
        );

    }
}
