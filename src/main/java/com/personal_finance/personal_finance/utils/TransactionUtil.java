package com.personal_finance.personal_finance.utils;

import com.personal_finance.personal_finance.dto.transaction.response.ProjectedBillDto;
import com.personal_finance.personal_finance.entity.transaction.Transaction;
import com.personal_finance.personal_finance.enums.transaction.TransactionFrequency;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TransactionUtil {
    public static List<ProjectedBillDto> generateProjectedInstances(
            List<Transaction> recurringTransactions,
            LocalDate projectionStartDate,
            LocalDate projectionEndDate) {

        List<ProjectedBillDto> projectedBills = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (Transaction transaction : recurringTransactions) {
            LocalDate currentProjectedDate = transaction.getTransactionDate();

            if (currentProjectedDate.isBefore(today) || currentProjectedDate.isEqual(today)) {
                currentProjectedDate = getNextDueDateFromToday(transaction, today);
            }

            LocalDate effectiveProjectionEndDate = transaction.getEndDate() != null && transaction.getEndDate().isBefore(projectionEndDate)
                    ? transaction.getEndDate()
                    : projectionEndDate;


            while (currentProjectedDate.isBefore(effectiveProjectionEndDate.plusDays(1))) {
                if (!currentProjectedDate.isBefore(projectionStartDate)) {
                    projectedBills.add(ProjectedBillDto.builder()
                            .transactionId(transaction.getId())
                            .billTitle(transaction.getRecipientSender())
                            .dueDate(currentProjectedDate)
                            .amount(transaction.getAmount())
                            .transactionImage(transaction.getTransactionImage())
                            .build());
                }

                currentProjectedDate = getNextDate(currentProjectedDate, transaction.getFrequency());
            }
        }
        return projectedBills;
    }

    public static LocalDate getNextDueDateFromToday(Transaction transaction, LocalDate today) {
        LocalDate current = transaction.getTransactionDate();
        if (current == null) return today;

        if (current.isAfter(today)) {
            return current;
        }

        while (current.isBefore(today)) {
            LocalDate next = getNextDate(current, transaction.getFrequency());
            if (next.isBefore(current)) {
                return current;
            }
            current = next;
        }
        return current;
    }

    public static LocalDate getNextDate(LocalDate currentDate, TransactionFrequency frequency) {
        if (frequency == null) {
            return currentDate.plusDays(1);
        }
        return switch (frequency) {
            case DAILY -> currentDate.plusDays(1);
            case WEEKLY -> currentDate.plusWeeks(1);
            case MONTHLY -> currentDate.plusMonths(1);
            case YEARLY -> currentDate.plusYears(1);
            default -> throw new IllegalArgumentException("Unsupported transaction frequency: " + frequency);
        };
    }


}
