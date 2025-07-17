package com.personal_finance.personal_finance.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class BudgetOverview {
    private Long budgetId;
    private BigDecimal maxSpending;
    private LocalDate budgetCreatedAt;
    private CategoryDto category;
    private ColorTagDto colorTag;
    private BigDecimal totalSpent;
    private List<TransactionDto> recentTransactions;


    @Data
    public static class CategoryDto {
        private Long id;
        private String name;
    }

    @Data
    public static class ColorTagDto {
        private Long id;
        private String hexCode;
        private String label;
    }

    @Data
    public static class TransactionDto {
        private Long transactionId;
        private BigDecimal amount;
        private String recipientSender;
        private LocalDate transactionDate;
        private String transactionImage;
    }
}