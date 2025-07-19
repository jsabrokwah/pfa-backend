package com.personal_finance.personal_finance.service.general.impl;

import com.personal_finance.personal_finance.dto.*;
import com.personal_finance.personal_finance.dto.transaction.response.*;
import com.personal_finance.personal_finance.entity.Budget;
import com.personal_finance.personal_finance.entity.Pot;
import com.personal_finance.personal_finance.entity.User;
import com.personal_finance.personal_finance.entity.transaction.Transaction;
import com.personal_finance.personal_finance.enums.transaction.TransactionFrequency;
import com.personal_finance.personal_finance.enums.transaction.TransactionType;
import com.personal_finance.personal_finance.mapper.transaction.TransactionMapper;
import com.personal_finance.personal_finance.repository.BudgetRepository;
import com.personal_finance.personal_finance.repository.PotRepository;
import com.personal_finance.personal_finance.repository.transaction.TransactionRepository;
import com.personal_finance.personal_finance.security.UserAuthHelperService;
import com.personal_finance.personal_finance.service.general.GeneralApplicationService;
import com.personal_finance.personal_finance.service.transaction.impl.TransactionServiceImpl;
import com.personal_finance.personal_finance.utils.TransactionUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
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
                .recurringBills(getRecurringBillsSummary(currentUser))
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


    public DashboardRecurringBillsSummary getRecurringBillsSummary(User currentUser) {

        List<Transaction> recurringTemplates = transactionRepository.findByUserAndIsRecurringTrue(currentUser);


        LocalDate projectionStartDate = LocalDate.now();
        int projectionHorizonInMonths = 24;
        LocalDate projectionEndDate = LocalDate.now().plusMonths(projectionHorizonInMonths);

        List<ProjectedBillDto> allProjectedBills = this.generateProjectedInstancesForSummary(
                recurringTemplates, projectionStartDate, projectionEndDate);


        BigDecimal paidRecurringBillsValue = BigDecimal.ZERO;
        BigDecimal totalUpcomingBillsValue = BigDecimal.ZERO;
        BigDecimal dueSoonBillsValue = BigDecimal.ZERO;

        LocalDate today = LocalDate.now();
        LocalDate sevenDaysFromNow = today.plusDays(7);


        for (ProjectedBillDto projectedBill : allProjectedBills) {
            if (projectedBill.dueDate().isBefore(today) || projectedBill.dueDate().isEqual(today)) {
                dueSoonBillsValue = dueSoonBillsValue.add(projectedBill.amount());
            } else if (projectedBill.dueDate().isAfter(today) && !projectedBill.dueDate().isAfter(sevenDaysFromNow)) {

                totalUpcomingBillsValue = totalUpcomingBillsValue.add(projectedBill.amount());
            }
        }

        LocalDate paidPeriodStartDate = LocalDate.now().minusMonths(3);
        LocalDate paidPeriodEndDate = LocalDate.now();

        List<Transaction> actualTransactionsInPaidPeriod = transactionRepository.findByUserAndTransactionDateBetween(
                currentUser, paidPeriodStartDate, paidPeriodEndDate
        );

        Set<String> recurringExpenseTitles = recurringTemplates.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .map(Transaction::getRecipientSender)
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

        for (Transaction actualTxn : actualTransactionsInPaidPeriod) {
            if (actualTxn.getType() == TransactionType.EXPENSE &&
                    recurringExpenseTitles.contains(actualTxn.getRecipientSender().toLowerCase())) {
                paidRecurringBillsValue = paidRecurringBillsValue.add(actualTxn.getAmount());
            }
        }

        return DashboardRecurringBillsSummary.builder()
                .paidRecurringBillsValue(paidRecurringBillsValue)
                .totalUpcomingBillsValue(totalUpcomingBillsValue)
                .dueSoonBillsValue(dueSoonBillsValue)
                .build();
    }


    /**
     * Helper method to generate future instances of recurring transactions for summary calculation.
     * This is a slightly different version than the one for paginated list, as it needs to project
     * over a fixed date range, not a fixed number of instances.
     *
     * @param recurringTransactions List of actual recurring Transaction entities.
     * @param projectionStartDate The date from which to start projecting instances.
     * @param projectionEndDate The date until which to project instances.
     * @return A list of ProjectedBillDto.
     */
    private List<ProjectedBillDto> generateProjectedInstancesForSummary(
            List<Transaction> recurringTransactions,
            LocalDate projectionStartDate,
            LocalDate projectionEndDate) {

        List<ProjectedBillDto> projectedBills = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (Transaction transaction : recurringTransactions) {
            LocalDate currentProjectedDate = transaction.getTransactionDate();

            if (currentProjectedDate.isBefore(today) || currentProjectedDate.isEqual(today)) {
                currentProjectedDate = this.getNextUpcomingDate(transaction, today);
            }

            LocalDate effectiveProjectionEndDate = transaction.getEndDate() != null && transaction.getEndDate().isBefore(projectionEndDate)
                    ? transaction.getEndDate()
                    : projectionEndDate;


            while (!currentProjectedDate.isAfter(effectiveProjectionEndDate)) {
                if (!currentProjectedDate.isBefore(projectionStartDate)) {
                    projectedBills.add(ProjectedBillDto.builder()
                            .transactionId(transaction.getId())
                            .billTitle(transaction.getRecipientSender())
                            .dueDate(currentProjectedDate)
                            .amount(transaction.getAmount())
                            .transactionImage(transaction.getTransactionImage())
                            .build());
                }

                LocalDate nextDate = this.getNextDate(currentProjectedDate, transaction.getFrequency());
//                if (nextDate.isBefore(currentProjectedDate) || nextDate.isEqual(currentProjectedDate)) {
//                    break;
//                }
                currentProjectedDate = nextDate;
            }
        }
        return projectedBills;
    }


    private LocalDate getNextUpcomingDate(Transaction transaction, LocalDate relativeToDate) {

        LocalDate transactionStartDate = transaction.getTransactionDate();
        if (transactionStartDate == null) {
            return relativeToDate;
        }

        if (transactionStartDate.isAfter(relativeToDate)) {
            return transactionStartDate;
        }

        LocalDate current = transactionStartDate;
        while (!current.isAfter(relativeToDate)) {
            LocalDate next = this.getNextDate(current, transaction.getFrequency());
            if (next.isBefore(current) || next.isEqual(current)) {
                return current;
            }
            current = next;
        }
        return current;
    }

    private LocalDate getNextDate(LocalDate currentDate, TransactionFrequency frequency) {
        return TransactionUtil.getNextDate(currentDate, frequency);
    }
}

